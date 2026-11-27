package com.kisisel.alacaklar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        Store.init(applicationContext)
        setContent {
            AppTheme {
                App()
            }
        }
    }
}

sealed interface Screen {
    data object Home : Screen
    data class PersonDetail(val personId: String) : Screen
    data class EditEntry(val entryId: String?, val personId: String?, val kind: EntryKind) : Screen
}

@Composable
fun App() {
    val stack = remember { mutableStateListOf<Screen>(Screen.Home) }
    var tab by rememberSaveable { mutableIntStateOf(0) }

    fun push(s: Screen) {
        stack.add(s)
    }

    fun pop() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }

    BackHandler(enabled = stack.size > 1) { pop() }

    val current = stack.last()
    key(stack.size, current) {
        when (current) {
            Screen.Home -> HomeScreen(
                tab = tab,
                onTab = { tab = it },
                onOpenPerson = { push(Screen.PersonDetail(it)) },
                onNewEntry = { kind -> push(Screen.EditEntry(null, null, kind)) },
                onEditEntry = { id -> push(Screen.EditEntry(id, null, EntryKind.GIFT)) },
            )

            is Screen.PersonDetail -> PersonScreen(
                personId = current.personId,
                onBack = { pop() },
                onNewEntry = { kind -> push(Screen.EditEntry(null, current.personId, kind)) },
                onEditEntry = { id -> push(Screen.EditEntry(id, current.personId, EntryKind.LOAN)) },
            )

            is Screen.EditEntry -> EntryEditorScreen(
                entryId = current.entryId,
                presetPersonId = current.personId,
                presetKind = current.kind,
                onDone = { pop() },
            )
        }
    }
}
