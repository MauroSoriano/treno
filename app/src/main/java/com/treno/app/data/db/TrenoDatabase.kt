package com.treno.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.treno.app.data.dao.TrenoDao
import com.treno.app.data.entity.EventResolutionEntity
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.PlanDayEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SetEntryEntity
import com.treno.app.data.entity.StandardPlanDayEntity
import com.treno.app.data.entity.StandardPlanEntity
import com.treno.app.data.entity.TypeExerciseEntity
import com.treno.app.data.entity.UnexpectedEventEntity

@Database(
    entities = [
        ProfileEntity::class,
        ExerciseEntity::class,
        PlanDayEntity::class,
        UnexpectedEventEntity::class,
        SessionEntity::class,
        SetEntryEntity::class,
        StandardPlanEntity::class,
        StandardPlanDayEntity::class,
        EventResolutionEntity::class,
        TypeExerciseEntity::class,
    ],
    version = 4,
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

        /**
         * v2 → v3: estado del día (saltado por evento), plan estándar persistente y
         * resoluciones de eventos inesperados (saltar / mover 1 día).
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `plan_days` ADD COLUMN `estado` TEXT NOT NULL DEFAULT 'NORMAL'"
                )

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `standard_plans` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`esPredeterminado` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `standard_plan_days` (" +
                        "`planId` INTEGER NOT NULL, " +
                        "`diaSemana` INTEGER NOT NULL, " +
                        "`tipos` TEXT NOT NULL, " +
                        "PRIMARY KEY(`planId`, `diaSemana`), " +
                        "FOREIGN KEY(`planId`) REFERENCES `standard_plans`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_standard_plan_days_planId` " +
                        "ON `standard_plan_days` (`planId`)"
                )

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `event_resolutions` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`eventId` INTEGER NOT NULL, " +
                        "`fecha` INTEGER NOT NULL, " +
                        "`accion` TEXT NOT NULL, " +
                        "`tiposAfectados` TEXT NOT NULL, " +
                        "`tiposSaltadosSinDia` TEXT NOT NULL, " +
                        "`snapshotBefore` TEXT NOT NULL, " +
                        "FOREIGN KEY(`eventId`) REFERENCES `unexpected_events`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_event_resolutions_fecha` " +
                        "ON `event_resolutions` (`fecha`)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_event_resolutions_eventId_fecha` " +
                        "ON `event_resolutions` (`eventId`, `fecha`)"
                )
            }
        }

        /**
         * v3 → v4: ejercicios habituales por tipo. De momento se precargan todos los
         * ejercicios del seed cuyo tipo coincide; el usuario los ajusta desde Ejercicios.
         */
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `type_exercises` (" +
                        "`tipo` TEXT NOT NULL, " +
                        "`exerciseId` INTEGER NOT NULL, " +
                        "`orden` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`tipo`, `exerciseId`), " +
                        "FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_type_exercises_exerciseId` " +
                        "ON `type_exercises` (`exerciseId`)"
                )
                db.execSQL(
                    "INSERT OR IGNORE INTO `type_exercises` (`tipo`, `exerciseId`, `orden`) " +
                        "SELECT `tipo`, `id`, `orden` FROM `exercises` WHERE `tipo` != 'DESCANSO'"
                )
            }
        }

        fun get(context: Context): TrenoDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                TrenoDatabase::class.java,
                "treno.db",
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
                .also { instance = it }
        }
    }
}
