package com.things3.android.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import com.things3.android.data.model.ToDo

@Composable
fun TaskItem(
    todo: ToDo,
    onTaskClick: () -> Unit,
    onCheck: () -> Unit = {}
) {
    val isCompleted = todo.status == "completed"
    val isDueToday = todo.dueDate != null && todo.dueDate!! <= System.currentTimeMillis() + 86400000

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 16.dp)
            .clickable { onTaskClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isCompleted,
            onCheckedChange = { onCheck() },
            colors = CheckboxDefaults.colors(
                uncheckedColor = Color(0xFFD1D1D6),
                checkedColor = Color(0xFF34C759)
            )
        )

        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                text = todo.title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isCompleted) Color(0xFF8E8E93) else Color(0xFF000000),
                modifier = Modifier
                    .alpha(if (isCompleted) 0.5f else 1f)
                    .strikethrough(isCompleted)
            )

            if (todo.notes != null && todo.notes.isNotEmpty()) {
                Text(
                    text = todo.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF8E8E93),
                    maxLines = 1,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (todo.dueDate != null) {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Event,
                            contentDescription = "Due date",
                            tint = if (isDueToday) Color(0xFFFF3B30) else Color(0xFF8E8E93)
                        )
                    }
                    Text(
                        text = formatDate(todo.dueDate!!),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDueToday) Color(0xFFFF3B30) else Color(0xFF8E8E93),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                if (todo.tags.isNotEmpty()) {
                    Text(
                        text = todo.tags.joinToString(", ") { it.title },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF0A84FF),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

private fun formatDate(millis: Long): String {
    val date = java.util.Date(millis)
    return java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault()).format(date)
}
