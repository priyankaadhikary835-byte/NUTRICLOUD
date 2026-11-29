package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CartItemEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.FoodItemEntity
import com.example.data.model.HospitalAccountEntity
import com.example.data.model.KitchenSettingsEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderItemEntity
import com.example.data.model.UserEntity

@Database(
    entities = [
        UserEntity::class,
        CategoryEntity::class,
        FoodItemEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        HospitalAccountEntity::class,
        KitchenSettingsEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NutriCloudDatabase : RoomDatabase() {
    abstract fun dao(): NutriCloudDao

    companion object {
        @Volatile
        private var INSTANCE: NutriCloudDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE food_items ADD COLUMN portionSizes TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE kitchen_settings ADD COLUMN logoUri TEXT NOT NULL DEFAULT 'res:default_logo'")
            }
        }

        fun getInstance(context: Context): NutriCloudDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NutriCloudDatabase::class.java,
                    "nutricloud_clinical_kitchen.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
