package com.mathewHaug.stClairBrewShop.services

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mathewHaug.stClairBrewShop.data.BreweryDatabase
import com.mathewHaug.stClairBrewShop.network.RetrofitInstance

/*
 WorkManager worker that nukes the brewery cache and repopulates it
 from the API. Scheduled to run periodically so stale data doesnt
 pile up forever.

 Extends CoroutineWorker instead of regular Worker so we can use
 suspend functions inside doWork. Regular Worker runs on a background
 thread too but you cant call suspend funs in it without extra setup
 */
class CacheCleanupWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val dao = BreweryDatabase.getDatabase(applicationContext).breweryDao()

            //wipe everything first
            dao.deleteAll()
            Log.d("CacheCleanupWorker", "cleared all cached breweries")

            //now refetch from the api so we dont leave the user with nothing
            var page = 1
            val perPage = 50
            var totalFetched = 0

            while (true) {
                val batch = RetrofitInstance.api.getBreweries(
                    country = null,
                    page = page,
                    perPage = perPage
                )
                dao.insertAll(batch)
                totalFetched += batch.size

                if (batch.size < perPage) break
                page++
            }

            Log.d("CacheCleanupWorker", "cache cleanup done, repopulated with $totalFetched breweries")
            Result.success()

        } catch (e: Exception) {
            Log.e("CacheCleanupWorker", "cleanup failed: ${e.message}")
            //Result.retry tells workmanager to try again later using exponential backoff
            //if theres no internet right now it'll just try again when conditions are met
            Result.retry()
        }
    }
}
