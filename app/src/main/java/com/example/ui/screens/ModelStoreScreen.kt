package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AlderModelOption
import com.example.data.ModelRequestDoc
import com.example.data.UserProfileDoc
import com.example.ui.components.ClaudeSparkLogo
import com.example.ui.theme.KlaudThemeTokens
import com.example.ui.theme.NewsreaderFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModelStoreScreen(
    profile: UserProfileDoc?,
    selectedModel: AlderModelOption,
    myRequests: List<ModelRequestDoc>,
    isAdmin: Boolean,
    onSelectAndUseModel: (AlderModelOption) -> Unit,
    onSubmitUnlockRequest: (AlderModelOption, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = KlaudThemeTokens.colors
    var requestingModel by remember { mutableStateOf<AlderModelOption?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Column(modifier = Modifier.padding(top = 8.dp, bottom = 14.dp)) {
                Text(
                    text = "Alder modellari",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = NewsreaderFontFamily
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "1 ta bepul model doim ochiq. 4 ta ixtisoslashgan modelni faollashtirib ishlating.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.inkMuted
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(AlderModelOption.entries, key = { it.id }) { model ->
                    val unlocked = isAdmin || model.isFreeModel || (profile?.isModelUnlocked(model.id) == true)
                    val isCurrent = model == selectedModel
                    val pendingReq = myRequests.firstOrNull { it.modelId == model.id && it.status == "pending" }
                    val rejectedReq = myRequests.firstOrNull { it.modelId == model.id && it.status == "rejected" }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isCurrent && unlocked) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        } else {
                            ext.composerBackground
                        },
                        border = BorderStroke(
                            width = if (isCurrent && unlocked) 1.5.dp else 1.dp,
                            color = if (isCurrent && unlocked) MaterialTheme.colorScheme.primary else ext.borderSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("store_model_${model.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(
                                            if (unlocked) {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant
                                            },
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ClaudeSparkLogo(
                                        size = 24.dp,
                                        color = if (unlocked) MaterialTheme.colorScheme.primary else ext.inkMuted
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = model.displayName,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontFamily = NewsreaderFontFamily
                                            ),
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (model.isFreeModel) {
                                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f)
                                            } else {
                                                MaterialTheme.colorScheme.primaryContainer
                                            }
                                        ) {
                                            Text(
                                                text = if (model.isFreeModel) "Bepul" else model.priceLabelUz,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = if (model.isFreeModel) {
                                                    MaterialTheme.colorScheme.tertiary
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                },
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = model.taglineUz,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.inkMuted
                                    )
                                }
                                Icon(
                                    imageVector = when {
                                        unlocked -> Icons.Outlined.CheckCircle
                                        pendingReq != null -> Icons.Outlined.HourglassTop
                                        else -> Icons.Outlined.Lock
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        unlocked -> MaterialTheme.colorScheme.tertiary
                                        pendingReq != null -> MaterialTheme.colorScheme.primary
                                        else -> ext.inkMuted
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Text(
                                text = model.descriptionUz,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                model.capabilitiesUz.forEach { cap ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = cap,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            if (!unlocked && rejectedReq?.adminReply != null) {
                                Text(
                                    text = "So'rov javobi: ${rejectedReq.adminReply}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            when {
                                unlocked && isCurrent -> {
                                    OutlinedButton(
                                        onClick = { onSelectAndUseModel(model) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Hozir faol — suhbatga o'tish")
                                    }
                                }
                                unlocked -> {
                                    Button(
                                        onClick = { onSelectAndUseModel(model) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Tanlash va ishlatish")
                                    }
                                }
                                pendingReq != null -> {
                                    OutlinedButton(
                                        onClick = {},
                                        enabled = false,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.HourglassTop,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("So'rov yuborilgan — tasdiq kutilmoqda")
                                    }
                                }
                                else -> {
                                    Button(
                                        onClick = { requestingModel = model },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.onBackground,
                                            contentColor = MaterialTheme.colorScheme.background
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Sotib olish / Ruxsat so'rash")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    requestingModel?.let { model ->
        var note by remember(model) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { requestingModel = null },
            title = {
                Text(
                    "${model.displayName} so'rovi",
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = NewsreaderFontFamily)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Administrator so'rovingizni ko'rib chiqib, ushbu modelni hisobingizga biriktiradi va sizga bildirishnoma yuboradi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Izoh (ixtiyoriy)") },
                        placeholder = { Text("Nima uchun ushbu model kerak…") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitUnlockRequest(model, note)
                        requestingModel = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("So'rov yuborish", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { requestingModel = null }) {
                    Text("Bekor qilish")
                }
            }
        )
    }
}
