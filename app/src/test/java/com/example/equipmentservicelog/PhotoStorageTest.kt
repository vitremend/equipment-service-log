package com.example.equipmentservicelog

import com.example.equipmentservicelog.data.PhotoStorage
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream

class PhotoStorageTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun copiesNonemptyFileWithoutChangingBytes() {
        val bytes = byteArrayOf(1, 2, 3, 4)
        val file = PhotoStorage.copy(ByteArrayInputStream(bytes), folder.root)
        assertArrayEquals(bytes, file.readBytes())
    }

    @Test
    fun emptyPhotoLeavesNoPartialFile() {
        assertThrows(IOException::class.java) { PhotoStorage.copy(ByteArrayInputStream(byteArrayOf()), folder.root) }
        assertTrue(folder.root.listFiles()!!.isEmpty())
    }

    @Test
    fun failedReadClosesInputAndRemovesPartialFile() {
        var closed = false
        var reads = 0
        val input = object : InputStream() {
            override fun read(): Int {
                if (reads++ < 10) return 1
                throw IOException("Ошибка чтения")
            }
            override fun close() { closed = true }
        }
        assertThrows(IOException::class.java) { PhotoStorage.copy(input, folder.root) }
        assertTrue(closed)
        assertTrue(folder.root.listFiles()!!.isEmpty())
    }

    @Test
    fun failedCloseRemovesIncompleteImport() {
        val input = object : ByteArrayInputStream(byteArrayOf(1, 2, 3)) {
            override fun close() { throw IOException("Ошибка закрытия файла") }
        }
        assertThrows(IOException::class.java) { PhotoStorage.copy(input, folder.root) }
        assertTrue(folder.root.listFiles()!!.isEmpty())
    }

}
