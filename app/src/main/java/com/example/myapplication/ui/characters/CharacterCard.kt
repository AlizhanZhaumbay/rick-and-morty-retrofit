package com.example.myapplication.ui.characters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.myapplication.R
import com.example.myapplication.data.model.Character
import com.example.myapplication.data.model.CharacterStatus
import com.example.myapplication.ui.theme.MyApplicationTheme

@Composable
fun CharacterCard(character: Character, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        AsyncImage(
            model = character.imageUrl,
            contentDescription = character.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = character.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(character.status)
                Spacer(Modifier.size(6.dp))
                Text(
                    text = "${stringResource(character.status.labelRes())} · ${character.species}",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.last_known_location),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = character.location,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = pluralStringResource(R.plurals.episodes_count, character.episodeCount, character.episodeCount),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatusDot(status: CharacterStatus) {
    val color = when (status) {
        CharacterStatus.ALIVE -> Color(0xFF55CC44)
        CharacterStatus.DEAD -> Color(0xFFD63D2E)
        CharacterStatus.UNKNOWN -> Color(0xFF9E9E9E)
    }
    Spacer(
        Modifier
            .size(8.dp)
            .background(color, CircleShape)
    )
}

fun CharacterStatus.labelRes(): Int = when (this) {
    CharacterStatus.ALIVE -> R.string.status_alive
    CharacterStatus.DEAD -> R.string.status_dead
    CharacterStatus.UNKNOWN -> R.string.status_unknown
}

@Preview
@Composable
private fun CharacterCardPreview() {
    MyApplicationTheme {
        CharacterCard(
            Character(
                id = 1,
                name = "Rick Sanchez",
                status = CharacterStatus.ALIVE,
                species = "Human",
                gender = "Male",
                location = "Citadel of Ricks",
                imageUrl = "",
                episodeCount = 51,
            )
        )
    }
}
