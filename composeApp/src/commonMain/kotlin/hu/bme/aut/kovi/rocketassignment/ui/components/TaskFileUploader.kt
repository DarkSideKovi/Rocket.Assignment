package hu.bme.aut.kovi.rocketassignment.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.darkrockstudios.libraries.mpfilepicker.FilePicker
import kotlinx.coroutines.launch

@Composable
fun TaskFileUploader(
    taskId: String,
    onFileUploadFinished: (taskId: String, fileName: String, fileBytes: ByteArray) -> Unit
) {
    var showFilePicker by remember { mutableStateOf(false) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var readError by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    Column(horizontalAlignment = Alignment.End) {
        OutlinedButton(
            onClick = {
                readError = null
                showFilePicker = true
            },
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Icon(Icons.Default.AttachFile, contentDescription = "Fájl csatolása")
            Spacer(modifier = Modifier.width(8.dp))
            Text(selectedFileName ?: "Fájl kiválasztása")
        }

        if (readError != null) {
            Text(
                text = readError!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }

    FilePicker(
        show = showFilePicker,
        fileExtensions = listOf("pdf", "zip", "png", "jpg", "docx", "kt", "java", "cs", "py", "js")
    ) { platformFile ->
        showFilePicker = false

        if (platformFile != null) {
            val fileName = platformFile.path.substringAfterLast('/').substringAfterLast('\\')

            coroutineScope.launch {
                try {
                    val bytes = platformFile.getFileByteArray()
                    selectedFileName = fileName
                    readError = null
                    onFileUploadFinished(taskId, fileName, bytes)
                } catch (e: Exception) {
                    selectedFileName = null
                    readError = "A fájl beolvasása nem sikerült."
                }
            }
        }
    }
}