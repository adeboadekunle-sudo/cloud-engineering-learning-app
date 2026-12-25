package com.cloudpath.learn.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.cloudpath.learn.Navigator
import com.cloudpath.learn.data.ProgressStore
import com.cloudpath.learn.data.Videos
import com.cloudpath.learn.data.Exams
import com.cloudpath.learn.data.Catalog
import com.cloudpath.learn.ui.components.*
import com.cloudpath.learn.ui.theme.AppTheme

@Composable
fun VideoPlayerScreen(videoId: String, store: ProgressStore, nav: Navigator) {
    val video = Videos.byId(videoId)
    val examId = Videos.examFor(videoId)
    val (course, lesson) = Videos.locate(videoId)
        ?: examId?.let { Catalog.course(Exams.byId(it).moduleIds.first()) to null }
        ?: return
    val context = LocalContext.current
    val brand = AppTheme.brand
    var fullscreen by remember { mutableStateOf<Pair<View, WebChromeClient.CustomViewCallback>?>(null) }

    LaunchedEffect(videoId) { store.markWatched(video) }

    val activity = context as? Activity
    // Landscape + immersive while in fullscreen.
    DisposableEffect(fullscreen != null) {
        val win = activity?.window
        if (fullscreen != null && win != null) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            WindowCompat.getInsetsController(win, win.decorView).apply {
                hide(WindowInsetsCompat.Type.systemBars())
                systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }
        onDispose {
            if (win != null) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                WindowCompat.getInsetsController(win, win.decorView).show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
    BackHandler(enabled = fullscreen != null) { fullscreen?.second?.onCustomViewHidden(); fullscreen = null }

    fun openInYouTube() {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(video.watchUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    val upNext = if (examId != null) Videos.examCourses.values.filter { it.id != videoId } else Videos.forCourse(course).filter { it.id != videoId }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { DetailTopBar("Video lecture", nav::pop) },
        ) { pad ->
            LazyColumn(
                Modifier.padding(pad).fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black)) {
                        if (LocalInspectionMode.current) {
                            VideoThumbnail(video, course.accent, false, Modifier.fillMaxSize())
                        } else {
                            YouTubePlayer(
                                videoId = videoId,
                                onEnterFullscreen = { view, cb -> fullscreen = view to cb },
                                onExitFullscreen = { fullscreen = null },
                                onExternalLink = ::openInYouTube,
                            )
                        }
                    }
                }
                item {
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        Eyebrow(
                            when {
                                examId != null -> "Exam prep · ${Exams.byId(examId).code}"
                                video.fullCourse -> "Full course · ${course.title}"
                                else -> course.title
                            }, course.accent)
                        Spacer(Modifier.height(4.dp))
                        Text(video.title, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(2.dp))
                        Text(video.channel, style = MaterialTheme.typography.bodyMedium, color = brand.textMuted)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (lesson != null) {
                                Button(
                                    onClick = { nav.replace("lesson/${course.id}/${lesson.id}") },
                                    shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).height(46.dp),
                                ) {
                                    Icon(Icons.Outlined.School, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp)); Text("Read lesson", maxLines = 1)
                                }
                            }
                            OutlinedButton(::openInYouTube, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f).height(46.dp)) {
                                Icon(Icons.AutoMirrored.Outlined.OpenInNew, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp)); Text("YouTube", maxLines = 1)
                            }
                        }
                    }
                }
                if (lesson != null) item {
                    Panel(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), onClick = { nav.replace("lesson/${course.id}/${lesson.id}") }, padding = PaddingValues(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(course.icon, course.accent, 36.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Companion lesson", style = MaterialTheme.typography.labelMedium, color = brand.textMuted)
                                Text(lesson.title, style = MaterialTheme.typography.titleSmall)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = brand.textMuted)
                        }
                    }
                }
                item {
                    Text(
                        "Lectures are streamed from YouTube and are created by the channels named. Playback needs an internet connection.",
                        style = MaterialTheme.typography.bodySmall, color = brand.textMuted,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                if (upNext.isNotEmpty()) {
                    item { SectionHeader(if (examId != null) "More exam courses" else "More from this module", Modifier.padding(horizontal = 20.dp).padding(top = 4.dp)) }
                    items(upNext, key = { it.id }) { nv ->
                        val where = Videos.locate(nv.id)?.second?.title
                        Box(Modifier.padding(horizontal = 14.dp)) {
                            VideoRow(nv, course.accent, store.isWatched(nv), subtitle = where ?: "Full course") { nav.replace("video/${nv.id}") }
                        }
                    }
                }
            }
        }
        // Fullscreen overlay supplied by the YouTube player.
        fullscreen?.let { (view, _) ->
            AndroidView(
                factory = { view.also { (it.parent as? ViewGroup)?.removeView(it) } },
                modifier = Modifier.fillMaxSize().background(Color.Black),
            )
        }
    }
}

/**
 * Plays a YouTube video via the official IFrame embed inside a WebView. The page is loaded with an
 * https base URL so YouTube receives a valid referrer (required for embedded playback).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubePlayer(
    videoId: String,
    onEnterFullscreen: (View, WebChromeClient.CustomViewCallback) -> Unit,
    onExitFullscreen: () -> Unit,
    onExternalLink: () -> Unit,
) {
    val html = remember(videoId) {
        """
        <!doctype html><html><head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <style>html,body{margin:0;padding:0;background:#000;height:100%;overflow:hidden}
        iframe{position:absolute;inset:0;width:100%;height:100%;border:0}</style></head>
        <body><iframe src="https://www.youtube.com/embed/$videoId?playsinline=1&rel=0&modestbranding=1&fs=1"
          referrerpolicy="strict-origin-when-cross-origin"
          allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
          allowfullscreen></iframe></body></html>
        """.trimIndent()
    }
    var webView by remember { mutableStateOf<WebView?>(null) }
    DisposableEffect(Unit) {
        onDispose { webView?.apply { stopLoading(); loadUrl("about:blank"); destroy() } }
    }
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(android.graphics.Color.BLACK)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webChromeClient = object : WebChromeClient() {
                    override fun onShowCustomView(view: View, callback: CustomViewCallback) = onEnterFullscreen(view, callback)
                    override fun onHideCustomView() = onExitFullscreen()
                }
                webViewClient = object : WebViewClient() {
                    // Links inside the player (title, logo, "watch on YouTube") open the YouTube app instead.
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        if (!request.isForMainFrame) return false
                        onExternalLink(); return true
                    }
                }
                loadDataWithBaseURL("https://cloudpath.app/", html, "text/html", "utf-8", null)
                webView = this
            }
        },
    )
}
