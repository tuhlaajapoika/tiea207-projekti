package tiea207.projekti.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tiea207.projekti.services.trails.Trail

@Composable
fun TrailItem(
    trail: Trail,
    cityName: String? = null,
    onSelectTrail: (Trail) -> Unit,
    addToFavourites: (Long, Boolean) -> Unit,
    onSaveTrail: (Trail) -> Unit = {},
    onDeleteTrail: (Trail) -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    var isFavourite by remember { mutableStateOf(trail.favourite ?: false) }
    var showEditDialog by remember { mutableStateOf(false) }

    SwipeableItemWithActions(trail, onEdit = { _: Trail -> showEditDialog = true }) {
        Card(
            modifier = Modifier
                .padding(8.dp)
                .animateContentSize(),
            onClick = { expanded = !expanded }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left column takes remaining space so the name can wrap
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(12.dp)
                ) {
                    Text(
                        text = trail.name ?: "Nimetön reitti",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (expanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Osoite: ${trail.location?.address ?: "Ei tiedossa"}")
                        if (!cityName.isNullOrBlank()) {
                            Text(text = "Kaupunki: $cityName")
                        }
                        Text(text = "Pituus: ${trail.properties?.routeLength ?: "-"} km")
                        Row() {
                            IconButton(
                                onClick = {
                                    addToFavourites(trail.id, !isFavourite)
                                    isFavourite = !isFavourite
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Valitset polku",
                                    tint = if (isFavourite) Color(0xFFFFCC00) else Color(0xFFFFFFFF)
                                )
                            }
                            IconButton(onClick = { showEditDialog = true }) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Muokkaa reittiä",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                // Trailing column wraps to its content so the arrow is always visible
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Button(
                        onClick = {
                            onSelectTrail(trail)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Valitse reitti"
                        )
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditTrailDialog(
            trail = trail,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                onSaveTrail(updated)
                showEditDialog = false
            },
            onDelete = { t ->
                onDeleteTrail(t)
                showEditDialog = false
            },
            onToggleFavourite = { id, fav ->
                addToFavourites(id, fav)
                isFavourite = fav
            }
        )
    }
}
