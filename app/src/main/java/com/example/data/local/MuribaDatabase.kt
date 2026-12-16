package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.AdminAuthEntity
import com.example.data.model.CommentEntity
import com.example.data.model.OrderEntity
import com.example.data.model.ProductEntity
import com.example.data.model.StoreSettingsEntity

@Database(
    entities = [
        ProductEntity::class,
        OrderEntity::class,
        CommentEntity::class,
        StoreSettingsEntity::class,
        AdminAuthEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class MuribaDatabase : RoomDatabase() {
    abstract fun muribaDao(): MuribaDao

    companion object {
        @Volatile
        private var INSTANCE: MuribaDatabase? = null

        fun getInstance(context: Context): MuribaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MuribaDatabase::class.java,
                    "muriba_market.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
