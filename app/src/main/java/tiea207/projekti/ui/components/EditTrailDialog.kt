package tiea207.projekti.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tiea207.projekti.services.trails.LipasTrail
import tiea207.projekti.services.trails.LocalTrail
import tiea207.projekti.services.trails.Trail

/**
 * Pop-up dialog for editing a trail's basic information (name) and quick actions.
 */
@Composable
fun EditTrailDialog(
    trail: Trail,
    onDismiss: () -> Unit,
    onSave: (Trail) -> Unit,
    onDelete: (Trail) -> Unit,
    onToggleFavourite: (Long, Boolean) -> Unit
) {
    val nameState = remember { mutableStateOf(trail.name ?: "") }
    val isFavState = remember { mutableStateOf(trail.favourite ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                val updated: Trail = when (trail) {
                    is LocalTrail -> trail.copy(name = nameState.value)
                    is LipasTrail -> trail.copy(name = nameState.value)
                    else -> trail
                }
                onSave(updated)
                onDismiss()
            }) {
                Text(text = "Tallenna")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Peruuta")
            }
        },
        title = { Text(text = "Muokkaa reittiä") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = nameState.value,
                    onValueChange = { nameState.value = it },
                    label = { Text(text = "Nimi") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick action buttons placed below text field
                Button(
                    onClick = {
                        val newFav = !isFavState.value
                        isFavState.value = newFav
                        onToggleFavourite(trail.id, newFav)
                    },
                    modifier = Modifier
                        .padding(top = 12.dp)
                ) {
                    Text(text = if (isFavState.value) "Poista suosikeista" else "Lisää suosikkeihin")
                }

                Button(
                    onClick = {
                        onDelete(trail)
                        onDismiss()
                    },
                    modifier = Modifier
                        .padding(top = 8.dp)
                ) {
                    Text(text = "Poista")
                }
            }
        }
    )
}

