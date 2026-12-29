package com.sun.daily_photo_share_android.di

import com.sun.daily_photo_share_android.core.domain.DateProvider
import com.sun.daily_photo_share_android.core.domain.GetTodaySummaryUseCase
import com.sun.daily_photo_share_android.core.domain.ShareHistoryRepository
import com.sun.daily_photo_share_android.core.domain.SystemDateProvider
import com.sun.daily_photo_share_android.core.domain.TodaySummaryRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Wires the framework-free :core:domain classes into Hilt.
 * :core:domain has no DI annotations, so its use cases are constructed here.
 * TodaySummaryRepository is bound in :core:media, next to the MediaStore code it wraps.
 */
@Module
@InstallIn(SingletonComponent::class)
object TodayModule {
    @Provides
    fun provideDateProvider(): DateProvider = SystemDateProvider()

    @Provides
    fun provideGetTodaySummaryUseCase(
        repository: TodaySummaryRepository,
        shareHistoryRepository: ShareHistoryRepository,
        dateProvider: DateProvider,
    ): GetTodaySummaryUseCase =
        GetTodaySummaryUseCase(repository, shareHistoryRepository, dateProvider)
}