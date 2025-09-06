package com.example.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = MaterialTheme.colorScheme.primary,
                    secondary = MaterialTheme.colorScheme.secondary,
                    background = MaterialTheme.colorScheme.background
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TodoApp()
                }
            }
        }
    }
}

// 🔹 Task Model
data class Task(val id: Int, val title: String, val isDone: Boolean = false)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoApp() {
    var tasks by remember { mutableStateOf(listOf<Task>()) }
    var showDialog by remember { mutableStateOf(false) }
    var taskText by remember { mutableStateOf("") }
    var editingTask by remember { mutableStateOf<Task?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📋 My Tasks", fontSize = 24.sp, fontWeight = FontWeight.Bold) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                taskText = ""
                editingTask = null
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (tasks.isEmpty()) {
                Text(
                    "No tasks yet. Click + to add one.",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            } else {
                LazyColumn {
                    items(tasks) { task ->
                        TaskItem(
                            task = task,
                            onEdit = {
                                editingTask = task
                                taskText = task.title
                                showDialog = true
                            },
                            onDelete = {
                                tasks = tasks - task
                            },
                            onToggle = { checked ->
                                tasks = tasks.map {
                                    if (it.id == task.id) it.copy(isDone = checked) else it
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        // 🔹 Dialog for Add/Edit
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text(if (editingTask == null) "Add Task" else "Edit Task") },
                text = {
                    OutlinedTextField(
                        value = taskText,
                        onValueChange = { taskText = it },
                        placeholder = { Text("Enter task") }
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        if (taskText.isNotBlank()) {
                            if (editingTask == null) {
                                // Add new task
                                tasks = tasks + Task(id = tasks.size + 1, title = taskText)
                            } else {
                                // Update existing task
                                tasks = tasks.map {
                                    if (it.id == editingTask!!.id) it.copy(title = taskText) else it
                                }
                            }
                            showDialog = false
                            taskText = ""
                            editingTask = null
                        }
                    }) {
                        Text(if (editingTask == null) "Add" else "Update")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = {
                        showDialog = false
                        editingTask = null
                    }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isDone) MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
            else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f), // ✅ Prevent pushing out Edit/Delete
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = task.isDone,
                    onCheckedChange = { onToggle(it) }
                )
                Text(
                    text = task.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1, // ✅ Only one line
                    overflow = TextOverflow.Ellipsis, // ✅ Show ...
                    style = TextStyle(
                        textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Row {
                TextButton(onClick = onEdit) { Text("✏️ Edit") }
                TextButton(onClick = onDelete) { Text("🗑 Delete") }
            }
        }
    }
}
