package com.hydrahd.hydratv.ui.home

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

@Composable
fun HomeHeader(
    searchMode: Boolean,
    searchQuery: String,
    hasSearched: Boolean,
    episodeSidebarOpen: Boolean,
    searchFocusRequester: FocusRequester,
    onSearchQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onEnterSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onSettingsClick: () -> Unit
) {
    var searchButtonFocused by remember {
        mutableStateOf(false)
    }

    var homeButtonFocused by remember {
        mutableStateOf(false)
    }

    var settingsButtonFocused by remember {
        mutableStateOf(false)
    }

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

            TextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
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
                        onSearch()
                    }
                )
            )

        } else {

            if (hasSearched) {
                Button(
                    onClick = onClearSearch,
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
                onClick = onEnterSearch,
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
            Button(
                onClick = onSettingsClick,
                modifier = Modifier
                    .width(220.dp)
                    .onFocusChanged {
                        settingsButtonFocused = it.isFocused
                    }
                    .border(
                        width = if (settingsButtonFocused) 3.dp else 0.dp,
                        color = if (settingsButtonFocused) {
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
                    text = "Settings",
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }
    }
}