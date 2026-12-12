package com.nexo.kotoba

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingDialog(store: Store, onDone: () -> Unit) {
    var step by remember { mutableStateOf(0) }
    var native by remember { mutableStateOf("ar") }
    var target by remember { mutableStateOf("ja") }

    AlertDialog(
        onDismissRequest = {},
        title = {
            Text(
                stringResource(
                    if (step == 0) R.string.onboarding_native_title
                    else R.string.onboarding_target_title
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (step == 0) {
                    NATIVE_LANGUAGES.forEach { (code, name) ->
                        FilterChip(
                            selected = native == code,
                            onClick = { native = code },
                            label = { Text(name) }
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.onboarding_explanation) + " " +
                            stringResource(R.string.onboarding_fallback),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    NATIVE_LANGUAGES.forEach { (code, name) ->
                        FilterChip(
                            selected = target == code,
                            onClick = { target = code },
                            label = { Text(name) }
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (target == native) {
                            stringResource(R.string.onboarding_same_language)
                        } else {
                            stringResource(
                                R.string.onboarding_target_explanation,
                                nativeName(target),
                                nativeName(native)
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            if (step == 0) {
                TextButton(onClick = { step = 1 }) {
                    Text(stringResource(R.string.action_next))
                }
            } else {
                TextButton(onClick = {
                    store.finishOnboarding(native, target)
                    onDone()
                }) {
                    Text(stringResource(R.string.action_start_learning))
                }
            }
        },
        dismissButton = {
            if (step == 0) {
                TextButton(onClick = {
                    store.finishOnboarding("ar", "ja")
                    onDone()
                }) {
                    Text(stringResource(R.string.action_skip))
                }
            } else {
                TextButton(onClick = { step = 0 }) {
                    Text(stringResource(R.string.action_back))
                }
            }
        }
    )
}
