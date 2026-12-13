package com.swordforge.app.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class AppTab(val label: String) {
    Files("Files"), Study("Study"), Settings("Settings")
}

private data class PdfPage(val bitmap: Bitmap, val count: Int)

@Composable
fun SwordForgeApp() {
    val context = LocalContext.current
    var tab by remember { mutableStateOf(AppTab.Files) }
    var root by remember { mutableStateOf<DocumentFile?>(null) }
    var directory by remember { mutableStateOf<DocumentFile?>(null) }
    var selectedFile by remember { mutableStateOf<DocumentFile?>(null) }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { context.contentResolver.takePersistableUriPermission(uri, flags) }
            DocumentFile.fromTreeUri(context, uri)?.let {
                root = it
                directory = it
            }
        }
    }

    MaterialTheme(
        colorScheme = androidx.compose.material3.darkColorScheme(
            primary = Color(0xFFFBBF24),
            background = Color(0xFF09090B),
            surface = Color(0xFF151519)
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        AppTab.values().forEach { item ->
                            NavigationBarItem(
                                selected = tab == item,
                                onClick = { tab = item },
                                icon = { Text(item.label.take(1)) },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                        Text("SWORDFORGE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(
                            when (tab) {
                                AppTab.Files -> "Your files"
                                AppTab.Study -> "Study workspace"
                                AppTab.Settings -> "Preferences"
                            },
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }

                    when (tab) {
                        AppTab.Files -> FileBrowser(
                            root = root,
                            directory = directory,
                            onPickFolder = { folderPicker.launch(null) },
                            onNavigate = { directory = it },
                            onOpen = {
                                selectedFile = it
                                tab = AppTab.Study
                            }
                        )
                        AppTab.Study -> StudyWorkspace(
                            file = selectedFile,
                            onBrowse = { tab = AppTab.Files }
                        )
                        AppTab.Settings -> SettingsPage()
                    }
                }
            }
        }
    }
}

@Composable
private fun FileBrowser(
    root: DocumentFile?,
    directory: DocumentFile?,
    onPickFolder: () -> Unit,
    onNavigate: (DocumentFile) -> Unit,
    onOpen: (DocumentFile) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("A private workspace on your device", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Choose a folder. SwordForge only sees the files inside the folder you explicitly select.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onPickFolder) { Text(if (root == null) "Choose a folder" else "Change folder") }
            }
        }

        if (directory == null || root == null) {
            Text(
                "Your files will appear here after you select a folder.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(directory.name ?: "Folder", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (directory.uri == root.uri) "Workspace root" else "Inside selected folder",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (directory.uri != root.uri) {
                OutlinedButton(onClick = { onNavigate(directory.parentFile ?: root) }) { Text("Up") }
            }
        }

        val children = remember(directory) {
            directory.listFiles().sortedWith(
                compareBy<DocumentFile> { !it.isDirectory }
                    .thenBy { it.name.orEmpty().lowercase() }
            )
        }

        if (children.isEmpty()) {
            Text("This folder is empty.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(children, key = { it.uri.toString() }) { file ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            if (file.isDirectory) onNavigate(file) else onOpen(file)
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name ?: "Unnamed item", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    if (file.isDirectory) "Folder" else file.type ?: "File",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                if (file.isDirectory) "OPEN" else "READ",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyWorkspace(file: DocumentFile?, onBrowse: () -> Unit) {
    val context = LocalContext.current
    val key = file?.uri?.toString().orEmpty()
    val preferences = remember(context) {
        context.getSharedPreferences("swordforge-study-notes", Context.MODE_PRIVATE)
    }
    var note by remember(key) {
        mutableStateOf(if (key.isBlank()) "" else preferences.getString(key, "").orEmpty())
    }
    var saved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (file == null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Bring a document into your study space", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Open a PDF, Markdown file or text document. Your notes stay on this device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onBrowse) { Text("Browse files") }
                }
            }
            return
        }

        Text(file.name ?: "Document", style = MaterialTheme.typography.titleMedium)
        DocumentPreview(file)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Study notes", style = MaterialTheme.typography.titleMedium)
                    if (saved) Text("Saved locally", color = MaterialTheme.colorScheme.primary)
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it; saved = false },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Definitions, questions, calculations or observations…") },
                    minLines = 4
                )
                Button(onClick = {
                    preferences.edit().putString(key, note).apply()
                    saved = true
                }) { Text("Save notes") }
            }
        }
    }
}

