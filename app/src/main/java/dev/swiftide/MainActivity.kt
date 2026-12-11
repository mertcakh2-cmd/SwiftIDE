package dev.swiftide

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.zip.ZipFile

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SwiftIDEApp() }
    }
}

private enum class Screen(val label: String) {
    HOME("Home"), PROJECTS("Projects"), EDITOR("Editor"), IPA("IPA Lab"), TOOLS("Tools")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwiftIDEApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var screen by remember { mutableStateOf(Screen.HOME) }
    var status by remember { mutableStateOf("Your iOS workspace is ready.") }
    var ipaName by remember { mutableStateOf("") }
    var ipaEntries by remember { mutableStateOf<List<String>>(emptyList()) }
    var source by remember { mutableStateOf(
        "import Foundation\\n\\nstruct MyApp {\\n    static func main() {\\n        print(\\"Hello from SwiftIDE\\")\\n    }\\n}\\n"
    ) }
    var savedFile by remember { mutableStateOf("Hello.swift") }

    val ipaPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val destination = File(context.cacheDir, "imported-${System.currentTimeMillis()}.ipa")
                context.contentResolver.openInputStream(uri)!!.use { input ->
                    destination.outputStream().use { output -> input.copyTo(output) }
                }
                val listing = ZipFile(destination).use { zip ->
                    zip.entries().asSequence().map { it.name }.take(500).toList()
                }
                ipaName = destination.name
                ipaEntries = listing
                status = "Imported archive: ${listing.size} entries found."
            }.onFailure { status = "IPA import failed: ${it.message}" }
        }
    }

    val savePicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/x-swift")) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(source) }
                status = "Swift source exported."
            }.onFailure { status = "Save failed: ${it.message}" }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFB7A1FF),
            secondary = Color(0xFF83DCC7),
            background = Color(0xFF0D0E12),
            surface = Color(0xFF171922),
            surfaceVariant = Color(0xFF242633)
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("SwiftIDE", style = MaterialTheme.typography.titleLarge)
                            Text("iOS development workspace", style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    actions = {
                        IconButton(onClick = { status = "SwiftIDE 0.1.0 • Android workspace + macOS build worker" }) {
                            Icon(Icons.Default.Info, contentDescription = "About")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    Screen.entries.forEach { item ->
                        NavigationBarItem(
                            selected = screen == item,
                            onClick = { screen = item },
                            icon = {
                                Icon(
                                    when (item) {
                                        Screen.HOME -> Icons.Default.Home
                                        Screen.PROJECTS -> Icons.Default.Folder
                                        Screen.EDITOR -> Icons.Default.Code
                                        Screen.IPA -> Icons.Default.Archive
                                        Screen.TOOLS -> Icons.Default.Build
                                    }, contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { Text(status, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }

                when (screen) {
                    Screen.HOME -> {
                        item {
                            Text("Build iOS apps on Android.", style = MaterialTheme.typography.headlineMedium)
                            Text("Write Swift, inspect IPA archives and connect to a macOS Xcode builder.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        item {
                            FeatureCard("Open code editor", "Edit a Swift source file.", Icons.Default.Code) {
                                screen = Screen.EDITOR
                            }
                        }
                        item {
                            FeatureCard("Import an IPA", "Inspect an existing iOS app archive.", Icons.Default.Archive) {
                                screen = Screen.IPA
                            }
                        }
                        item {
                            FeatureCard("Remote iOS build", "Use a macOS runner for Xcode compilation and simulator testing.", Icons.Default.Cloud) {
                                screen = Screen.TOOLS
                            }
                        }
                        item { InfoPanel() }
                    }
                    Screen.PROJECTS -> {
                        item {
                            Text("Projects", style = MaterialTheme.typography.headlineMedium)
                            Text("Starter workspace", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        item {
                            FeatureCard("Swift starter", "Hello.swift is ready in the samples folder.", Icons.Default.Description) {
                                source = "import Foundation\\n\\nprint(\\"Hello from SwiftIDE\\")\\n"
                                savedFile = "Hello.swift"
                                screen = Screen.EDITOR
                            }
                        }
                    }
                    Screen.EDITOR -> {
                        item {
                            Text("Code Editor", style = MaterialTheme.typography.headlineMedium)
                            OutlinedTextField(
                                value = savedFile,
                                onValueChange = { savedFile = it },
                                label = { Text("File name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth().heightIn(min = 300.dp),
                                shape = MaterialTheme.shapes.large,
                                color = Color(0xFF101116),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF343746))
                            ) {
                                BasicTextField(
                                    value = source,
                                    onValueChange = { source = it },
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color(0xFFE5E1F5), fontFamily = FontFamily.Monospace
                                    )
                                )
                            }
                        }
                        item {
                            Button(onClick = { savePicker.launch(savedFile.ifBlank { "Main.swift" }) }) {
                                Icon(Icons.Default.Save, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Export Swift file")
                            }
                        }
                        item {
                            Text("This is a basic source editor, not yet a full language server: syntax highlighting, autocomplete and diagnostics are future modules.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Screen.IPA -> {
                        item {
                            Text("IPA Lab", style = MaterialTheme.typography.headlineMedium)
                            Text("Import an .ipa file and browse its archive entries. The app does not execute iOS binaries.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        item {
                            Button(onClick = { ipaPicker.launch(arrayOf("*/*")) }) {
                                Icon(Icons.Default.FileOpen, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Import IPA")
                            }
                        }
                        if (ipaName.isNotBlank()) item { Text("Loaded: $ipaName", style = MaterialTheme.typography.titleMedium) }
                        if (ipaEntries.isEmpty()) {
                            item { Text("No IPA imported yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        } else {
                            items(ipaEntries) { entry ->
                                ListItem(
                                    headlineContent = { Text(entry, style = MaterialTheme.typography.bodySmall) },
                                    leadingContent = { Icon(Icons.Default.InsertDriveFile, null) }
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            }
                        }
                    }
                    Screen.TOOLS -> {
                        item {
                            Text("Build & tools", style = MaterialTheme.typography.headlineMedium)
                            Text("Android is the control center. Apple toolchain tasks run on macOS.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        item { FeatureCard("Xcode build worker", "GitHub Actions macOS workflow scaffold is in .github/workflows.", Icons.Default.CloudQueue) { status = "Add an Xcode project and scheme before running the workflow." } }
                        item { FeatureCard("Native C/C++", "NDK and CMake starter module included.", Icons.Default.Memory) { status = "Native module scaffold: native/CMakeLists.txt." } }
                        item { FeatureCard("AIDL service", "Build service IPC contract included.", Icons.Default.SyncAlt) { status = "AIDL interfaces are under app/src/main/aidl." } }
                        item { FeatureCard("Language samples", "Swift, Objective-C and Python examples included.", Icons.Default.Code) { status = "See the samples/ and tools/ folders." } }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(Icons.Default.ChevronRight, null)
        }
    }
}

@Composable
private fun InfoPanel() {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Important", style = MaterialTheme.typography.titleMedium)
            Text("Android cannot run Xcode or the iOS Simulator. Genuine IPA builds, Apple signing and simulator testing require macOS and Apple's tools.")
        }
    }
}
