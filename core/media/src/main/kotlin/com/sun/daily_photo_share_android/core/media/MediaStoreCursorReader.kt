package com.sun.daily_photo_share_android.core.media

import android.content.ContentUris
import android.database.Cursor
import android.provider.MediaStore
import com.sun.daily_photo_share_android.core.model.MediaPhoto
import com.sun.daily_photo_share_android.core.model.MediaUri

internal fun imageProjection(): Array<String> = arrayOf(
    MediaStore.Images.Media._ID,
    MediaStore.Images.Media.DISPLAY_NAME,
    MediaStore.Images.Media.MIME_TYPE,
    MediaStore.Images.Media.DATE_TAKEN,
    MediaStore.Images.Media.DATE_ADDED,
    MediaStore.Images.Media.WIDTH,
    MediaStore.Images.Media.HEIGHT,
    MediaStore.Images.Media.RELATIVE_PATH,
    MediaStore.Images.Media.BUCKET_ID,
    MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
)

/** Visits at most [maxRows] metadata rows; the caller owns and closes the cursor. */
internal fun Cursor.forEachPhoto(maxRows: Int = Int.MAX_VALUE, consume: (MediaPhoto) -> Unit) {
    val idIndex = getColumnIndexOrThrow(MediaStore.Images.Media._ID)
    val nameIndex = getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
    val mimeIndex = getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
    val takenIndex = getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
    val addedIndex = getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
    val widthIndex = getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
    val heightIndex = getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
    val pathIndex = getColumnIndexOrThrow(MediaStore.Images.Media.RELATIVE_PATH)
    val bucketIdIndex = getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID)
    val bucketNameIndex = getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)

    var visited = 0
    while (visited < maxRows && moveToNext()) {
        visited++
        val id = getLong(idIndex)
        val row = MediaStoreRow(
            id = id,
            displayName = getString(nameIndex),
            mimeType = getString(mimeIndex),
            dateTakenMillis = if (isNull(takenIndex)) null else getLong(takenIndex),
            dateAddedSeconds = getLong(addedIndex),
            width = getInt(widthIndex),
            height = getInt(heightIndex),
            relativePath = getString(pathIndex),
            bucketId = getLong(bucketIdIndex),
            bucketDisplayName = getString(bucketNameIndex),
        )
        val uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
        consume(MediaStoreMapper.toMediaPhoto(row, MediaUri(uri.toString())))
    }
}