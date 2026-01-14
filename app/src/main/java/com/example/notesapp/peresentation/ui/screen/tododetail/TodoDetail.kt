package com.example.notesapp.presentation.ui.detail

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.notesapp.R
import com.example.notesapp.data.local.database.NoteDataBase
import com.example.notesapp.data.local.entity.Todo
import com.example.notesapp.domain.repository.Repository
import com.example.notesapp.peresentation.viewmodel.MainViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun TodoDetail(navController: NavController) {

    val context = LocalContext.current
    val database = remember { NoteDataBase.getDataBase(context) }
    val repository = remember { Repository(database) }
    val viewModel = remember { MainViewModel(repository) }

    var title by rememberSaveable { mutableStateOf("") }
    var showSaveDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color(0xFF1E1E1E),
        topBar = {
            TodoDetailTopBar(
                onBackClick = { navController.popBackStack() },
                onSaveClick = {
                    if (title.isNotBlank()) {
                        showSaveDialog = true
                    }
                }
            )
        }
    ) { paddingValues ->
        TodoDetailContent(
            title = title,
            onTitleChange = { title = it },
            modifier = Modifier.padding(paddingValues)
        )

        if (showSaveDialog) {
            SaveChangesDialogTodo(
                onDiscard = { showSaveDialog = false },
                onSave = {
                    viewModel.insertTodo(
                        Todo(title = title)
                    )
                    showSaveDialog = false
                    navController.popBackStack()
                }
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoDetailTopBar(
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    TopAppBar(
        title = {
            TodoDetailBarIcon(
                icon = R.drawable.chevron_left,
                onClick = onBackClick
            )
        },
        actions = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(end = 12.dp)
            ) {
                TodoDetailBarIcon(icon = R.drawable.visibility)
                TodoDetailBarIcon(
                    icon = R.drawable.save,
                    onClick = onSaveClick
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF1E1E1E)
        )
    )
}


@Composable
fun TodoDetailContent(
    title: String,
    onTitleChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        TodoNoteTextField(
            value = title,
            onValueChange = onTitleChange,
            placeholder = "Todo title",
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold,
            singleLine = true
        )
    }
}


@Composable
fun TodoNoteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.Normal,
    singleLine: Boolean = false
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(text = placeholder, fontSize = fontSize, color = Color.Gray)
        },
        textStyle = TextStyle(
            fontSize = fontSize,
            fontWeight = fontWeight,
            color = Color.White
        ),
        singleLine = singleLine,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Color.White
        ),
        modifier = modifier.fillMaxWidth()
    )
}


@Composable
fun TodoDetailBarIcon(
    icon: Int,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF2A2A2A))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}


@Composable
fun SaveChangesDialogTodo(
    onDiscard: () -> Unit,
    onSave: () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = {}) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF2A2A2A))
                .padding(20.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Icon(
                    painter = painterResource(id = R.drawable.info_outline),
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(32.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Save changes?",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DialogButtonTodo(
                        text = "Discard",
                        color = Color.Red,
                        modifier = Modifier.weight(1f),
                        onClick = onDiscard
                    )

                    DialogButtonTodo(
                        text = "Save",
                        color = Color(0xFF2ECC71),
                        modifier = Modifier.weight(1f),
                        onClick = onSave
                    )
                }

            }
        }
    }
}


@Composable
fun DialogButtonTodo(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(color)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}
