package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Thread-safe offline renderer for the bundled 15-line King Fahd Complex Quran PDF.
 * Uses a single PdfRenderer guarded by a Mutex (PdfRenderer allows only one open page at a time)
 * plus an LruCache capped for safe memory usage across phones and tablets.
 */
class PdfMushafRenderer(
    private val context: Context,
    private val assetParts: List<String> = BUNDLED_QURAN_PDF_PARTS,
) {
    private val mutex = Mutex()
    private val prefetchScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var fileDescriptor: ParcelFileDescriptor? = null
    private var renderer: PdfRenderer? = null
    private var cachedPageCount: Int = TOTAL_PDF_PAGES
    private var isClosed: Boolean = false

    private val maxCacheKb: Int = run {
        val maxAppMemoryKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
        // Reserve at most 1/6th of heap, capped at 36 MB (~8-10 high-DPI pages)
        (maxAppMemoryKb / 6).coerceIn(12 * 1024, 36 * 1024)
    }

    private val bitmapCache = object : LruCache<Int, Bitmap>(maxCacheKb) {
        override fun sizeOf(key: Int, value: Bitmap): Int {
            return (value.byteCount / 1024).coerceAtLeast(1)
        }
    }

    val pageCount: Int
        get() = cachedPageCount

    /**
     * Fast non-blocking lookup for pages already rendered in memory.
     */
    fun getCachedPage(pdfPage1Based: Int): Bitmap? {
        val safePage = pdfPage1Based.coerceIn(1, cachedPageCount)
        return synchronized(bitmapCache) {
            bitmapCache.get(safePage)
        }
    }

    /**
     * Extracts the bundled PDF asset once into internal storage and opens PdfRenderer.
     */
    suspend fun ensureInitialized(): Int = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (isClosed) return@withLock cachedPageCount
            if (renderer != null) return@withLock cachedPageCount

            val targetFile = ensurePdfFileCopied()
            val pfd = ParcelFileDescriptor.open(targetFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val pdfRenderer = PdfRenderer(pfd)
            fileDescriptor = pfd
            renderer = pdfRenderer
            cachedPageCount = pdfRenderer.pageCount.coerceAtLeast(1)
            cachedPageCount
        }
    }

    /**
     * Renders the specified 1-based PDF page to a crisp ARGB_8888 Bitmap on a white paper canvas.
     */
    suspend fun renderPage(
        pdfPage1Based: Int,
        targetWidthPx: Int = DEFAULT_RENDER_WIDTH_PX,
    ): Bitmap? = withContext(Dispatchers.IO) {
        val safeWidth = targetWidthPx.coerceIn(720, 1440)

        // Return immediately if already cached
        getCachedPage(pdfPage1Based)?.let { return@withContext it }

        mutex.withLock {
            if (isClosed) return@withLock null

            val safePage = pdfPage1Based.coerceIn(1, cachedPageCount)
            synchronized(bitmapCache) {
                bitmapCache.get(safePage)?.let { return@withLock it }
            }

            if (renderer == null) {
                val targetFile = ensurePdfFileCopied()
                val pfd = ParcelFileDescriptor.open(targetFile, ParcelFileDescriptor.MODE_READ_ONLY)
                val pdfRenderer = PdfRenderer(pfd)
                fileDescriptor = pfd
                renderer = pdfRenderer
                cachedPageCount = pdfRenderer.pageCount.coerceAtLeast(1)
            }

            val activeRenderer = renderer ?: return@withLock null
            val pageIndex = (safePage - 1).coerceIn(0, activeRenderer.pageCount - 1)

            val bitmap = activeRenderer.openPage(pageIndex).use { page ->
                val aspectRatio = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                val width = safeWidth
                val height = (width * aspectRatio).toInt().coerceAtLeast(1)
                val outBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                outBitmap.eraseColor(Color.WHITE)
                page.render(outBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                outBitmap
            }

            synchronized(bitmapCache) {
                bitmapCache.put(safePage, bitmap)
            }
            bitmap
        }
    }

    /**
     * Warmly renders neighboring pages in the background so page flips feel instantaneous.
     */
    fun prefetchAround(pdfPage1Based: Int, targetWidthPx: Int = DEFAULT_RENDER_WIDTH_PX) {
        if (isClosed) return
        val candidates = listOf(pdfPage1Based, pdfPage1Based + 1, pdfPage1Based - 1)
            .filter { it in 1..cachedPageCount }
        for (page in candidates) {
            if (getCachedPage(page) != null) continue
            prefetchScope.launch {
                runCatching { renderPage(page, targetWidthPx) }
            }
        }
    }

    private fun ensurePdfFileCopied(): File {
        val outFile = File(context.filesDir, INTERNAL_PDF_FILENAME)
        val expectedLength = EXPECTED_PDF_SIZE_BYTES

        val alreadyValid = outFile.exists() && outFile.length() == expectedLength
        if (alreadyValid) return outFile

        val tempFile = File(context.filesDir, "$INTERNAL_PDF_FILENAME.tmp")
        if (tempFile.exists()) tempFile.delete()

        val buffer = ByteArray(64 * 1024)
        FileOutputStream(tempFile).use { output ->
            for (partName in assetParts) {
                context.assets.open(partName).use { input ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                    }
                }
            }
            output.fd.sync()
        }

        if (outFile.exists()) outFile.delete()
        if (!tempFile.renameTo(outFile)) {
            tempFile.copyTo(outFile, overwrite = true)
            tempFile.delete()
        }
        return outFile
    }

    fun close() {
        isClosed = true
        prefetchScope.cancel()
        synchronized(bitmapCache) {
            bitmapCache.evictAll()
        }
        runCatching { renderer?.close() }
        runCatching { fileDescriptor?.close() }
        renderer = null
        fileDescriptor = null
    }

    companion object {
        val BUNDLED_QURAN_PDF_PARTS: List<String> = listOf(
            "quran_parts/quran_part_01.bin",
            "quran_parts/quran_part_02.bin",
            "quran_parts/quran_part_03.bin",
            "quran_parts/quran_part_04.bin",
            "quran_parts/quran_part_05.bin",
            "quran_parts/quran_part_06.bin",
            "quran_parts/quran_part_07.bin",
            "quran_parts/quran_part_08.bin",
        )
        private const val EXPECTED_PDF_SIZE_BYTES = 42_719_193L
        private const val INTERNAL_PDF_FILENAME = "quran_mushaf_embedded.pdf"
        private const val DEFAULT_RENDER_WIDTH_PX = 1080
    }
}
