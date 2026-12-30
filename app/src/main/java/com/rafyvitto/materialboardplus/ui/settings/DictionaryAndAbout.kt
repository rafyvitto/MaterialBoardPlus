package com.rafyvitto.materialboardplus.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafyvitto.materialboardplus.ui.components.PageScaffold
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveButton
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveButtonVariant

/** Learned / personal words and words removed from suggestions (like FUTO's word blacklist). */
@Composable
fun PersonalDictionaryScreen(vm: SettingsViewModel) {
    PageScaffold(title = "Personal dictionary", onBack = { vm.back() }) { padding ->
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            PersonalDictionaryContent(vm = vm)
        }
    }
}

@Composable
internal fun PersonalDictionaryContent(vm: SettingsViewModel) {
    val cs = MaterialTheme.colorScheme
    var newWord by rememberSaveable { mutableStateOf("") }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = newWord,
            onValueChange = { newWord = it.replace(" ", "") },
            label = { Text("Add a word") },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.weight(1f),
        )
        IconButton(
            onClick = {
                if (newWord.isNotBlank()) vm.addWord(newWord)
                newWord = ""
            },
        ) { Icon(Icons.Filled.Add, contentDescription = "Add") }
    }

    SettingsSectionGroup(
        title = "Learned words (${vm.learnedWords.size})",
        footer = if (vm.learnedWords.isEmpty()) {
            "Words you type often, or keep after undoing a correction, appear here. They're never auto-corrected."
        } else null,
    ) {
        if (vm.learnedWords.isEmpty()) {
            Text(
                text = "No learned words yet",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            )
        } else {
            vm.learnedWords.forEachIndexed { i, (word, count) ->
                if (i > 0) SettingsRowDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SettingsIconTile(Icons.Filled.Psychology, tint = cs.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(word, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text("Used ${count}×", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    IconButton(onClick = { vm.removeWord(word) }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Remove $word")
                    }
                }
            }
        }
    }

    SettingsSectionGroup(
        title = "Removed from suggestions (${vm.blockedWords.size})",
        footer = if (vm.blockedWords.isEmpty()) {
            "Long-press a suggestion on the keyboard to stop it from being suggested."
        } else null,
    ) {
        if (vm.blockedWords.isEmpty()) {
            Text(
                text = "No removed words",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            )
        } else {
            vm.blockedWords.forEachIndexed { i, word ->
                if (i > 0) SettingsRowDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SettingsIconTile(Icons.Filled.Block, tint = cs.secondary)
                    Text(
                        text = word,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { vm.unblock(word) }) {
                        Icon(Icons.Outlined.Restore, contentDescription = "Restore $word")
                    }
                }
            }
        }
    }

    var confirm by rememberSaveable { mutableStateOf(false) }
    if (!confirm) {
        ExpressiveButton(
            onClick = { confirm = true },
            variant = ExpressiveButtonVariant.DESTRUCTIVE,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Delete everything learned")
        }
    } else {
        SettingsSectionGroup(title = "Confirm reset") {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    "This deletes learned words, word pairs and removed words. Continue?",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { confirm = false }) { Text("Cancel") }
                    ExpressiveButton(
                        onClick = { vm.clearLearned(); confirm = false },
                        variant = ExpressiveButtonVariant.DESTRUCTIVE,
                    ) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}
