package com.example.ui.history

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MedicalRecord
import com.example.data.model.UserProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalHistoryScreen(
    viewModel: MedicalHistoryViewModel,
    currentUser: UserProfile,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val isDecrypted by viewModel.isDecrypted.collectAsState()

    var showUploadDialog by remember { mutableStateOf(false) }

    // Form states
    var uploadTitle by remember { mutableStateOf("") }
    var uploadType by remember { mutableStateOf("Lab Report") }
    var uploadDoctor by remember { mutableStateOf("") }
    var uploadDate by remember { mutableStateOf("") }
    var uploadNotes by remember { mutableStateOf("") }

    // Init load records
    LaunchedEffect(currentUser) {
        viewModel.loadRecords(currentUser.uid)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        
        // Header Panel showing active lock status of Vault
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDecrypted) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isDecrypted) Icons.Default.LockOpen else Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (isDecrypted) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(28.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isDecrypted) "Records Decrypted (AES-256)" else "Secured HIPAA Vault",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (isDecrypted) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = if (isDecrypted) "Active session is displaying clean decrypted private records." else "All records are fully encrypted at rest using Aes-Gcm. Verification required.",
                        fontSize = 12.sp,
                        color = if (isDecrypted) MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                        lineHeight = 16.sp
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        viewModel.toggleDecryption()
                        val text = if (isDecrypted) "Vault Locked!" else "Vault Decrypted using AES-256 Key"
                        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDecrypted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(if (isDecrypted) "Lock" else "Unlock", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Action Options Area (Add records / upload prescriptions)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Prescriptions & Reports",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Button(
                onClick = { showUploadDialog = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("upload_document_btn")
            ) {
                Icon(Icons.Default.CloudUpload, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Upload PDF", fontWeight = FontWeight.SemiBold)
            }
        }

        // Document List
        Box(modifier = Modifier.weight(1f)) {
            when (val state = uiState) {
                is HistoryUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag("history_loading_indicator")
                    )
                }
                is HistoryUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(state.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("history_error_msg"))
                    }
                }
                is HistoryUiState.Success -> {
                    if (state.records.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.UploadFile, contentDescription = null, size = 48.dp, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Your secure vault is currently empty.",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.testTag("history_empty_msg")
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.testTag("history_records_list")
                        ) {
                            items(state.records) { record ->
                                RecordItemCard(record = record, isDecrypted = isDecrypted, onDecryptNote = { viewModel.decryptNotes(it) })
                            }
                        }
                    }
                }
            }
        }

        // Add Record / Upload PDF Dialog Form
        if (showUploadDialog) {
            AlertDialog(
                onDismissRequest = { showUploadDialog = false },
                title = { Text("Upload Secure PDF/Prescription", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = uploadTitle,
                            onValueChange = { uploadTitle = it },
                            label = { Text("Document Title (e.g. Blood Test Result)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("upload_title_input")
                        )

                        // Selector
                        Text("Record Type:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilterChip(
                                selected = uploadType == "Lab Report",
                                onClick = { uploadType = "Lab Report" },
                                label = { Text("Lab Report") },
                                modifier = Modifier.testTag("upload_type_lab")
                            )

                            FilterChip(
                                selected = uploadType == "Prescription",
                                onClick = { uploadType = "Prescription" },
                                label = { Text("Prescription") },
                                modifier = Modifier.testTag("upload_type_prescription")
                            )
                        }

                        OutlinedTextField(
                            value = uploadDoctor,
                            onValueChange = { uploadDoctor = it },
                            label = { Text("Prescribing Doctor (e.g. Dr. Carter)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("upload_doctor_input")
                        )

                        OutlinedTextField(
                            value = uploadDate,
                            onValueChange = { uploadDate = it },
                            label = { Text("Date (e.g. 2026-05-24)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("upload_date_input")
                        )

                        OutlinedTextField(
                            value = uploadNotes,
                            onValueChange = { uploadNotes = it },
                            label = { Text("Confidential Medical Notes / Triage details") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .testTag("upload_notes_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (uploadTitle.isNotEmpty() && uploadDoctor.isNotEmpty() && uploadDate.isNotEmpty()) {
                                viewModel.addRecord(
                                    currentUser.uid,
                                    uploadTitle,
                                    uploadType,
                                    uploadDoctor,
                                    uploadDate,
                                    uploadNotes
                                )
                                showUploadDialog = false
                                // Clear
                                uploadTitle = ""
                                uploadDoctor = ""
                                uploadDate = ""
                                uploadNotes = ""
                                Toast.makeText(context, "AES Encrypted Document Added successfully!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Please configure all fields correctly.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.testTag("upload_dialog_confirm_btn")
                    ) {
                        Text("Secure Upload & Encrypt")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showUploadDialog = false }) {
                        Text("Cancel")
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
private fun Icon(imageVector: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String?, size: androidx.compose.ui.unit.Dp, tint: Color) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = Modifier.size(size)
    )
}

@Composable
fun RecordItemCard(
    record: MedicalRecord,
    isDecrypted: Boolean,
    onDecryptNote: (String) -> String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("record_card_${record.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Prescribed by: ${record.doctorName}  •  ${record.date}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Color-coded badge matching document type
                val badgeColor = if (record.recordType == "Lab Report") MaterialTheme.colorScheme.primaryContainer else Color(0xFFE8F5E9)
                val badgeTextColor = if (record.recordType == "Lab Report") MaterialTheme.colorScheme.onPrimaryContainer else Color(0xFF2E7D32)

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = record.recordType,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor
                    )
                }
            }

            // Secure notes layout
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isDecrypted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)
                    )
                    .clip(RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isDecrypted) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (isDecrypted) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isDecrypted) "Decrypted Notes content:" else "AES-256 Protected Vault Information",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDecrypted) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isDecrypted) onDecryptNote(record.notes) else "e65fc18e97dd8a... (Decrypt to display plain-text medical records)",
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = if (isDecrypted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // PDF symbol download file representation
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = record.fileName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun Modifier.height(d: androidx.compose.ui.unit.Dp): Modifier {
    return this.then(Modifier.preferredHeight(d))
}

private fun Modifier.preferredHeight(height: androidx.compose.ui.unit.Dp): Modifier {
    return this.heightIn(min = height, max = height)
}
