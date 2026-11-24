package com.hydrahd.hydratv.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hydrahd.hydratv.model.Show

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel()
) {
    val media = viewModel.media
    val loading = viewModel.loading
    val episodes = viewModel.episodes

    val homeListState = rememberLazyListState()

    var focusedHomeRow by remember {
        mutableStateOf<Int?>(null)
    }

    var focusedHomeItem by remember {
        mutableStateOf<String?>(null)
    }

    var searchQuery by remember {
        mutableStateOf("")
    }

    val searchFocusRequester = remember {
        FocusRequester()
    }

    var searchMode by remember {
        mutableStateOf(false)
    }

    val firstResultFocusRequester = remember {
        FocusRequester()
    }

    val selectedMediaFocusRequester = remember {
        FocusRequester()
    }

    val selectedEpisodeFocusRequester = remember {
        FocusRequester()
    }

    var wasEpisodeSidebarOpen by remember {
        mutableStateOf(false)
    }

    val selectedShow = viewModel.selectedMedia as? Show

    val episodeSidebarOpen =
        selectedShow != null && episodes.isNotEmpty()

    var settingsOpen by remember {
        mutableStateOf(false)
    }

    BackHandler(
        enabled = episodeSidebarOpen ||
                (viewModel.hasSearched && !searchMode)
    ) {
        if (episodeSidebarOpen) {
            viewModel.closeEpisodeSidebar()
        } else {
            viewModel.clearSearch()
        }
    }

    BackHandler(
        enabled = searchMode
    ) {
        searchMode = false
    }

    LaunchedEffect(episodeSidebarOpen) {
        if (
            wasEpisodeSidebarOpen &&
            !episodeSidebarOpen &&
            viewModel.selectedMedia != null
        ) {
            selectedMediaFocusRequester.requestFocus()
        }

        wasEpisodeSidebarOpen = episodeSidebarOpen
    }

    LaunchedEffect(focusedHomeItem) {
        focusedHomeRow?.let { rowIndex ->
            homeListState.animateScrollToItem(
                index = rowIndex
            )
        }
    }

    LaunchedEffect(media) {
        if (
            media.isNotEmpty() &&
            !searchMode &&
            viewModel.selectedEpisode == null
        ) {
            if (viewModel.selectedMedia != null) {
                selectedMediaFocusRequester.requestFocus()
            } else {
                firstResultFocusRequester.requestFocus()
            }
        }
    }

    LaunchedEffect(searchMode) {
        if (searchMode) {
            searchFocusRequester.requestFocus()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            HomeHeader(
                searchMode = searchMode,
                searchQuery = searchQuery,
                hasSearched = viewModel.hasSearched,
                episodeSidebarOpen = episodeSidebarOpen,
                searchFocusRequester = searchFocusRequester,
                onSearchQueryChange = {
                    searchQuery = it
                },
                onSearch = {
                    if (searchQuery.isNotBlank()) {
                        viewModel.search(searchQuery)
                        searchMode = false
                    }
                },
                onEnterSearch = {
                    searchMode = true
                },
                onClearSearch = {
                    viewModel.clearSearch()
                },
                onSettingsClick = {
                    settingsOpen = true
                }
            )

            if (viewModel.hasSearched) {
                SearchResults(
                    media = media,
                    selectedMedia = viewModel.selectedMedia,
                    loading = loading,
                    firstResultFocusRequester = firstResultFocusRequester,
                    selectedMediaFocusRequester = selectedMediaFocusRequester,
                    onMediaClick = { item ->
                        viewModel.selectMedia(item)
                    }
                )
            } else {

                HomeMediaRows(
                    rows = viewModel.homeRows,
                    listState = homeListState,
                    loading = loading,
                    onMediaClick = { item ->
                        viewModel.selectMedia(item)
                    },
                    onMediaFocused = { rowIndex, item ->
                        focusedHomeRow = rowIndex
                        focusedHomeItem = item.title
                    }
                )
            }
        }

        if (settingsOpen) {
            LaunchedEffect(Unit) {
                viewModel.loadSettings()
            }

            SettingsDialog(
                currentBaseUrl = viewModel.baseUrl,
                autoResume = viewModel.autoResume,
                onAutoResumeChange = { enabled ->
                    viewModel.saveAutoResume(enabled)
                },
                onSave = { url ->
                    viewModel.saveBaseUrl(url)
                    settingsOpen = false
                },
                onClearWatchHistory = {
                    viewModel.clearWatchHistory()
                },
                onDismiss = {
                    settingsOpen = false
                }
            )
        }

        selectedShow?.let { show ->
            if (episodes.isNotEmpty()) {
                EpisodeSidebar(
                    show = show,
                    episodes = episodes,
                    selectedEpisode = viewModel.selectedEpisode,
                    selectedEpisodeFocusRequester =
                        selectedEpisodeFocusRequester,
                    onEpisodeClick = { episode ->
                        viewModel.selectEpisode(episode)
                    },
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
    }
}