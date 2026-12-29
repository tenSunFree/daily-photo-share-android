package com.sun.daily_photo_share_android.feature.today

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import java.time.LocalDate
import kotlinx.coroutines.delay

private const val DATE_CHECK_INTERVAL_MS = 30_000L

/** Connects [TodayViewModel] to [TodayScreen]: collects state, forwards intents, turns effects into navigation. */
@Composable
fun TodayRoute(
    onNavigateToCamera: () -> Unit,
    onNavigateToGallerySelection: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val currentOnNavigateToCamera by rememberUpdatedState(onNavigateToCamera)
    val currentOnNavigateToGallerySelection by rememberUpdatedState(onNavigateToGallerySelection)
    val lifecycleOwner = LocalLifecycleOwner.current

    // Observe MediaStore only while Today is on screen. The date is compared, not queried, so a
    // new day restarts the observation without hitting MediaStore on every tick.
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var observedDate = LocalDate.now()
            viewModel.onIntent(TodayIntent.Refresh)
            try {
                while (true) {
                    delay(DATE_CHECK_INTERVAL_MS)
                    val currentDate = LocalDate.now()
                    if (currentDate != observedDate) {
                        observedDate = currentDate
                        viewModel.onIntent(TodayIntent.Refresh)
                    }
                }
            } finally {
                viewModel.onIntent(TodayIntent.StopObserving)
            }
        }
    }

    // Effects are collected only while the screen is started; the channel keeps them until then.
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    TodayEffect.NavigateToCamera -> currentOnNavigateToCamera()
                    TodayEffect.NavigateToGallerySelection -> currentOnNavigateToGallerySelection()
                }
            }
        }
    }

    TodayScreen(
        state = state,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}