@Composable
private fun DocumentPreview(file: DocumentFile) {
    val context = LocalContext.current
    val uri = file.uri
    var text by remember(uri) { mutableStateOf<String?>(null) }
    var pdf by remember(uri) { mutableStateOf<PdfPage?>(null) }
    var pageIndex by remember(uri) { mutableIntStateOf(0) }
    var error by remember(uri) { mutableStateOf<String?>(null) }
    var loading by remember(uri) { mutableStateOf(true) }

    LaunchedEffect(uri, pageIndex) {
        loading = true
        error = null
        text = null
        try {
            val mime = context.contentResolver.getType(uri).orEmpty()
            val isPdf = mime == "application/pdf" || file.name.orEmpty().endsWith(".pdf", true)
            if (isPdf) {
                pdf = withContext(Dispatchers.IO) { renderPage(context, uri, pageIndex) }
            } else {
                text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText().take(60000) }
                        ?: throw IllegalStateException("Could not open this document.")
                }
                pdf = null
            }
        } catch (exception: Exception) {
            error = exception.message ?: "Unable to preview this document."
            pdf = null
        } finally {
            loading = false
        }
    }

    DisposableEffect(pdf?.bitmap) {
        val bitmap = pdf?.bitmap
        onDispose { bitmap?.recycle() }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when {
                loading -> Text("Loading document…")
                error != null -> Text(error ?: "Preview failed", color = MaterialTheme.colorScheme.error)
                pdf != null -> {
                    Image(
                        painter = BitmapPainter(pdf!!.bitmap.asImageBitmap()),
                        contentDescription = "PDF page",
                        modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        OutlinedButton(enabled = pageIndex > 0, onClick = { pageIndex -= 1 }) { Text("Previous") }
                        Text("Page " + (pageIndex + 1) + " of " + pdf!!.count)
                        OutlinedButton(enabled = pageIndex < pdf!!.count - 1, onClick = { pageIndex += 1 }) { Text("Next") }
                    }
                }
                text != null -> Text(
                    text.orEmpty(),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                    style = MaterialTheme.typography.bodyMedium
                )
                else -> Text(
                    "This file type does not have an in-app preview yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun renderPage(context: Context, uri: Uri, requestedPage: Int): PdfPage {
    val descriptor = context.contentResolver.openFileDescriptor(uri, "r")
        ?: throw IllegalStateException("The PDF could not be opened.")
    val renderer = PdfRenderer(descriptor)
    try {
        if (renderer.pageCount == 0) throw IllegalStateException("This PDF has no pages.")
        val page = renderer.openPage(requestedPage.coerceIn(0, renderer.pageCount - 1))
        try {
            val width = 1200
            val height = (width.toFloat() * page.height / page.width).toInt().coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            return PdfPage(bitmap, renderer.pageCount)
        } finally {
            page.close()
        }
    } finally {
        renderer.close()
        descriptor.close()
    }
}

@Composable
private fun SettingsPage() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Local-first storage", style = MaterialTheme.typography.titleMedium)
                Text("SwordForge uses folders you explicitly select. The starter keeps study notes on-device.")
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Google Drive", style = MaterialTheme.typography.titleMedium)
                Text("Drive OAuth and sync are not included in the tracked starter. Reintegrate and verify the existing connector before enabling it.")
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("AI assistance", style = MaterialTheme.typography.titleMedium)
                Text("AI study assistance is a future optional service. Local file browsing and reading remain available without an AI subscription.")
            }
        }
    }
}
