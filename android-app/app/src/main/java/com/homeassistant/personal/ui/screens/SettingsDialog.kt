package com.homeassistant.personal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.homeassistant.personal.data.DiscoveredEntities
import com.homeassistant.personal.data.HaConfig
import com.homeassistant.personal.ui.theme.HaColors

@Composable
fun SettingsDialog(
    initialConfig: HaConfig,
    discovered: DiscoveredEntities,
    connectionMessage: String?,
    onDismiss: () -> Unit,
    onTestConnection: (HaConfig) -> Unit,
    onSave: (HaConfig) -> Unit
) {
    var userName by remember { mutableStateOf(initialConfig.userName) }
    var demoMode by remember { mutableStateOf(initialConfig.demoMode) }
    var darkMode by remember { mutableStateOf(initialConfig.darkMode) }
    var keepScreenOn by remember { mutableStateOf(initialConfig.keepScreenOn) }
    var baseUrl by remember { mutableStateOf(initialConfig.baseUrl) }
    var externalUrl by remember { mutableStateOf(initialConfig.externalUrl) }
    var accessToken by remember { mutableStateOf(initialConfig.accessToken) }
    var vacuumEntity by remember { mutableStateOf(initialConfig.vacuumEntityId) }
    var tvEntity by remember { mutableStateOf(initialConfig.tvEntityId) }
    var shieldEntity by remember { mutableStateOf(initialConfig.shieldEntityId) }
    var shieldRemoteEntity by remember { mutableStateOf(initialConfig.shieldRemoteEntityId) }

    fun buildCurrentConfig() = HaConfig(
        baseUrl = baseUrl,
        externalUrl = externalUrl,
        accessToken = accessToken,
        userName = userName,
        demoMode = demoMode,
        darkMode = darkMode,
        keepScreenOn = keepScreenOn,
        vacuumEntityId = vacuumEntity,
        tvEntityId = tvEntity,
        shieldEntityId = shieldEntity,
        shieldRemoteEntityId = shieldRemoteEntity
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = HaColors.CardSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Configuration", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HaColors.TextPrimary)
                    Text(
                        text = "v${com.homeassistant.personal.BuildConfig.VERSION_NAME}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HaColors.AmberPrimary
                    )
                }

                SettingsToggleRow(
                    title = "Thème sombre",
                    subtitle = "Interface sombre reposante",
                    checked = darkMode,
                    onCheckedChange = { darkMode = it }
                )

                SettingsToggleRow(
                    title = "Mode Tablette murale",
                    subtitle = "Garder l'écran toujours actif (touchez l'horloge pour le mode veille)",
                    checked = keepScreenOn,
                    onCheckedChange = { keepScreenOn = it }
                )

                SettingsToggleRow(
                    title = "Mode Démo",
                    subtitle = "Désactivez pour connecter Home Assistant OS (WebSocket temps réel)",
                    checked = demoMode,
                    onCheckedChange = { demoMode = it }
                )

                OutlinedTextField(
                    value = userName,
                    onValueChange = { userName = it },
                    label = { Text("Prénom / Nom de la maison") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!demoMode) {
                    OutlinedTextField(
                        value = baseUrl,
                        onValueChange = { baseUrl = it },
                        label = { Text("URL Locale Home Assistant OS") },
                        placeholder = { Text("http://192.168.1.50") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = externalUrl,
                        onValueChange = { externalUrl = it },
                        label = { Text("URL Externe (Tailscale / Nabu Casa - optionnel)") },
                        placeholder = { Text("http://homeassistant.tailxxxx.ts.net") },
                        supportingText = { Text("Utilisée automatiquement hors de la maison (Tailscale actif sur le téléphone)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = accessToken,
                        onValueChange = { accessToken = it },
                        label = { Text("Jeton d'accès longue durée (Token)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = { onTestConnection(buildCurrentConfig()) },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tester & Découvrir les entités", color = HaColors.TextPrimary)
                    }

                    if (!connectionMessage.isNullOrBlank()) {
                        Text(
                            text = connectionMessage,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (connectionMessage.startsWith("Connecté")) HaColors.EmeraldPrimary else HaColors.RosePrimary
                        )
                    }

                    Text(
                        text = "Entités (lumières, volets, scènes & capteurs détectés auto)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HaColors.TextSecondary
                    )

                    EntityPickerField(
                        label = "Entité Robot Aspirateur",
                        value = vacuumEntity,
                        onValueChange = { vacuumEntity = it },
                        suggestions = discovered.vacuums
                    )

                    EntityPickerField(
                        label = "Entité TV (media_player)",
                        value = tvEntity,
                        onValueChange = { tvEntity = it },
                        suggestions = discovered.mediaPlayers
                    )

                    EntityPickerField(
                        label = "Entité NVIDIA Shield (media_player)",
                        value = shieldEntity,
                        onValueChange = { shieldEntity = it },
                        suggestions = discovered.mediaPlayers
                    )

                    EntityPickerField(
                        label = "Entité Télécommande Shield (remote)",
                        value = shieldRemoteEntity,
                        onValueChange = { shieldRemoteEntity = it },
                        suggestions = discovered.remotes
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Annuler", color = HaColors.TextPrimary)
                    }
                    Button(
                        onClick = { onSave(buildCurrentConfig()) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HaColors.DarkButton,
                            contentColor = HaColors.DarkButtonContent
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Enregistrer")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
            Text(subtitle, fontSize = 11.sp, color = HaColors.TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = HaColors.AmberPrimary)
        )
    }
}

@Composable
private fun EntityPickerField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<String>
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (suggestions.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                suggestions.forEach { entityId ->
                    val selected = entityId == value
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) HaColors.DarkButton else HaColors.CardSurfaceMuted)
                            .clickable { onValueChange(entityId) }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = entityId,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (selected) HaColors.DarkButtonContent else HaColors.TextPrimary
                        )
                    }
                }
            }
        }
    }
}
