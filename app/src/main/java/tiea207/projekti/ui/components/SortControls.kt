package tiea207.projekti.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tiea207.projekti.utils.SortKeys

@Composable
fun SortControls(
    modifier: Modifier = Modifier,
    onSortChanged: (SortKeys, Boolean) -> Unit
) {
    var selectedSortBy by remember { mutableStateOf(SortKeys.NAME) }
    var ascending by remember { mutableStateOf(true) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Järjestä:",
                style = MaterialTheme.typography.labelMedium
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sort field selector
                Box {
                    OutlinedButton(
                        onClick = { dropdownExpanded = true }
                    ) {
                        Text(
                            text = when (selectedSortBy) {
                                SortKeys.NAME -> "Nimi"
                                SortKeys.LENGTH -> "Pituus"
                                //SortKeys.DISTANCE -> "Etäisyys"
                            }
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Sort field dropdown"
                        )
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Nimi") },
                            onClick = {
                                selectedSortBy = SortKeys.NAME
                                dropdownExpanded = false
                                onSortChanged(selectedSortBy, ascending)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Pituus") },
                            onClick = {
                                selectedSortBy = SortKeys.LENGTH
                                dropdownExpanded = false
                                onSortChanged(selectedSortBy, ascending)
                            }
                        )

//                        DropdownMenuItem(
//                            text = { Text("Etäisyys") },
//                            onClick = {
//                                selectedSortBy = SortKeys.DISTANCE
//                                dropdownExpanded = false
//                                onSortChanged(selectedSortBy, ascending)
//                            }
//                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Sort direction toggle
                IconButton(
                    onClick = {
                        ascending = !ascending
                        onSortChanged(selectedSortBy, ascending)
                    }
                ) {
                    Icon(
                        imageVector = if (ascending) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (ascending) "Sort ascending" else "Sort descending"
                    )
                }

                Text(
                    text = if (ascending) "A-Z" else "Z-A",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}