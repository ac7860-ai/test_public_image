import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

/**
 * ImageUtils - Utility class for image compression and manipulation
 * Provides methods to compress images, reduce file size, and optimize for storage
 */
class ImageUtils(private val context: Context) {

    companion object {
        private const val TAG = "ImageUtils"
        private const val MAX_WIDTH = 1920
        private const val MAX_HEIGHT = 1080
        private const val COMPRESSION_QUALITY = 85
        private const val MAX_FILE_SIZE = 1024 * 1024 // 1MB
    }

    /**
     * Compress image from Uri and save to file
     * @param imageUri - Uri of the image to compress
     * @param outputFile - File to save compressed image
     * @param quality - Compression quality (0-100)
     * @return Boolean - True if compression successful
     */
    fun compressImage(
        imageUri: Uri,
        outputFile: File,
        quality: Int = COMPRESSION_QUALITY
    ): Boolean {
        return try {
            val bitmap = BitmapFactory.decodeStream(
                context.contentResolver.openInputStream(imageUri)
            ) ?: return false

            val compressedBitmap = scaleBitmap(bitmap, MAX_WIDTH, MAX_HEIGHT)
            saveBitmapToFile(compressedBitmap, outputFile, quality)

            bitmap.recycle()
            compressedBitmap.recycle()

            Log.d(TAG, "Image compressed successfully: ${outputFile.absolutePath}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error compressing image: ${e.message}", e)
            false
        }
    }

    /**
     * Compress image from file path
     * @param inputPath - Path of the image file
     * @param outputPath - Path to save compressed image
     * @param quality - Compression quality (0-100)
     * @return Boolean - True if compression successful
     */
    fun compressImageFromPath(
        inputPath: String,
        outputPath: String,
        quality: Int = COMPRESSION_QUALITY
    ): Boolean {
        return try {
            val bitmap = BitmapFactory.decodeFile(inputPath)
                ?: return false

            val compressedBitmap = scaleBitmap(bitmap, MAX_WIDTH, MAX_HEIGHT)
            val outputFile = File(outputPath)
            saveBitmapToFile(compressedBitmap, outputFile, quality)

            bitmap.recycle()
            compressedBitmap.recycle()

            Log.d(TAG, "Image compressed from path: $outputPath")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error compressing image from path: ${e.message}", e)
            false
        }
    }

    /**
     * Scale bitmap to fit within max dimensions while maintaining aspect ratio
     * @param bitmap - Original bitmap
     * @param maxWidth - Maximum width
     * @param maxHeight - Maximum height
     * @return Bitmap - Scaled bitmap
     */
    private fun scaleBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        if (width <= maxWidth && height <= maxHeight) {
            return bitmap
        }

        val aspectRatio = width.toFloat() / height.toFloat()
        val newWidth: Int
        val newHeight: Int

        if (width > height) {
            newWidth = maxWidth
            newHeight = (maxWidth / aspectRatio).toInt()
        } else {
            newHeight = maxHeight
            newWidth = (maxHeight * aspectRatio).toInt()
        }

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    /**
     * Save bitmap to file with specified quality
     * @param bitmap - Bitmap to save
     * @param file - Output file
     * @param quality - Compression quality (0-100)
     */
    private fun saveBitmapToFile(bitmap: Bitmap, file: File, quality: Int) {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)

        FileOutputStream(file).use { fos ->
            fos.write(outputStream.toByteArray())
            fos.flush()
        }

        outputStream.close()
    }

    /**
     * Get compressed image with automatic quality adjustment based on file size
     * @param imageUri - Uri of the image
     * @param outputFile - Output file
     * @param maxFileSize - Maximum file size in bytes
     * @return Boolean - True if compression successful
     */
    fun compressImageWithSizeLimit(
        imageUri: Uri,
        outputFile: File,
        maxFileSize: Long = MAX_FILE_SIZE.toLong()
    ): Boolean {
        return try {
            var quality = COMPRESSION_QUALITY
            var bitmap = BitmapFactory.decodeStream(
                context.contentResolver.openInputStream(imageUri)
            ) ?: return false

            val compressedBitmap = scaleBitmap(bitmap, MAX_WIDTH, MAX_HEIGHT)

            // Iteratively compress until file size is acceptable
            while (quality > 10) {
                saveBitmapToFile(compressedBitmap, outputFile, quality)

                if (outputFile.length() <= maxFileSize) {
                    Log.d(TAG, "Image compressed to ${outputFile.length()} bytes with quality $quality")
                    bitmap.recycle()
                    compressedBitmap.recycle()
                    return true
                }

                quality -= 5
            }

            bitmap.recycle()
            compressedBitmap.recycle()
            Log.w(TAG, "Could not compress image below size limit")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error in size-limited compression: ${e.message}", e)
            false
        }
    }

    /**
     * Get image dimensions without loading full bitmap
     * @param imageUri - Uri of the image
     * @return Pair<Int, Int> - Width and height
     */
    fun getImageDimensions(imageUri: Uri): Pair<Int, Int>? {
        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(
                context.contentResolver.openInputStream(imageUri),
                null,
                options
            )
            Pair(options.outWidth, options.outHeight)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting image dimensions: ${e.message}", e)
            null
        }
    }

    /**
     * Get file size in human-readable format
     * @param file - File to check
     * @return String - Formatted file size
     */
    fun getFileSizeString(file: File): String {
        val bytes = file.length()
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            else -> "${bytes / (1024 * 1024)} MB"
        }
    }
}
