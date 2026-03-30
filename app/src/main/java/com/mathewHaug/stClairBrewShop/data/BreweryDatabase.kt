package com.mathewHaug.stClairBrewShop.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mathewHaug.stClairBrewShop.models.Brewery
import com.mathewHaug.stClairBrewShop.models.Favourite

// Bump version whenever you change the schema.
// We use fallbackToDestructiveMigration so Room just drops and recreates the
// tables instead of crashing — the API will re-populate everything on next launch.
@Database(entities = [Brewery::class, Favourite::class], version = 2)
abstract class BreweryDatabase : RoomDatabase() {

    abstract fun breweryDao(): BreweryDao
    abstract fun favouriteDao(): FavouriteDao

    companion object {
        @Volatile
        private var INSTANCE: BreweryDatabase? = null

        fun getDatabase(context: Context): BreweryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BreweryDatabase::class.java,
                    "brewery_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
