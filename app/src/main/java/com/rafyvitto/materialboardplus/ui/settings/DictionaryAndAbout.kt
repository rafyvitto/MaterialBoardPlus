package com.rafyvitto.materialboardplus.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.dp
import com.rafyvitto.materialboardplus.ui.components.PageScaffold
import com.rafyvitto.materialboardplus.ui.components.SectionHeader
import com.rafyvitto.materialboardplus.ui.components.SettingIcon
import com.rafyvitto.materialboardplus.ui.components.SettingText
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveButton
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveButtonVariant
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveSegmentedColumn
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveSegmentedRow

/** Learned / personal words and words removed from suggestions (like FUTO's word blacklist). */
@Composable
fun PersonalDictionaryScreen(vm: SettingsViewModel) {
    var newWord by rememberSaveable { mutableStateOf("") }
    PageScaffold(title = "Personal dictionary", onBack = { vm.back() }) { padding ->
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newWord,
                    onValueChange = { newWord = it.replace(" ", "") },
                    label = { Text("Add a word") },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {
                        if (newWord.isNotBlank()) vm.addWord(newWord)
                        newWord = ""
                    },
                ) { Icon(Icons.Filled.Add, contentDescription = "Add") }
            }

            SectionHeader("Learned words (${vm.learnedWords.size})")
            if (vm.learnedWords.isEmpty()) {
                Hint("Words you type often, or keep after undoing a correction, appear here. They're never auto-corrected.")
            } else {
                ExpressiveSegmentedColumn {
                    vm.learnedWords.forEachIndexed { i, (word, count) ->
                        ExpressiveSegmentedRow(index = i, count = vm.learnedWords.size) {
                            SettingIcon(Icons.Filled.Psychology)
                            SettingText(word, "Used $count×", Modifier.weight(1f))
                            IconButton(onClick = { vm.removeWord(word) }) { Icon(Icons.Outlined.Delete, contentDescription = "Remove $word") }
                        }
                    }
                }
            }

            SectionHeader("Removed from suggestions (${vm.blockedWords.size})")
            if (vm.blockedWords.isEmpty()) {
                Hint("Long-press a suggestion on the keyboard to stop it from being suggested.")
            } else {
                ExpressiveSegmentedColumn {
                    vm.blockedWords.forEachIndexed { i, word ->
                        ExpressiveSegmentedRow(index = i, count = vm.blockedWords.size) {
                            SettingIcon(Icons.Filled.Block)
                            SettingText(word, null, Modifier.weight(1f))
                            IconButton(onClick = { vm.unblock(word) }) { Icon(Icons.Outlined.Restore, contentDescription = "Restore $word") }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            var confirm by rememberSaveable { mutableStateOf(false) }
            if (!confirm) {
                ExpressiveButton(onClick = { confirm = true }, variant = ExpressiveButtonVariant.DESTRUCTIVE) {
                    Text("Delete everything learned")
                }
            } else {
                Text("This deletes learned words, word pairs and removed words. Continue?", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    TextButton(onClick = { confirm = false }) { Text("Cancel") }
                    ExpressiveButton(onClick = { vm.clearLearned(); confirm = false }, variant = ExpressiveButtonVariant.DESTRUCTIVE) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
    )
}
