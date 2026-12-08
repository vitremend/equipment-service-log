package com.example.equipmentservicelog.data

import java.io.File
import java.io.IOException
import java.io.InputStream

object PhotoStorage {
    fun copy(input: InputStream, directory: File): File {
        var destination: File? = null
        try {
            return input.use { source ->
                if (!directory.isDirectory && !directory.mkdirs()) {
                    throw IOException("Не удалось создать папку для фотографий")
                }
                val file = File.createTempFile("photo_", ".img", directory)
                destination = file
                val size = file.outputStream().use { source.copyTo(it) }
                if (size == 0L) throw IOException("Выбранный файл пуст")
                file
            }
        } catch (error: Exception) {
            destination?.delete()
            throw error
        }
    }
}
