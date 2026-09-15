package com.hydrahd.hydratv.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hydrahd.hydratv.model.Show
import com.hydrahd.hydratv.ui.components.MediaCard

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

    var searchButtonFocused by remember {
        mutableStateOf(false)
    }

    var homeButtonFocused by remember {
        mutableStateOf(false)
    }

    var wasEpisodeSidebarOpen by remember {
        mutableStateOf(false)
    }

    val selectedShow = viewModel.selectedMedia as? Show

    val episodeSidebarOpen =
        selectedShow != null && episodes.isNotEmpty()

    BackHandler(
        enabled = episodeSidebarOpen || (viewModel.hasSearched && !searchMode)
    ) {
        if (episodeSidebarOpen) {
            viewModel.closeEpisodeSidebar()
        } else {
            viewModel.clearSearch()
        }
    }

    LaunchedEffect(episodeSidebarOpen) {

        if (
            wasEpisodeSidebarOpen &&
            !episodeSidebarOpen &&
            viewModel.selectedMedia != null
        ) {
            withFrameNanos { }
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

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopStart
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp,
                            top = 12.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (searchMode) {
                        BackHandler {
                            searchMode = false
                        }

                        TextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                            },
                            modifier = Modifier
                                .fillMaxWidth(0.45f)
                                .padding(
                                    start = 16.dp,
                                    top = 12.dp
                                )
                                .focusRequester(searchFocusRequester),
                            textStyle = TextStyle(
                                fontSize = 20.sp
                            ),
                            placeholder = {
                                Text(
                                    text = "Search for a show or movie",
                                    fontSize = 20.sp
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    if (searchQuery.isNotBlank()) {
                                        viewModel.search(searchQuery)
                                        searchMode = false
                                    }
                                }
                            )
                        )
                    }
                    else
                    {
                        if (viewModel.hasSearched)
                        {
                            Button(
                                onClick = {
                                    viewModel.clearSearch()
                                },
                                modifier = Modifier
                                    .width(220.dp)
                                    .onFocusChanged {
                                        homeButtonFocused = it.isFocused
                                    }
                                    .border(
                                        width = if (homeButtonFocused) 3.dp else 0.dp,
                                        color = if (homeButtonFocused) {
                                            Color.White
                                        } else {
                                            Color.Transparent
                                        },
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .focusProperties {
                                        canFocus = !episodeSidebarOpen
                                    }
                            ) {
                                Text(
                                    text = "Home",
                                    fontSize = 20.sp,
                                    color = Color.White
                                )
                            }
                        }

                        Button(
                            onClick = {
                                searchMode = true
                            },
                            modifier = Modifier
                                .width(220.dp)
                                .onFocusChanged {
                                    searchButtonFocused = it.isFocused
                                }
                                .border(
                                    width = if (searchButtonFocused) 3.dp else 0.dp,
                                    color = if (searchButtonFocused) {
                                        Color.White
                                    } else {
                                        Color.Transparent
                                    },
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .focusProperties {
                                    canFocus = !episodeSidebarOpen
                                }
                        ) {
                            Text(
                                text = "Search",
                                fontSize = 20.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
            LaunchedEffect(media) {
                if (media.isNotEmpty() && !searchMode && viewModel.selectedEpisode == null) {
                    withFrameNanos { }
                    if (viewModel.selectedMedia != null) {
                        selectedMediaFocusRequester.requestFocus()
                    } else {
                        firstResultFocusRequester.requestFocus()
                    }
                }
            }
            LaunchedEffect(searchMode) {
                if (searchMode) {
                    withFrameNanos { }
                    searchFocusRequester.requestFocus()
                }
            }

            if (!loading && viewModel.hasSearched && media.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No results found",
                        fontSize = 40.sp,
                        color = Color.White
                    )
                }

            } else if (viewModel.hasSearched) {

                Text(
                    text = "Search results",
                    fontSize = 28.sp,
                    color = Color.White,
                    modifier = Modifier.padding(
                        start = 32.dp,
                        bottom = 24.dp,
                        top = 5.dp
                    )
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(
                        horizontal = 32.dp
                    )
                ) {
                    itemsIndexed(media) { index, item ->

                        MediaCard(
                            media = item,
                            onClick = {
                                viewModel.selectMedia(item)
                            },
                            modifier = Modifier.then(
                                when {
                                    item == viewModel.selectedMedia -> {
                                        Modifier.focusRequester(
                                            selectedMediaFocusRequester
                                        )
                                    }

                                    index == 0 -> {
                                        Modifier.focusRequester(
                                            firstResultFocusRequester
                                        )
                                    }

                                    else -> {
                                        Modifier
                                    }
                                }
                            )
                        )
                    }
                }

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = homeListState
                ) {
                    itemsIndexed(
                        items = viewModel.homeRows,
                        key = { _, row -> row.title }
                    ) { rowIndex, row ->

                        Column {

                            Text(
                                text = row.title,
                                fontSize = 28.sp,
                                color = Color.White,
                                modifier = Modifier.padding(
                                    start = 32.dp,
                                    bottom = 24.dp,
                                    top = 5.dp
                                )
                            )

                            LazyRow(
                                modifier = Modifier,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(
                                    horizontal = 32.dp
                                )
                            ) {
                                items(
                                    items = row.media,
                                ) { item ->

                                    MediaCard(
                                        media = item,
                                        onClick = {
                                            viewModel.selectMedia(item)
                                        },
                                        onFocusChanged = { focused ->
                                            if (focused) {
                                                focusedHomeRow = rowIndex
                                                focusedHomeItem = item.title
                                            }
                                        },
                                        modifier = Modifier
                                    )
                                }
                            }

                            Spacer(
                                modifier = Modifier.height(32.dp)
                            )
                        }
                    }
                }
            }
        }
        selectedShow?.let { show ->
            if (episodes.isNotEmpty()) {
                EpisodeSidebar(
                    show = show,
                    episodes = episodes,
                    selectedEpisode = viewModel.selectedEpisode,
                    selectedEpisodeFocusRequester = selectedEpisodeFocusRequester,
                    onEpisodeClick = { episode ->
                        viewModel.selectEpisode(episode)
                    },
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
    }
}