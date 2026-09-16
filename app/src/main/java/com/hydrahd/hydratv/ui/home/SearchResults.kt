package com.hydrahd.hydratv.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydrahd.hydratv.model.Media
import com.hydrahd.hydratv.ui.components.MediaCard

@Composable
fun SearchResults(
    media: List<Media>,
    selectedMedia: Media?,
    loading: Boolean,
    firstResultFocusRequester: FocusRequester,
    selectedMediaFocusRequester: FocusRequester,
    onMediaClick: (Media) -> Unit
) {
    if (!loading && media.isEmpty()) {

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

    } else {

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
                        onMediaClick(item)
                    },
                    modifier = when {
                        item == selectedMedia -> {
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
            }
        }
    }
}