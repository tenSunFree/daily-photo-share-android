package com.sun.daily_photo_share_android.core.media

import android.content.ContentResolver
import android.content.Context
import android.os.Bundle
import android.provider.MediaStore
import com.sun.daily_photo_share_android.core.model.MediaPhoto
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class TodayPhotos(val count: Int, val recent: List<MediaPhoto>)

/**
 * Photos in one exact DailyShare date folder: the total, plus the newest few.
 *
 * MediaStore sorts the rows, so only the newest rows are mapped. Ordering relies on DATE_TAKEN,
 * which the capture flow always writes. Pending (still being written) rows are excluded by
 * MediaStore by default. Failures are thrown, never reported as "no photos".
 */
internal class MediaStoreTodayDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun query(relativePath: String): TodayPhotos = withContext(Dispatchers.IO) {
        val queryArgs = Bundle().apply {
            putString(
                ContentResolver.QUERY_ARG_SQL_SELECTION,
                "${MediaStore.Images.Media.RELATIVE_PATH} = ?",
            )
            putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, arrayOf(relativePath))
            putStringArray(
                ContentResolver.QUERY_ARG_SORT_COLUMNS,
                arrayOf(
                    MediaStore.Images.Media.DATE_TAKEN,
                    MediaStore.Images.Media.DATE_ADDED,
                    MediaStore.Images.Media._ID,
                ),
            )
            putInt(
                ContentResolver.QUERY_ARG_SORT_DIRECTION,
                ContentResolver.QUERY_SORT_DIRECTION_DESCENDING,
            )
        }
        val cursor = context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            imageProjection(),
            queryArgs,
            null,
        ) ?: throw IOException("MediaStore Today query returned no cursor")

        cursor.use { rows ->
            val recent = ArrayList<MediaPhoto>(RECENT_LIMIT)
            rows.forEachPhoto(maxRows = RECENT_LIMIT) { recent.add(it) }
            TodayPhotos(count = rows.count, recent = recent)
        }
    }

    private companion object {
        const val RECENT_LIMIT = 4
    }
}