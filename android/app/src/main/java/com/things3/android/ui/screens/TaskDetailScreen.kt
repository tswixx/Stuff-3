package com.things3.android.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.things3.android.data.model.*
import com.things3.android.data.repository.TaskRepository
import com.things3.android.ui.theme.ThingsTheme
import kotlinx.coroutines.*

@Composable
fun TaskDetailScreen(
    todoId: String,
    repository: TaskRepository,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var todo by remember { mutableStateOf<ToDo?>(null) }

    LaunchedEffect(todoId) {
        scope.launch {
            todo = repository.getTodoById(todoId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TopAppBar(
            title = { Text(todo?.title ?: "To-Do") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            actions = {
                if (todo != null) {
                    IconButton(onClick = {
                        scope.launch {
                        val updated = todo.copy(status = if (todo.status == "completed") "open" else "completed")
                            repository.updateTodo(updated)
                        }
                    }) {
                        Icon(
                            imageVector = if (todo.status == "completed") {
                                androidx.compose.material.icons.Icons.Default.CheckCircle
                            } else {
                                androidx.compose.material.icons.Icons.Default.CheckCircleOutline
                            },
                            contentDescription = "Toggle completion",
                            tint = Color(0xFF34C759)
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = Color(0xFFF2F2F7)
            )
        )

        if (todo == null) {
            CircularProgressIndicator(modifier = Modifier.align(alignment = androidx.compose.ui.Alignment.Center))
        } else {
            TextField(
                value = todo.title,
                onValueChange = {
                    scope.launch {
                        repository.updateTodo(todo.copy(title = it))
                    }
                },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )

            TextField(
                value = todo.notes ?: "",
                onValueChange = {
                    scope.launch {
                        repository.updateTodo(todo.copy(notes = if (it.isEmpty()) null else it))
                    }
                },
                label = { Text("Notes") },
                singleLine = false,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("Checklist", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))

            val checklistItems by remember { mutableStateOf(emptyList<ChecklistItem>()) }
            LaunchedEffect(todo.id) {
                scope.launch {
                    // checklistItems = repository.getChecklistItemsForTodo(todo.id)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(top = 8.dp)
            ) {
                items(checklistItems) { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = item.isCompleted,
                            onCheckedChange = { checked ->
                                scope.launch {
                                    repository.updateChecklistItem(item.copy(isCompleted = checked))
                                }
                            }
                        )
                        Text(
                            text = item.title,
                            modifier = Modifier.weight(1f).padding(start = 12.dp)
                        )
                    }
                    Divider()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            repository.deleteTodo(todo.id)
                        }
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3B30))
                ) {
                    Text("Delete")
                }
            }
        }
    }
}
