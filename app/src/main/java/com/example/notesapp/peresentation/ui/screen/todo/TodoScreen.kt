package com.example.notesapp.presentation.ui.todo

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.notesapp.R
import com.example.notesapp.data.local.database.NoteDataBase
import com.example.notesapp.data.local.entity.Todo
import com.example.notesapp.domain.repository.Repository
import com.example.notesapp.peresentation.navigation.Screens
import com.example.notesapp.peresentation.viewmodel.MainViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun TodoScreen(navController: NavController) {

    val context = LocalContext.current
    val database = remember { NoteDataBase.getDataBase(context) }
    val repository = remember { Repository(database) }
    val viewModel = remember { MainViewModel(repository) }

    val todos = viewModel.allTodos.observeAsState(emptyList())
    val selectedTodos = viewModel.selectedTodos

    val pendingTodos = todos.value.filter { !it.isDone }
    val completedTodos = todos.value.filter { it.isDone }

    Scaffold(containerColor = Color(0xFF1E1E1E), topBar = {
        if (selectedTodos.isNotEmpty()) {
            SelectionTopBarTodo(
                count = selectedTodos.size,
                onDelete = { viewModel.deleteSelectedTodos() },
                onClose = { viewModel.clearTodoSelection() })
        } else {
            TodoTopBar()
        }
    }, floatingActionButton = {
        if (selectedTodos.isEmpty()) {
            AddTodoFab { navController.navigate(Screens.TodoDetail.route) }
        }
    }) { paddingValues ->

        if (todos.value.isEmpty()) {
            EmptyTodoContent(modifier = Modifier.padding(paddingValues))
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (pendingTodos.isNotEmpty()) {
                    item { SectionTitle("Pending") }
                    items(pendingTodos) { todo ->
                        TodoItem(
                            todo = todo,
                            isSelected = selectedTodos.contains(todo),
                            onCheckedChange = { viewModel.updateTodo(todo.copy(isDone = it)) },
                            onLongPress = { viewModel.toggleTodoSelection(todo) },
                            onClick = {
                                if (selectedTodos.isNotEmpty()) viewModel.toggleTodoSelection(todo)
                            })
                    }
                }

                if (completedTodos.isNotEmpty()) {
                    item { SectionTitle("Completed", color = Color.Gray) }
                    items(completedTodos) { todo ->
                        TodoItem(
                            todo = todo,
                            isSelected = selectedTodos.contains(todo),
                            onCheckedChange = { viewModel.updateTodo(todo.copy(isDone = it)) },
                            onLongPress = { viewModel.toggleTodoSelection(todo) },
                            onClick = {
                                if (selectedTodos.isNotEmpty()) viewModel.toggleTodoSelection(todo)
                            })
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(text: String, color: Color = Color.White) {
    Text(
        text = text,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        color = color,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectionTopBarTodo(count: Int, onDelete: () -> Unit, onClose: () -> Unit) {
    TopAppBar(
        title = { Text("$count selected", color = Color.White) }, navigationIcon = {
        IconButton(onClick = onClose) { Icon(Icons.Default.Close, null, tint = Color.White) }
    }, actions = {
        IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, null, tint = Color.Red) }
    }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E1E1E))
    )
}

@Composable
fun TodoItem(
    todo: Todo,
    isSelected: Boolean = false,
    onCheckedChange: (Boolean) -> Unit,
    onLongPress: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) Color(0xFF444444) else Color(0xFF2A2A2A))
            .padding(16.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongPress),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = todo.isDone,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFF4CAF50),
                uncheckedColor = Color.White,
                checkmarkColor = Color.Black
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = todo.title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = if (todo.isDone) Color.Gray else Color.White,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoTopBar() {
    TopAppBar(
        title = {
        Text(
            "Todo",
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(start = 12.dp)
        )
    }, actions = {
        Row(
            modifier = Modifier.padding(end = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TopBarIcon(icon = Icons.Outlined.Info)
        }
    }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E1E1E))
    )
}

@Composable
private fun TopBarIcon(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF2A2A2A)), contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.White)
    }
}

@Composable
private fun EmptyTodoContent(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Empty Todo",
                modifier = Modifier.size(300.dp)
            )
            Text(text = "Create your first todo!", fontSize = 16.sp, color = Color(0xFFBDBDBD))
        }
    }
}

@Composable
private fun AddTodoFab(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = Color(0xFF2A2A2A),
        shape = CircleShape,
        modifier = Modifier.padding(bottom = 100.dp)
    ) {
        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Todo", tint = Color.White)
    }
}
