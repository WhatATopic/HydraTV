package com.hydrahd.hydratv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.hydrahd.hydratv.model.Episode

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun EpisodeCard(
    episode: Episode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember {
        mutableStateOf(false)
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .width(600.dp)
            .onFocusChanged {
                isFocused = it.isFocused
            }
            .scale(
                if (isFocused) 1.02f else 1f
            ),
        shape = RoundedCornerShape(8.dp),
        color = if (isFocused) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.tertiary
        },
        border = if (isFocused) {
            BorderStroke(2.dp, Color.White)
        } else {
            null
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 20.dp,
                    vertical = 16.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "S%02dE%02d".format(
                    episode.season,
                    episode.episode
                ),
                modifier = Modifier.width(100.dp),
                fontSize = 20.sp
            )

            Text(
                text = episode.episodeName,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                fontSize = 20.sp
            )

            if (episode.watched) {
                Text(
                    text = "✓",
                    fontSize = 24.sp
                )
            }
        }
    }
}