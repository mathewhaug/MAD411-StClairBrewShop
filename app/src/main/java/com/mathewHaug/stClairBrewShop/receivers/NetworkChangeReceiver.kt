package com.mathewHaug.stClairBrewShop.receivers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.core.app.NotificationCompat
import com.mathewHaug.stClairBrewShop.R

/*
 Listens for network connectivity changes and posts a notification
 when the device loses internet e register this dynamically in MainActivity
  instead of in the manifest  because manifest registered receivers for
  CONNECTIVITY_CHANGE are restricted on Android 7+. Dynamic registration is the way to go now
 */
class NetworkChangeReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "network_alert_channel"
        const val NOTIFICATION_ID = 2001
    }

    override fun onReceive(context: Context, intent: Intent) {
        //check current network state
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)

        //if capabilities is null or doesnt have internet we're offline
        val isConnected = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

        if (!isConnected) {
            Log.d("NetworkChangeReceiver", "internet lost, showing notification")
            showOfflineNotification(context)
        } else {
            Log.d("NetworkChangeReceiver", "internet is back, clearing notification")
            //dismiss the offline notification if internet came back
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.cancel(NOTIFICATION_ID)
        }
    }

    private fun showOfflineNotification(context: Context) {
        //make sure the channel exists before posting
        createChannelIfNeeded(context)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("BrewHouse")
            .setContentText("No internet connection. Brewery data may be outdated")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true) //goes away when the user taps it
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun createChannelIfNeeded(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Network Alerts",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Warns you when BrewHouse cant reach the internet"
        }

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }
}
