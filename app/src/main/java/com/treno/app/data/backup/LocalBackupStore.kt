package com.treno.app.data.backup

import java.io.File
import java.time.LocalDate

/**
 * Copias de seguridad locales automáticas: una al día en el almacenamiento interno de la app
 * (no requiere permisos ni sale del teléfono). Se conservan las últimas [MAX_BACKUPS].
 */
object LocalBackupStore {
    const val MAX_BACKUPS = 7
    private const val PREFIX = "treno-backup-"
    private const val SUFFIX = ".json"

    fun backupDir(filesDir: File): File = File(filesDir, "backups").apply { mkdirs() }

    fun fileNameFor(fecha: LocalDate): String = "$PREFIX$fecha$SUFFIX"

    /** Archivos de backup ordenados del más antiguo al más reciente. */
    fun listBackups(filesDir: File): List<File> {
        val dir = File(filesDir, "backups")
        if (!dir.isDirectory) return emptyList()
        return dir.listFiles { file ->
            file.isFile && file.name.startsWith(PREFIX) && file.name.endsWith(SUFFIX)
        }?.sortedBy { it.name }.orEmpty()
    }

    /**
     * Escribe la copia de hoy si todavía no existe (una por día). Devuelve true si la escribió.
     * Después elimina las copias más antiguas que [MAX_BACKUPS].
     */
    fun writeDailyIfNeeded(
        filesDir: File,
        json: String,
        today: LocalDate = LocalDate.now(),
    ): Boolean {
        val dir = backupDir(filesDir)
        val file = File(dir, fileNameFor(today))
        if (file.exists()) {
            prune(filesDir)
            return false
        }
        val tmp = File(dir, file.name + ".tmp")
        tmp.writeText(json, Charsets.UTF_8)
        if (!tmp.renameTo(file)) {
            file.writeText(json, Charsets.UTF_8)
            tmp.delete()
        }
        prune(filesDir)
        return true
    }

    fun prune(filesDir: File, keep: Int = MAX_BACKUPS) {
        val backups = listBackups(filesDir)
        if (backups.size <= keep) return
        backups.dropLast(keep).forEach { it.delete() }
    }

    fun latestBackup(filesDir: File): File? = listBackups(filesDir).lastOrNull()

    fun clear(filesDir: File) {
        val dir = File(filesDir, "backups")
        if (dir.isDirectory) dir.listFiles()?.forEach { it.delete() }
    }
}
