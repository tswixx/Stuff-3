package com.things3.android.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.sp
import android.content.Context
import com.things3.android.R
import com.things3.android.data.model.*
import com.things3.android.data.repository.TaskRepository
import com.things3.android.ui.components.TaskItem
import com.things3.android.ui.theme.ThingsTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.withContext

@Composable
fun MainNavigation() {
    val context = LocalContext.current
    val app = context.applicationContext
    val repository = TaskRepository(app as android.app.Application)

    var selectedTab by remember { mutableStateOf(0) }

    val tabs = listOf(
        TabItem(0, R.string.tab_inbox, R.drawable.ic_inbox, Color(0xFF0A84FF)),
        TabItem(1, R.string.tab_today, R.drawable.ic_today, Color(0xFF0A84FF)),
        TabItem(2, R.string.tab_upcoming, R.drawable.ic_upcoming, Color(0xFF0A84FF)),
        TabItem(3, R.string.tab_someday, R.drawable.ic_someday, Color(0xFF8E8E93)),
        TabItem(4, R.string.tab_logbook, R.drawable.ic_logbook, Color(0xFF34C759))
    )

    ThingsTheme {
        Scaffold(
            bottomBar = {
                BottomNavigation {
                    tabs.forEachIndexed { index, tab ->
                        BottomNavigationItem(
                            icon = {
                                Image(
                                    imageVector = vectorResource(id = tab.iconRes),
                                    contentDescription = null,
                                    tint = if (selectedTab == index) tab.color else Color(0xFF8E8E93),
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = { Text(stringResource(tab.labelRes)) },
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            colors = BottomNavigationDefaults.colors(
                                unselectedItemColor = Color(0xFF8E8E93),
                                selectedItemColor = tab.color
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                0 -> InboxScreen(repository, Modifier.padding(padding))
                1 -> TodayScreen(repository, Modifier.padding(padding))
                2 -> UpcomingScreen(repository, Modifier.padding(padding))
                3 -> SomedayScreen(repository, Modifier.padding(padding))
                4 -> LogbookScreen(repository, Modifier.padding(padding))
            }
        }
    }
}

private data class TabItem(
    val index: Int,
    val labelRes: Int,
    val iconRes: Int,
    val color: Color
)

@Composable
fun InboxScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    var todos by remember { mutableStateOf(emptyList<ToDo>()) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        scope.launch {
            withContext(Dispatchers.Default) {
                val result = repository.getInbox()
                todos = result
            }
            isLoading = false
        }
    }

    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Inbox") },
            colors = TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = Color(0xFF0A84FF)
            ),
            actions = {
                IconButton(onClick = {
                    // Navigate to add task
                }) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Add,
                        contentDescription = "Add to-do",
                        tint = Color.White
                    )
                }
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Inbox", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (todos.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(40.dp))
                Text("Your Inbox is empty.", style = MaterialTheme.typography.bodyLarge)
                Text("Tap the + button to add your first to-do.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF8E8E93))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(todos, key = { it.id }) { todo ->
                    TaskItem(
                        todo = todo,
                        onTaskClick = {
                            // Navigate to detail
                        }
                    )
                    Divider()
                }
            }
        }
    }
}

@Composable
fun TodayScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Today") },
            colors = TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = Color(0xFF0A84FF)
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Today", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
        Text("Nothing due today. Enjoy your day!", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun UpcomingScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Upcoming") },
            colors = TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = Color(0xFF0A84FF)
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Upcoming", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun SomedayScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Someday") },
            colors = TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = Color(0xFF8E8E93)
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Someday", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun LogbookScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Logbook") },
            colors = TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = Color(0xFF34C759)
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Logbook", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun ProjectsScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Projects") },
            colors = TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = Color(0xFF0A84FF)
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Projects", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun AreasScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Areas") },
            colors = TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = Color(0xFF8E8E93)
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Areas", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun TagsScreen(repository: TaskRepository, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("Tags") },
            colors = TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = Color(0xFF8E8E93)
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Tags", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
    }
}
