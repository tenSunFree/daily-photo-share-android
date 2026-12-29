package com.sun.daily_photo_share_android.core.media

import android.content.ContentResolver
import android.content.Context
import android.os.Bundle
import android.provider.MediaStore
import com.sun.daily_photo_share_android.core.model.MediaPhoto
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/** Reads one page of MediaStore.Images rows. Thin adapter: Cursor in, pure mapping out. */
internal class MediaStoreImageDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun queryPage(offset: Int, limit: Int): List<MediaPhoto> {
        if (limit <= 0) return emptyList()
        return withContext(Dispatchers.IO) { query(offset, limit) }
    }

    private fun query(offset: Int, limit: Int): List<MediaPhoto> {
        val queryArgs = Bundle().apply {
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
            putInt(ContentResolver.QUERY_ARG_OFFSET, offset)
            putInt(ContentResolver.QUERY_ARG_LIMIT, limit)
        }

        // A null cursor means the provider failed; report it so Paging shows a retryable error
        // instead of an empty gallery.
        val cursor = context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            imageProjection(),
            queryArgs,
            null,
        ) ?: throw IOException("MediaStore query returned no cursor")

        return cursor.use { rows ->
            buildList { rows.forEachPhoto { add(it) } }
        }
    }
}