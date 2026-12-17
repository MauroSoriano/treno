package com.treno.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.treno.app.data.dao.TrenoDao
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.PlanDayEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.entity.UnexpectedEventEntity

@Database(
    entities = [
        ProfileEntity::class,
        ExerciseEntity::class,
        PlanDayEntity::class,
        UnexpectedEventEntity::class,
        SessionEntity::class,
        SetEntryEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(TrenoConverters::class)
abstract class TrenoDatabase : RoomDatabase() {
    abstract fun dao(): TrenoDao

    companion object {
        @Volatile
        private var instance: TrenoDatabase? = null

        fun get(context: Context): TrenoDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                TrenoDatabase::class.java,
                "treno.db",
            ).build().also { instance = it }
        }
    }
}
