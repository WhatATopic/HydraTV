package com.hydrahd.hydratv.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydrahd.hydratv.model.HomeMediaRow
import com.hydrahd.hydratv.model.Media
import com.hydrahd.hydratv.ui.components.MediaCard

@Composable
fun HomeMediaRows(
    rows: List<HomeMediaRow>,
    listState: LazyListState,
    onMediaClick: (Media) -> Unit,
    onMediaFocused: (rowIndex: Int, media: Media) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState
    ) {
        itemsIndexed(
            items = rows,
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
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(
                        horizontal = 32.dp
                    )
                ) {
                    items(row.media) { item ->
                        MediaCard(
                            media = item,
                            onClick = {
                                onMediaClick(item)
                            },
                            onFocusChanged = { focused ->
                                if (focused) {
                                    onMediaFocused(
                                        rowIndex,
                                        item
                                    )
                                }
                            }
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