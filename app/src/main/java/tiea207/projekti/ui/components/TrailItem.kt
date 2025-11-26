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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tiea207.projekti.services.trails.LipasTrail

@Composable
fun TrailItem(trail: LipasTrail, addToFavourites: (Long, Boolean) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .padding(8.dp)
            .animateContentSize(),
        onClick = { expanded = !expanded }
    ) {
        Row {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = trail.name ?: "Nimetön reitti",
                    style = MaterialTheme.typography.titleMedium
                )
                if (expanded) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Osoite: ${trail.location?.address ?: "Ei tiedossa"}")
                    Text(text = "Pituus: ${trail.properties?.routeLength ?: "-"} km")
                    Text(text = "Suosikki: ${(trail.favourite ?: false)}")
                    val isFavourite = trail.favourite ?: false
                    Button(
                        onClick = {
                            addToFavourites(
                                trail.id,
                                !isFavourite
                            )
                        }, // use setFavourite
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(
                            if (isFavourite) "Remove favourite" else "Add to favourites",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                Button(
                    onClick = {
                        // TODO: route selection logic here
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Select trail"
                    )
                }
            }
        }
    }
}
