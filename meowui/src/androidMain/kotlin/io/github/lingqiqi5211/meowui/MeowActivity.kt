package io.github.lingqiqi5211.meowui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

/** 标记当前组合树由 [setMeowContent] / [MeowActivity] 独占整个 Activity 窗口，允许同步 edge-to-edge 栏色与窗口底色。 */
internal val LocalMeowOwnsActivityWindow = staticCompositionLocalOf { false }

fun ComponentActivity.setMeowContent(content: @Composable () -> Unit) {
    enableEdgeToEdge()
    setContent {
        CompositionLocalProvider(LocalMeowOwnsActivityWindow provides true) {
            content()
        }
    }
}

abstract class MeowActivity : ComponentActivity() {
    final override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setMeowContent { Content() }
    }

    @Composable
    protected abstract fun Content()
}
