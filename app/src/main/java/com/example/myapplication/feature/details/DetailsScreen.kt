package com.example.myapplication.feature.details

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.example.myapplication.ui.common.ErrorBox
import com.example.myapplication.ui.common.LoadingBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.myapplication.domain.model.Launch

@Composable
fun DetailsScreen(
    viewModel: DetailsViewModel,
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    when {
        state.isLoading && state.launch == null -> LoadingBox()
        state.error != null && state.launch == null -> ErrorBox(state.error ?: "Error")
        else -> state.launch?.let { launch ->
            LaunchDetailsContent(
                launch = launch,
                onOpenInBrowser = { url ->
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                },
            )
        }
    }
}

@Composable
private fun LaunchDetailsContent(
    launch: Launch,
    onOpenInBrowser: (String) -> Unit,
) {
    val videoId = launch.youtubeId ?: parseYoutubeIdFromUrl(launch.webcastUrl)
    val url = launch.youtubeId?.let { "https://www.youtube.com/watch?v=$it" } ?: launch.webcastUrl
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = launch.name,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = launch.dateUtc,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(24.dp))
        when {
            videoId != null && url != null -> Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Webcast",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                YouTubePreviewCard(
                    videoId = videoId,
                    onClick = { onOpenInBrowser(url) },
                )
            }
            url != null -> Button(
                onClick = { onOpenInBrowser(url) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Watch webcast in browser")
            }
            else -> Text(
                text = "No webcast available",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Превью вебкаста: миниатюра YouTube + иконка воспроизведения. По нажатию открывается YouTube. */
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun YouTubePreviewCard(
    videoId: String,
    onClick: () -> Unit,
) {
    val thumbnailUrl = "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        GlideImage(
            model = thumbnailUrl,
            contentDescription = "Webcast thumbnail",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Text(
            text = "▶",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
    Spacer(modifier = Modifier.height(12.dp))
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Watch on YouTube")
    }
}

private fun parseYoutubeIdFromUrl(url: String?): String? {
    if (url.isNullOrBlank()) return null
    return when {
        url.contains("youtube.com/watch?v=") ->
            url.substringAfter("v=").substringBefore("&").takeIf { it.isNotBlank() }
        url.contains("youtu.be/") ->
            url.substringAfter("youtu.be/").substringBefore("?").takeIf { it.isNotBlank() }
        else -> null
    }
}
