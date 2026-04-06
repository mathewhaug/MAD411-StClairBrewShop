package com.mathewHaug.stClairBrewShop.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.mathewHaug.stClairBrewShop.R
import com.mathewHaug.stClairBrewShop.data.BreweryDatabase
import com.mathewHaug.stClairBrewShop.network.RetrofitInstance
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/*
 Foreground service that pulls fresh brewery data from the API
 and shoves it into Room. Shows a notification while its running
 so android doesnt kill it.

 We use this instead of just fetching in the viewmodel because
 the service keeps running even if the user leaves the app
 mid sync. The viewmodel would get destroyed and the fetch
 would die with it.
 */
class BrewerySyncService : Service() {

    //our own coroutine scope tied to the service lifecycle
    //supervisor job means if one coroutine fails it doesnt kill the others
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    companion object {
        const val CHANNEL_ID = "brewery_sync_channel"
        const val NOTIFICATION_ID = 1001
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        //show the persistent notification right away so android knows we're legit
        val notification = buildNotification("Syncing breweries...")
        startForeground(NOTIFICATION_ID, notification)

        //kick off the actual sync work
        serviceScope.launch {
            try {
                val dao = BreweryDatabase.getDatabase(applicationContext).breweryDao()
                var page = 1
                val perPage = 50
                var totalFetched = 0

                //same pagination logic as the viewmodel but running inside a service
                while (true) {
                    val batch = RetrofitInstance.api.getBreweries(
                        country = null,
                        page = page,
                        perPage = perPage
                    )
                    dao.insertAll(batch)
                    totalFetched += batch.size
                    Log.d("BrewerySyncService", "page $page fetched ${batch.size} breweries")

                    //update the notification so the user can see progress
                    updateNotification("Synced $totalFetched breweries so far...")

                    if (batch.size < perPage) break
                    page++
                }

                //done syncing, update notification one more time then stop
                updateNotification("Sync complete! $totalFetched breweries updated")
                Log.d("BrewerySyncService", "sync finished with $totalFetched total")

            } catch (e: Exception) {
                Log.e("BrewerySyncService", "sync failed: ${e.message}")
                updateNotification("Sync failed check your connection")
            }

            //stop the service after a small delay so the user can read the final notification
            Thread.sleep(3000)
            stopSelf()
        }

        //START_NOT_STICKY means dont restart the service if android kills it
        //we dont want it randomly restarting on its own
        return START_NOT_STICKY
    }

    //services that dont use binding return null here
    //binding is for when another component needs a direct reference to the service
    //we dont need that we just fire and forget
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        //clean up the coroutine scope so nothing leaks
        serviceScope.cancel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Brewery Sync",
            NotificationManager.IMPORTANCE_LOW //low so it doesnt make a sound every update
        ).apply {
            description = "Shows progress while syncing brewery data"
        }

        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(text: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("BrewHouse")
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_launcher_foreground) //using default icon for now
            .setOngoing(true) //cant be swiped away while service is running
            .build()
    }

    //swap out the notification text without rebuilding the whole thing
    private fun updateNotification(text: String) {
        val notification = buildNotification(text)
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, notification)
    }
}
