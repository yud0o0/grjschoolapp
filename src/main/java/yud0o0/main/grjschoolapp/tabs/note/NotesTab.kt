package yud0o0.main.grjschoolapp.tabs.note

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import yud0o0.main.grjschoolapp.AppDatabase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesTab() {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val dao = db.noteDao()

    val notesList by dao.getAllNotes().collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var noteToEditTitle by remember { mutableStateOf<NoteEntity?>(null) }

    var noteToDelete by remember { mutableStateOf<NoteEntity?>(null) }

    var newNoteTitle by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                newNoteTitle = ""
                showAddDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Добавити нотатку")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (notesList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Нотаток поки що немає")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(notesList, key = { it.id }) { note ->
                        NoteItemCard(
                            note = note,
                            onContentChange = { updatedText ->
                                coroutineScope.launch {
                                    dao.updateNote(note.copy(content = updatedText))
                                }
                            },
                            onEditTitle = { noteToEditTitle = note },
                            onDelete = { noteToDelete = note }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Нова нотатка") },
            text = {
                OutlinedTextField(
                    value = newNoteTitle,
                    onValueChange = { newNoteTitle = it },
                    label = { Text("Назва нотатки") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newNoteTitle.isNotBlank()) {
                            coroutineScope.launch {
                                dao.insertNote(NoteEntity(title = newNoteTitle.trim(), content = ""))
                            }
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Створити")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Скасувати") }
            }
        )
    }

    noteToEditTitle?.let { note ->
        var editedTitle by remember { mutableStateOf(note.title) }

        AlertDialog(
            onDismissRequest = { noteToEditTitle = null },
            title = { Text("Перейменувати нотатку") },
            text = {
                OutlinedTextField(
                    value = editedTitle,
                    onValueChange = { editedTitle = it },
                    label = { Text("Назва") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editedTitle.isNotBlank()) {
                            coroutineScope.launch {
                                dao.updateNote(note.copy(title = editedTitle.trim()))
                            }
                            noteToEditTitle = null
                        }
                    }
                ) {
                    Text("Зберегти")
                }
            },
            dismissButton = {
                TextButton(onClick = { noteToEditTitle = null }) { Text("Скасувати") }
            }
        )
    }

    noteToDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { noteToDelete = null },
            title = { Text("Видалити нотатку?") },
            text = { Text("Ви впевнені, що хочете видалити «${note.title}»? Відновити її не вийде.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            dao.deleteNote(note)
                        }
                        noteToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Видалити")
                }
            },
            dismissButton = {
                TextButton(onClick = { noteToDelete = null }) {
                    Text("Відмінити")
                }
            }
        )
    }
}

@Composable
fun NoteItemCard(
    note: NoteEntity,
    onContentChange: (String) -> Unit,
    onEditTitle: () -> Unit,
    onDelete: () -> Unit
) {
    var textState by remember(note.id) { mutableStateOf(note.content) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = onEditTitle) {
                    Icon(Icons.Default.Edit, contentDescription = "Перейменувати", modifier = Modifier.size(20.dp))
                }

                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Видалити", modifier = Modifier.size(20.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = textState,
                onValueChange = {
                    textState = it
                    onContentChange(it)
                },
                placeholder = { Text("Введіть нотатку...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
        }
    }
}