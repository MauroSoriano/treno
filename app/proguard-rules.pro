# Treno - reglas de ofuscación/optimización (release)

# Los enums se guardan por nombre en la base de datos local (TypeConverters con valueOf/name)
# y en el backup JSON: no deben renombrarse.
-keepclassmembers enum com.treno.app.data.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    public final java.lang.String name();
}

# Room y Compose traen sus propias reglas de consumer; las entidades y DAOs generados se
# referencian directamente. Mantener los nombres de clases de entidades por claridad en logs.
-keep class com.treno.app.data.entity.** { *; }

# El receptor de recordatorios y sus servicios se referencian desde el manifest.
-keep class com.treno.app.data.reminder.** { *; }
