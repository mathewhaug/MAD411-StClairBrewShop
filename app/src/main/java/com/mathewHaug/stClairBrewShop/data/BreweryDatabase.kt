package com.mathewHaug.stClairBrewShop.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mathewHaug.stClairBrewShop.models.Brewery

//When ever we make changes to the DB we MUST bump this number +1
@Database(entities = [Brewery::class], version = 1)
abstract class BreweryDatabase : RoomDatabase() {

    abstract fun breweryDao(): BreweryDao
    /*
    The companion object creates a singleton. We only ever want one database
    instance in the entire app. The @Volatile annotation and synchronized
    block prevent two threads from accidentally creating two instances at the same
    time this is the same singleton pattern you saw with RetrofitInstance,
    just with a thread safety check because database creation is slower.
     */
    companion object {
        @Volatile
        private var INSTANCE: BreweryDatabase? = null
        //Database Builder
        fun getDatabase(context: Context): BreweryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BreweryDatabase::class.java,
                    "brewery_database" // db name
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}