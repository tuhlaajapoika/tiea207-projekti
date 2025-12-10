package tiea207.projekti.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tiea207.projekti.services.trails.LipasTrail
import tiea207.projekti.services.trails.LocalTrail
import tiea207.projekti.services.trails.Trail
import tiea207.projekti.services.lipas.Marker as LipasMarker

/**
 * Pop-up dialog for editing a trail's basic information (name) and quick actions.
 *
 * This dialog now also allows editing the trail's markers: listing existing markers,
 * creating new markers and editing/removing existing ones. The markers are kept in a
 * local Compose state list and written back to the Trail when the user saves.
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

    // Local mutable marker list for editing. Use a state list so Compose recomposes on changes.
    val markerList = remember {
        mutableStateListOf<LipasMarker>().apply {
            trail.markers?.let { addAll(it) }
        }
    }

    // Dialog state for adding/editing a marker
    var showAddMarkerDialog by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableStateOf<Int?>(null) }

    // Temporary states for marker form. Use string fields for lat/lng and parse on save.
    var markerName by remember { mutableStateOf("") }
    var markerDesc by remember { mutableStateOf("") }
    var markerLatStr by remember { mutableStateOf("0.0") }
    var markerLngStr by remember { mutableStateOf("0.0") }

    fun openAddDialog() {
        markerName = ""
        markerDesc = ""
        markerLatStr = "0.0"
        markerLngStr = "0.0"
        editingIndex = null
        showAddMarkerDialog = true
    }

    fun openEditDialog(index: Int) {
        val m = markerList[index]
        markerName = m.name
        markerDesc = m.description
        markerLatStr = m.lat.toString()
        markerLngStr = m.lng.toString()
        editingIndex = index
        showAddMarkerDialog = true
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                // Build updated Trail with new markers list
                val updatedMarkers = if (markerList.isEmpty()) null else markerList.toList()
                val updated: Trail = when (trail) {
                    is LocalTrail -> trail.copy(name = nameState.value, markers = updatedMarkers)
                    is LipasTrail -> trail.copy(name = nameState.value, markers = updatedMarkers)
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
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                item {
                    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        OutlinedTextField(
                            value = nameState.value,
                            onValueChange = { nameState.value = it },
                            label = { Text(text = "Nimi") },
                            modifier = Modifier.fillMaxWidth()
                        )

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

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                            Text(text = "Merkinnät:", modifier = Modifier.weight(1f))
                            Button(onClick = { openAddDialog() }) { Text(text = "Lisää merkki") }
                        }

                        if (markerList.isEmpty()) {
                            Text(text = "Ei merkintöjä", modifier = Modifier.padding(top = 8.dp))
                        } else {
                            for ((index, m) in markerList.withIndex()) {
                                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                                    Text(
                                        text = "${m.name} (${m.lat}, ${m.lng})",
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { openEditDialog(index) }) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Muokkaa"
                                        )
                                    }
                                    IconButton(onClick = { markerList.removeAt(index) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Poista"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    )

    // Add / Edit marker dialog
    if (showAddMarkerDialog) {
        AlertDialog(
            onDismissRequest = { showAddMarkerDialog = false },
            title = { Text(text = if (editingIndex == null) "Lisää merkki" else "Muokkaa merkkiä") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = markerName,
                        onValueChange = { markerName = it },
                        label = { Text("Nimi") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = markerDesc,
                        onValueChange = { markerDesc = it },
                        label = { Text("Kuvaus") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = markerLatStr,
                        onValueChange = { markerLatStr = it },
                        label = { Text("Lat") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = markerLngStr,
                        onValueChange = { markerLngStr = it },
                        label = { Text("Lon") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val nameTrim = markerName.trim()
                    if (nameTrim.isNotEmpty()) {
                        val id = if (editingIndex == null) {
                            System.currentTimeMillis()
                        } else markerList[editingIndex!!].id

                        val lat = markerLatStr.toDoubleOrNull() ?: 0.0
                        val lng = markerLngStr.toDoubleOrNull() ?: 0.0

                        val newMarker = LipasMarker(
                            name = nameTrim,
                            description = markerDesc,
                            lat = lat,
                            lng = lng,
                            id = id
                        )

                        if (editingIndex == null) {
                            markerList.add(newMarker)
                        } else {
                            markerList[editingIndex!!] = newMarker
                        }

                        showAddMarkerDialog = false
                    }
                }) {
                    Text(text = "Tallenna")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMarkerDialog = false }) {
                    Text(text = "Peruuta")
                }
            }
        )
    }
}
