package com.treno.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.treno.app.data.dao.TrenoDao
import com.treno.app.data.entity.BodyEntryEntity
import com.treno.app.data.entity.DayPresetEntity
import com.treno.app.data.entity.EventResolutionEntity
import com.treno.app.data.entity.ExerciseEntity
import com.treno.app.data.entity.FoodAliasEntity
import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.entity.MealReminderEntity
import com.treno.app.data.entity.MealEntryEntity
import com.treno.app.data.entity.MealItemEntity
import com.treno.app.data.entity.MealPlanEntity
import com.treno.app.data.entity.MealPlanMealEntity
import com.treno.app.data.entity.PlanDayEntity
import com.treno.app.data.entity.ProfileEntity
import com.treno.app.data.entity.SavedMealEntity
import com.treno.app.data.entity.SavedMealItemEntity
import com.treno.app.data.entity.ShoppingItemEntity
import com.treno.app.data.entity.UserRecipeEntity
import com.treno.app.data.entity.SessionEntity
import com.treno.app.data.entity.SessionExerciseEntity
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
        SessionExerciseEntity::class,
        DayPresetEntity::class,
        BodyEntryEntity::class,
        FoodItemEntity::class,
        MealEntryEntity::class,
        MealItemEntity::class,
        FoodAliasEntity::class,
        MealReminderEntity::class,
        SavedMealEntity::class,
        SavedMealItemEntity::class,
        MealPlanEntity::class,
        MealPlanMealEntity::class,
        ShoppingItemEntity::class,
        UserRecipeEntity::class,
    ],
    version = 27,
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

        /**
         * v4 → v5: sesión con varios tipos y snapshot de ejercicios de la sesión.
         * Las series ya existentes se conservan; los tipos nuevos se rellenan desde `tipo`.
         */
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `sessions` ADD COLUMN `tipos` TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL("UPDATE `sessions` SET `tipos` = `tipo` WHERE `tipos` = ''")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `session_exercises` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`sessionId` INTEGER NOT NULL, " +
                        "`orden` INTEGER NOT NULL, " +
                        "`exerciseId` INTEGER, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`tipo` TEXT NOT NULL, " +
                        "`equipo` TEXT NOT NULL, " +
                        "`notas` TEXT NOT NULL, " +
                        "`descansoSegundos` INTEGER NOT NULL, " +
                        "`descansoHastaMillis` INTEGER, " +
                        "FOREIGN KEY(`sessionId`) REFERENCES `sessions`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_session_exercises_sessionId` " +
                        "ON `session_exercises` (`sessionId`)"
                )
            }
        }

        /** v5 → v6: plantillas propias de ejercicios guardadas por día de la semana. */
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `day_presets` (" +
                        "`diaSemana` INTEGER NOT NULL, " +
                        "`exerciseId` INTEGER NOT NULL, " +
                        "`orden` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`diaSemana`, `exerciseId`), " +
                        "FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_day_presets_exerciseId` " +
                        "ON `day_presets` (`exerciseId`)"
                )
            }
        }

        /**
         * v6 → v7: datos corporales opcionales del perfil (peso, altura, edad, sexo,
         * grasa corporal y masa muscular) para estimar calorías y recomendaciones.
         */
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `pesoKg` REAL")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `alturaCm` INTEGER")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `edad` INTEGER")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `sexo` TEXT")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `grasaCorporalPct` REAL")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `masaMuscularKg` REAL")
            }
        }

        /** v7 → v8: nombre visible del usuario (Inicio y Perfil). */
        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `nombre` TEXT NOT NULL DEFAULT ''")
            }
        }

        /** v8 → v9: ajustes de recordatorio diario y aviso de fin de descanso. */
        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `recordatorioActivo` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `recordatorioHora` INTEGER NOT NULL DEFAULT 20")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `recordatorioMinuto` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `avisoDescanso` INTEGER NOT NULL DEFAULT 1")
            }
        }

        /**
         * v9 → v10: resumen semanal, medidas corporales en el perfil e historial de
         * mediciones (body_entries, una por día).
         */
        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `resumenSemanalActivo` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `cuelloCm` REAL")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `cinturaCm` REAL")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `caderaCm` REAL")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `pechoCm` REAL")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `brazoCm` REAL")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `body_entries` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`fecha` INTEGER NOT NULL, " +
                        "`pesoKg` REAL, " +
                        "`grasaCorporalPct` REAL, " +
                        "`masaMuscularKg` REAL, " +
                        "`cuelloCm` REAL, " +
                        "`cinturaCm` REAL, " +
                        "`caderaCm` REAL, " +
                        "`pechoCm` REAL, " +
                        "`brazoCm` REAL)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_body_entries_fecha` " +
                        "ON `body_entries` (`fecha`)"
                )
            }
        }

        /**
         * v10 → v11: el onboarding guiado se añade después; las instalaciones que ya estaban
         * en uso se marcan como completadas para no interrumpir al usuario. Sin cambios de esquema.
         */
        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE `profile` SET `onboardingDone` = 1")
            }
        }

        /** v11 → v12: grasa y masa muscular manuales (se conservan al guardar medidas). */
        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `composicionManual` INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * v12 → v13: tipo de registro por ejercicio (repeticiones o tiempo). Cardio y
         * movilidad pasan a tiempo, igual que las planchas de core; el resto sigue por
         * repeticiones. Se replica en la copia de cada ejercicio dentro de las sesiones.
         */
        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `exercises` ADD COLUMN `tipoRegistro` TEXT NOT NULL DEFAULT 'REPETICIONES'"
                )
                db.execSQL(
                    "UPDATE `exercises` SET `tipoRegistro` = 'TIEMPO' " +
                        "WHERE `tipo` IN ('CARDIO', 'MOVILIDAD')"
                )
                db.execSQL(
                    "UPDATE `exercises` SET `tipoRegistro` = 'TIEMPO' " +
                        "WHERE LOWER(TRIM(`nombre`)) IN ('plancha', 'plancha lateral')"
                )
                db.execSQL(
                    "ALTER TABLE `session_exercises` ADD COLUMN `tipoRegistro` TEXT NOT NULL DEFAULT 'REPETICIONES'"
                )
                db.execSQL(
                    "UPDATE `session_exercises` SET `tipoRegistro` = 'TIEMPO' " +
                        "WHERE `tipo` IN ('CARDIO', 'MOVILIDAD')"
                )
                db.execSQL(
                    "UPDATE `session_exercises` SET `tipoRegistro` = 'TIEMPO' " +
                        "WHERE LOWER(TRIM(`nombre`)) IN ('plancha', 'plancha lateral')"
                )
            }
        }

        /**
         * v13 → v14: intensidad y duración exacta en segundos para las series por tiempo.
         * Las series por tiempo ya guardadas (minutos en `reps`) se rellenan con reps × 60.
         */
        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `set_entries` ADD COLUMN `intensidad` TEXT")
                db.execSQL("ALTER TABLE `set_entries` ADD COLUMN `duracionSegundos` INTEGER")
                db.execSQL(
                    "UPDATE `set_entries` SET `duracionSegundos` = `reps` * 60 " +
                        "WHERE `reps` IS NOT NULL AND EXISTS (" +
                        "SELECT 1 FROM `session_exercises` se " +
                        "WHERE se.`sessionId` = `set_entries`.`sessionId` " +
                        "AND se.`orden` = `set_entries`.`orden` " +
                        "AND se.`tipoRegistro` = 'TIEMPO')"
                )
            }
        }

        /** v14 → v15: las planchas se registran solo con cronómetro; se actualiza su nota. */
        private val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "UPDATE `exercises` SET `notas` = 'Se mide con el cronómetro.' " +
                        "WHERE `esPropio` = 0 AND LOWER(TRIM(`nombre`)) IN ('plancha', 'plancha lateral')"
                )
                db.execSQL(
                    "UPDATE `session_exercises` SET `notas` = 'Se mide con el cronómetro.' " +
                        "WHERE LOWER(TRIM(`nombre`)) IN ('plancha', 'plancha lateral')"
                )
            }
        }

        /**
         * v15 → v16: sesión completada/incompleta con motivo y sensación; descanso ascendente
         * con su inicio y segundos de descanso excedido anotados en la serie anterior.
         * Los descansos activos antiguos se convierten a su hora de inicio equivalente.
         */
        private val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `sessions` ADD COLUMN `motivoIncompleta` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `sessions` ADD COLUMN `sensacion` TEXT")
                db.execSQL("ALTER TABLE `session_exercises` ADD COLUMN `descansoInicioMillis` INTEGER")
                db.execSQL(
                    "UPDATE `session_exercises` SET `descansoInicioMillis` = `descansoHastaMillis` - `descansoSegundos` * 1000 " +
                        "WHERE `descansoHastaMillis` IS NOT NULL"
                )
                db.execSQL(
                    "UPDATE `session_exercises` SET `descansoHastaMillis` = NULL " +
                        "WHERE `descansoHastaMillis` IS NOT NULL"
                )
                db.execSQL(
                    "ALTER TABLE `set_entries` ADD COLUMN `descansoExcedidoSegundos` INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        /** v16 → v17: foto de perfil opcional (ruta local en el almacenamiento de la app). */
        private val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `fotoPerfil` TEXT")
            }
        }

        /**
         * v17 → v18: perfil de nutrición (país, objetivo, ritmo, comidas por día,
         * restricciones, alimentos evitados, actividad diaria y preferencias de avisos).
         */
        private val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `pais` TEXT")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `objetivoNutricion` TEXT")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `ritmoNutricion` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `comidasPorDia` INTEGER NOT NULL DEFAULT 3")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `restriccionesNutricion` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `alimentosEvitados` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `actividadDiaria` TEXT")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `recordatorioComidasActivo` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `recordatorioComidaHora` INTEGER NOT NULL DEFAULT 13")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `recordatorioComidaMinuto` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `resumenSemanalNutricion` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `nutricionOnboardingDone` INTEGER NOT NULL DEFAULT 0")
            }
        }

        /** v18 → v19: biblioteca/caché de alimentos de nutrición (locales, Open Food Facts y propios). */
        private val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `food_items` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`nombreNormalizado` TEXT NOT NULL, " +
                        "`pais` TEXT, " +
                        "`fuente` TEXT NOT NULL, " +
                        "`codigoBarras` TEXT, " +
                        "`porcionBaseGramos` REAL NOT NULL, " +
                        "`kcal100` REAL NOT NULL, " +
                        "`prote100` REAL NOT NULL, " +
                        "`carb100` REAL NOT NULL, " +
                        "`grasa100` REAL NOT NULL, " +
                        "`fibra100` REAL NOT NULL, " +
                        "`azucares100` REAL, " +
                        "`sodio100Mg` REAL, " +
                        "`unidadHabitual` TEXT, " +
                        "`gramosPorUnidad` REAL, " +
                        "`imagenUrl` TEXT, " +
                        "`esFavorito` INTEGER NOT NULL, " +
                        "`vecesUsado` INTEGER NOT NULL, " +
                        "`ultimoUsoMillis` INTEGER, " +
                        "`actualizadoMillis` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_food_items_nombreNormalizado` ON `food_items` (`nombreNormalizado`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_food_items_codigoBarras` ON `food_items` (`codigoBarras`)"
                )
            }
        }

        /** v19 → v20: diario de comidas (meal_entries) y alimentos registrados (meal_items). */
        private val MIGRATION_19_20 = object : Migration(19, 20) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `meal_entries` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`fecha` INTEGER NOT NULL, " +
                        "`tipoComida` TEXT NOT NULL, " +
                        "`horaMillis` INTEGER NOT NULL, " +
                        "`descripcion` TEXT NOT NULL, " +
                        "`origen` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_meal_entries_fecha` ON `meal_entries` (`fecha`)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `meal_items` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`mealId` INTEGER NOT NULL, " +
                        "`foodId` INTEGER, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`cantidad` REAL NOT NULL, " +
                        "`unidad` TEXT NOT NULL, " +
                        "`gramos` REAL NOT NULL, " +
                        "`kcal` REAL NOT NULL, " +
                        "`proteG` REAL NOT NULL, " +
                        "`carbG` REAL NOT NULL, " +
                        "`grasG` REAL NOT NULL, " +
                        "`fibraG` REAL NOT NULL, " +
                        "`fuente` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`mealId`) REFERENCES `meal_entries`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_meal_items_mealId` ON `meal_items` (`mealId`)"
                )
            }
        }

        /** v20 → v21: alias de alimentos recordados por el usuario para el asistente de texto/voz. */
        private val MIGRATION_20_21 = object : Migration(20, 21) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `food_aliases` (" +
                        "`alias` TEXT NOT NULL, " +
                        "`foodId` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`alias`))"
                )
            }
        }

        /** v21 → v22: franjas de recordatorios de comidas (inicio y rango horario opcional por comida). */
        private val MIGRATION_21_22 = object : Migration(21, 22) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `meal_reminders` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`orden` INTEGER NOT NULL, " +
                        "`tipoComida` TEXT NOT NULL, " +
                        "`etiqueta` TEXT NOT NULL, " +
                        "`hora` INTEGER NOT NULL, " +
                        "`minuto` INTEGER NOT NULL, " +
                        "`horaFin` INTEGER, " +
                        "`minutoFin` INTEGER, " +
                        "`activo` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }

        /**
         * v22 → v23: comidas guardadas, plan de comidas (planes + comidas del plan), lista de la
         * compra y recetas propias del usuario.
         */
        private val MIGRATION_22_23 = object : Migration(22, 23) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `saved_meals` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`tipoComida` TEXT NOT NULL, " +
                        "`descripcion` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `saved_meal_items` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`savedMealId` INTEGER NOT NULL, " +
                        "`foodId` INTEGER, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`cantidad` REAL NOT NULL, " +
                        "`unidad` TEXT NOT NULL, " +
                        "`gramos` REAL NOT NULL, " +
                        "`kcal` REAL NOT NULL, " +
                        "`proteG` REAL NOT NULL, " +
                        "`carbG` REAL NOT NULL, " +
                        "`grasG` REAL NOT NULL, " +
                        "`fibraG` REAL NOT NULL, " +
                        "`fuente` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`savedMealId`) REFERENCES `saved_meals`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_saved_meal_items_savedMealId` ON `saved_meal_items` (`savedMealId`)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `meal_plans` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`creadoMillis` INTEGER NOT NULL, " +
                        "`dias` INTEGER NOT NULL, " +
                        "`objetivoKcal` INTEGER NOT NULL, " +
                        "`objetivoProteG` INTEGER NOT NULL, " +
                        "`objetivoCarbG` INTEGER NOT NULL, " +
                        "`objetivoGrasG` INTEGER NOT NULL, " +
                        "`objetivoFibraG` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `meal_plan_meals` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`planId` INTEGER NOT NULL, " +
                        "`dia` INTEGER NOT NULL, " +
                        "`orden` INTEGER NOT NULL, " +
                        "`tipoComida` TEXT NOT NULL, " +
                        "`etiqueta` TEXT NOT NULL, " +
                        "`recetaId` INTEGER, " +
                        "`savedMealId` INTEGER, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`raciones` REAL NOT NULL, " +
                        "`kcal` REAL NOT NULL, " +
                        "`proteG` REAL NOT NULL, " +
                        "`carbG` REAL NOT NULL, " +
                        "`grasG` REAL NOT NULL, " +
                        "`fibraG` REAL NOT NULL, " +
                        "`imagen` TEXT NOT NULL, " +
                        "FOREIGN KEY(`planId`) REFERENCES `meal_plans`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_meal_plan_meals_planId` ON `meal_plan_meals` (`planId`)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `shopping_items` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`categoria` TEXT NOT NULL, " +
                        "`cantidadTexto` TEXT NOT NULL, " +
                        "`marcado` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `user_recipes` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, " +
                        "`descripcion` TEXT NOT NULL, " +
                        "`raciones` INTEGER NOT NULL, " +
                        "`minutos` INTEGER NOT NULL, " +
                        "`ingredientesTexto` TEXT NOT NULL, " +
                        "`pasosTexto` TEXT NOT NULL, " +
                        "`kcal` INTEGER NOT NULL, " +
                        "`proteG` INTEGER NOT NULL, " +
                        "`carbG` INTEGER NOT NULL, " +
                        "`grasG` INTEGER NOT NULL, " +
                        "`fibraG` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
                )
            }
        }

        /** v24: gastronomía elegida para el plan de comidas (p. ej. Mexicana). */
        private val MIGRATION_23_24 = object : Migration(23, 24) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `meal_plans` ADD COLUMN `cocina` TEXT")
            }
        }

        /** v25: antojos de gastronomía para cualquier día del plan (no solo el día 0). */
        private val MIGRATION_24_25 = object : Migration(24, 25) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `meal_plans` ADD COLUMN `antojosPorDia` TEXT")
            }
        }

        /** v26: objetivos de macros distintos para día de entrenamiento y día de descanso. */
        private val MIGRATION_25_26 = object : Migration(25, 26) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `macrosPorTipoDia` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `objetivoEntrenoKcal` INTEGER")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `objetivoEntrenoProteG` INTEGER")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `objetivoEntrenoCarbG` INTEGER")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `objetivoEntrenoGrasG` INTEGER")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `objetivoDescansoKcal` INTEGER")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `objetivoDescansoProteG` INTEGER")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `objetivoDescansoCarbG` INTEGER")
                db.execSQL("ALTER TABLE `profile` ADD COLUMN `objetivoDescansoGrasG` INTEGER")
            }
        }

        /** v27: antojo de gastronomía por comida concreta del plan (p. ej. cena mexicana). */
        private val MIGRATION_26_27 = object : Migration(26, 27) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `meal_plan_meals` ADD COLUMN `cocina` TEXT")
            }
        }

        fun get(context: Context): TrenoDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                TrenoDatabase::class.java,
                "treno.db",
            )
                .addMigrations(
                    MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
                    MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9,
                    MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13,
                    MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16, MIGRATION_16_17,
                    MIGRATION_17_18, MIGRATION_18_19, MIGRATION_19_20, MIGRATION_20_21,
                    MIGRATION_21_22, MIGRATION_22_23, MIGRATION_23_24, MIGRATION_24_25,
                    MIGRATION_25_26, MIGRATION_26_27,
                )
                .build()
                .also { instance = it }
        }
    }
}
