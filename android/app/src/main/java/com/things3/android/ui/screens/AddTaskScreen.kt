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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun AddTaskScreen(
    repository: TaskRepository,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedWhen by remember { mutableStateOf("Anytime") }

    val whenOptions = listOf("Today", "Tomorrow", "Evening", "Weekend", "Someday", "Anytime", "Specific Date")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TopAppBar(
            title = { Text("New To-Do") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            colors = TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = Color(0xFFF2F2F7)
            )
        )

        TextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            placeholder = { Text("Enter a new to-do") },
            singleLine = false,
            maxLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )

        TextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes") },
            placeholder = { Text("Add notes...") },
            singleLine = false,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        )

        DropdownMenu(
            expanded = true,
            onDismissRequest = {},
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) {
            whenOptions.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { selectedWhen = option }
                )
            }
        }

        Text(
            text = "When: $selectedWhen",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 16.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(onClick = onBack) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    if (title.isNotEmpty()) {
                        val todo = ToDo(
                            title = title,
                            notes = if (notes.isNotEmpty()) notes else null,
                            whenType = selectedWhen.lowercase().replace(" ", "_"),
                            status = "open"
                        )
                        scope.launch {
                            repository.insertTodo(todo)
                        }
                        onBack()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF))
            ) {
                Text("Save")
            }
        }
    }
}
