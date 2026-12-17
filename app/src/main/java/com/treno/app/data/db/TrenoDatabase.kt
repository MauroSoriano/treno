package com.treno.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 2,
    exportSchema = false,
)
@TypeConverters(TrenoConverters::class)
abstract class TrenoDatabase : RoomDatabase() {
    abstract fun dao(): TrenoDao

    companion object {
        @Volatile
        private var instance: TrenoDatabase? = null

        /** v1 → v2: un día pasa de un único `tipo` a una lista `tipos` (varios tipos combinados). */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `plan_days_new` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`fecha` INTEGER NOT NULL, " +
                        "`tipos` TEXT NOT NULL, " +
                        "`notas` TEXT NOT NULL, " +
                        "`plantillaId` INTEGER)"
                )
                db.execSQL(
                    "INSERT INTO `plan_days_new` (`id`, `fecha`, `tipos`, `notas`, `plantillaId`) " +
                        "SELECT `id`, `fecha`, `tipo`, `notas`, `plantillaId` FROM `plan_days`"
                )
                db.execSQL("DROP TABLE `plan_days`")
                db.execSQL("ALTER TABLE `plan_days_new` RENAME TO `plan_days`")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_plan_days_fecha` ON `plan_days` (`fecha`)"
                )
            }
        }

        fun get(context: Context): TrenoDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                TrenoDatabase::class.java,
                "treno.db",
            )
                .addMigrations(MIGRATION_1_2)
                .build()
                .also { instance = it }
        }
    }
}
