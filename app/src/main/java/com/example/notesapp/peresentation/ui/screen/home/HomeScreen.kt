package com.example.notesapp.presentation.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.vector.ImageVector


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
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.notesapp.R
import com.example.notesapp.data.local.database.NoteDataBase
import com.example.notesapp.data.local.entity.Note
import com.example.notesapp.domain.repository.Repository
import com.example.notesapp.peresentation.navigation.Screens
import com.example.notesapp.peresentation.viewmodel.MainViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun HomeScreen(navController: NavController) {

    val context = LocalContext.current
    val database = remember { NoteDataBase.getDataBase(context) }
    val repository = remember { Repository(database) }
    val viewModel = remember { MainViewModel(repository) }

    val notes by viewModel.allNotes.observeAsState(emptyList())
    val selectedNotes = viewModel.selectedNotes

    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }

    val filteredNotes = if (searchQuery.isEmpty()) {
        notes
    } else {
        notes.filter { it.title.contains(searchQuery, true) }
    }

    Scaffold(
        containerColor = Color(0xFF1E1E1E),
        topBar = {
            if (selectedNotes.isNotEmpty()) {
                SelectionTopBar(
                    count = selectedNotes.size,
                    onDelete = { viewModel.deleteSelectedNotes() },
                    onClose = { viewModel.clearNoteSelection() }
                )
            } else {
                HomeTopBar(
                    isSearching, searchQuery,
                    { searchQuery = it },
                    {
                        isSearching = !isSearching
                        if (!isSearching) searchQuery = ""
                    })
            }
        },
        floatingActionButton = {
            if (selectedNotes.isEmpty()) {
                AddNoteFab {
                    navController.navigate(Screens.AddNotesScreen.route)
                }
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                if (filteredNotes.isEmpty()) {
                    item {
                        EmptyNotesContent(
                            modifier = Modifier.fillParentMaxSize()
                        )
                    }
                } else {
                    items(filteredNotes) { note ->
                        NoteItem(
                            note = note,
                            isSelected = selectedNotes.contains(note),
                            onLongPress = {
                                viewModel.toggleNoteSelection(note)
                            },
                            onClick = {
                                if (selectedNotes.isNotEmpty()) {
                                    viewModel.toggleNoteSelection(note)
                                }
                            },
                            navController = navController
                        )
                    }
                }
            }
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectionTopBar(
    count: Int,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    TopAppBar(
        title = { Text("$count selected", color = Color.White) },
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, null, tint = Color.White)
            }
        },
        actions = {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, null, tint = Color.Red)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF1E1E1E)
        )
    )
}

@Composable
fun NoteItem(
    note: Note,
    isSelected: Boolean,
    onLongPress: () -> Unit,
    onClick: () -> Unit,
    navController: NavController
) {
    val bgColor =
        if (isSelected) Color(0xFF3A3A3A) else Color(0xFF2A2A2A)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .combinedClickable(
                onClick = {
                    navController.navigate(
                        Screens.NotesDetailScreen.route +
                                "/${note.title}/${note.des}"
                    )
                },
                onLongClick = {
                    onLongPress()
                }
            )
            .padding(16.dp)
    ) {
        Text(
            text = note.title,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = note.des,
            fontSize = 14.sp,
            color = Color(0xFFBDBDBD),
            maxLines = 3
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    isSearching: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchToggle: () -> Unit
) {
    CenterAlignedTopAppBar(
        title = {
            if (isSearching) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    SearchTextField(
                        searchQuery = searchQuery,
                        onQueryChange = onSearchQueryChange,
                        onClearClick = {
                            onSearchQueryChange("")
                            onSearchToggle()
                        }
                    )
                }
            } else {
                Text(
                    text = "Notes",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.padding(end = 150.dp)
                )
            }
        },
        actions = {
            if (!isSearching) {
                Row(
                    modifier = Modifier.padding(end = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TopBarIcon(
                        icon = Icons.Outlined.Search,
                        onClick = { onSearchToggle() }
                    )
                    TopBarIcon(
                        icon = Icons.Outlined.Info,
                        onClick = { }
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF1E1E1E)
        )
    )
}

@Composable
fun TopBarIcon(icon: ImageVector, onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF2A2A2A))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White
        )
    }
}


@Composable
private fun EmptyNotesContent(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Empty Notes",
                modifier = Modifier.size(280.dp)
            )
            Text(
                text = "Create your first note!",
                fontSize = 16.sp,
                color = Color(0xFFBDBDBD)
            )
        }
    }
}

@Composable
private fun AddNoteFab(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = Color(0xFF2A2A2A),
        shape = CircleShape,
        modifier = Modifier.padding(bottom = 100.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add Note",
            tint = Color.White
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTextField(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit
) {
    TextField(
        value = searchQuery,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = TextStyle(
            fontSize = 14.sp,
            color = Color.White
        ),
        placeholder = {
            Text(
                text = "Search by the keyword...",
                fontSize = 14.sp,
                color = Color(0xFF9E9E9E)
            )
        },
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close search",
                tint = Color(0xFFBDBDBD),
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onClearClick() }
            )
        },
        shape = RoundedCornerShape(50),
        colors = TextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = Color.White,
            focusedContainerColor = Color(0xFF2B2B2B),
            unfocusedContainerColor = Color(0xFF2B2B2B),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp)
    )
}



