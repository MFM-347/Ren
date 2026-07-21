package dev.mfm.ren.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.mfm.ren.data.RenamePreview

/**
 * Single row in the rename preview list: original filename, a directional
 * indicator, and the proposed new filename.
 *
 * Emphasis is carried by both color and weight, not color alone: when a name
 * actually changes, the new filename renders in `primary` at
 * [FontWeight.SemiBold] so the row reads correctly even for users who can't
 * rely on color to tell states apart. No-op renames de-emphasize the arrow and
 * new name and add an "unchanged" caption instead.
 *
 * Both filenames use tabular figures ("tnum") so sequential numbering — e.g.
 * `IMG_001`, `IMG_002`, `IMG_010` — stays column-aligned as the list is
 * scanned, rather than drifting because "1" is narrower than "0".
 *
 * @param preview The original/new filename pair to display.
 * @param modifier Modifier applied to the row's root layout.
 */
@Composable
fun PreviewItem(preview: RenamePreview, modifier: Modifier = Modifier) {
  val unchanged = preview.originalName == preview.newName
  val tabularFigures = "tnum"

  Row(
    modifier =
      modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = preview.originalName,
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontFeatureSettings = tabularFigures),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Icon(
      imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
      contentDescription = "renames to",
      tint =
        if (unchanged) {
          MaterialTheme.colorScheme.outlineVariant
        } else {
          MaterialTheme.colorScheme.primary
        },
    )

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = preview.newName,
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontFeatureSettings = tabularFigures,
            fontWeight =
              if (unchanged) FontWeight.Normal else FontWeight.SemiBold,
          ),
        color =
          if (unchanged) {
            MaterialTheme.colorScheme.onSurfaceVariant
          } else {
            MaterialTheme.colorScheme.primary
          },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (unchanged) {
        Text(
          text = "unchanged",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.outline,
        )
      }
    }
  }
}
