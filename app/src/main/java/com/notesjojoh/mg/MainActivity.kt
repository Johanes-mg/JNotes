package com.notesjojoh.mg

import android.content.ComponentCallbacks2
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.notesjojoh.mg.data.SubjectRepository
import com.notesjojoh.mg.ui.screens.SubjectListScreen
import com.notesjojoh.mg.ui.theme.JNotesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JNotesTheme {
                AppRoot()
            }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            println("JNotes: trim memory $level")
        }
    }
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    val repository = remember(context) { SubjectRepository(context.applicationContext) }
    DisposableEffect(repository) {
        onDispose { repository.dispose() }
    }
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        SubjectListScreen(repository = repository)
    }
}
