package com.sun.daily_photo_share_android.core.media

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.sun.daily_photo_share_android.core.domain.TodaySummaryRepository
import com.sun.daily_photo_share_android.core.model.DailyShareMediaNaming
import com.sun.daily_photo_share_android.core.model.TodaySummary
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import android.util.Log
import kotlinx.coroutines.flow.catch

internal class MediaStoreTodaySummaryRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dataSource: MediaStoreTodayDataSource,
) : TodaySummaryRepository {

    /**
     * The observer lives exactly as long as the flow is collected. A failed query ends the flow
     * with the exception, so the caller can show an error instead of a wrong "0 photos".
     */
    override fun observeSummary(date: LocalDate): Flow<TodaySummary> =
        mediaChanges()
            .conflate()
            .map {
                val photos = dataSource.query(DailyShareMediaNaming.relativePathFor(date))
                TodaySummary(
                    date = date,
                    photoCount = photos.count,
                    recentPhotos = photos.recent,
                    lastCapturedAt = photos.recent.firstOrNull()?.takenAt,
                    lastShare = null, // The use case merges Room share history.
                )
            }
            .distinctUntilChanged()
            .catch { e ->
                Log.e(TAG, "Today query failed", e)
                throw e // The ViewModel turns it into an error state.
            }

    private fun mediaChanges(): Flow<Unit> = callbackFlow {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        resolver.registerContentObserver(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            true,
            observer,
        )
        trySend(Unit) // Subscribe before the initial query to avoid missing changes.
        awaitClose { resolver.unregisterContentObserver(observer) }
    }

    private companion object {
        const val TAG = "TodaySummaryRepo"
    }
}