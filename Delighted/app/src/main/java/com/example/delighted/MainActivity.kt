@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.delighted

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.delight.Todos
import com.example.delighted.presentation.MainViewModel
import com.example.delighted.ui.theme.DelightedTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val mainViewModel by viewModels<MainViewModel> {
            MainViewModel.Factory(application.applicationContext)
        }

        setContent {
            val todos = mainViewModel.todos.collectAsState(emptyList())

            DelightedTheme {

                MainApp(
                    todos = todos.value,
                    onCreateTodo = mainViewModel::createTodo
                )
            }
        }
    }
}

@Composable
fun MainApp(todos: List<Todos>, onCreateTodo: (String, String) -> Unit = { _, _ -> }) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var isAdding by remember { mutableStateOf(false) }
    val bottomSheetState = rememberModalBottomSheetState()

    AnimatedContent(
        !isAdding
    ) {
        when (it) {
            true -> Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = { Text("Todos") },
                    )
                },
                floatingActionButton = {
                    IconButton({ isAdding = !isAdding }) { Icon(Icons.Outlined.Add, null) }

                },
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(it)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (todo in todos) {
                        Surface(
                            modifier = Modifier,
                            shape = RoundedCornerShape(12.dp),
                            shadowElevation = 4.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(8.dp),
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {

                                    Text(
                                        todo.title,
                                        style = MaterialTheme.typography.headlineMedium
                                    )

                                    BasicText(
                                        text = todo.description ?: "",
                                        overflow = TextOverflow.Ellipsis,
                                        maxLines = 1,
                                        style = TextStyle(
                                            fontSize = 16.sp
                                        )
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton({}) { Icon(Icons.Rounded.Edit, null) }
                                    IconButton({}) { Icon(Icons.Outlined.Delete, null) }
                                }

                            }
                        }
                    }
                }
            }

            else -> {
                val titleState = rememberTextFieldState()
                val descriptionState = rememberTextFieldState()

                val fieldsOk by remember {
                    derivedStateOf {
                        titleState.text.toString()
                            .isNotBlank() && descriptionState.text.toString().isNotBlank()
                    }
                }
                ModalBottomSheet(
                    onDismissRequest = { isAdding = false },
                    sheetState = bottomSheetState
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {

                        TextField(
                            value = titleState.text.toString(),
                            onValueChange = titleState::setTextAndPlaceCursorAtEnd
                        )

                        Spacer(Modifier.padding(12.dp))

                        OutlinedTextField(
                            value = descriptionState.text.toString(),
                            onValueChange = descriptionState::setTextAndPlaceCursorAtEnd,
                            minLines = 3,
                            maxLines = 4,
                            label = {
                                Text("Description")
                            }
                        )

                        Spacer(Modifier.padding(16.dp))


                        Button(
                            {
                                if (fieldsOk) {
                                    coroutineScope.launch {
                                        isAdding = false
                                        onCreateTodo(
                                            titleState.text.toString(),
                                            descriptionState.text.toString()
                                        )
                                        titleState.setTextAndPlaceCursorAtEnd("")
                                        descriptionState.setTextAndPlaceCursorAtEnd("")
                                        snackbarHostState.showSnackbar("Saving todo.")
                                    }
                                } else {
                                    isAdding = false
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Invalid fields.")
                                    }
                                }

                            },
                            enabled = fieldsOk
                        ) {
                            Text("Save todo")
                        }

                    }
                }
            }
        }
    }

}

@Preview(showBackground = true)
@Composable
fun MainAppPrev() {
    MainApp(emptyList())
}
