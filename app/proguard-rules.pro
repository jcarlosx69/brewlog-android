# Conservar nombres de enums serializados por Room TypeConverters y preferencias DataStore
-keepclassmembers enum es.juancarlos.brewlog.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Conservar entidades Room, DAOs, migraciones y base de datos
-keep class es.juancarlos.brewlog.core.database.** { *; }
-keep class es.juancarlos.brewlog.feature.**.data.local.entity.** { *; }

# Conservar Workers de WorkManager, Widget de escritorio y EntryPoints de Hilt
-keep class es.juancarlos.brewlog.core.notifications.** { *; }
-keep class es.juancarlos.brewlog.core.widget.** { *; }

# Conservar nombre de archivo y números de línea para trazas legibles en release
-keepattributes SourceFile,LineNumberTable
