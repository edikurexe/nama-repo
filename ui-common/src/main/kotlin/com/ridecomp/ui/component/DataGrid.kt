package com.ridecomp.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.ridecomp.ui.preview.RideCompPreview
import com.ridecomp.ui.preview.ThemePreviews
import com.ridecomp.ui.theme.RideCompDimens
import com.ridecomp.ui.theme.RideCompTheme

/** Most fields in one row of the grid (02-DESIGN §3.4: 2 columns). */
private const val COLUMNS = 2

/**
 * Grid of data fields following 02-DESIGN §3.4: 1 → full, 2 → one column, otherwise two columns; with
 * [isFirstFullWidth] (or an odd count) the first field gets its own full-width row. Thin dividers come
 * from the background showing through the spacing.
 */
@Composable
fun DataGrid(
    count: Int,
    modifier: Modifier = Modifier,
    isFirstFullWidth: Boolean = false,
    /** Height of a full-width first row relative to the others (hero field: 1.5, 13-UI-SCREENS #6). */
    firstRowWeight: Float = 1f,
    cell: @Composable (index: Int, modifier: Modifier) -> Unit,
) {
    val rows = gridRows(count, isFirstFullWidth)
    // Flat rounded cards on the page background (Fase 20): no shadow, blur or gradient on the ride screen.
    val gap = RideCompDimens.cardGap
    val shape = RoundedCornerShape(RideCompDimens.cornerRadiusCard)
    val cellBackground = RideCompTheme.colors.surface
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = RideCompDimens.spacingSm, vertical = RideCompDimens.spacingXs),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        rows.forEachIndexed { rowIndex, row ->
            val isHeroRow = rowIndex == 0 && isFirstFullWidth && row.size == 1
            Row(
                modifier = Modifier.fillMaxWidth().weight(if (isHeroRow) firstRowWeight else 1f),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                row.forEach { index ->
                    cell(index, Modifier.weight(1f).fillMaxHeight().clip(shape).background(cellBackground))
                }
            }
        }
    }
}

/** Indices per row. */
internal fun gridRows(count: Int, isFirstFullWidth: Boolean): List<List<Int>> = when {
    count <= 0 -> emptyList()
    // Two fields stack in one column (02-DESIGN §3.4).
    count == COLUMNS -> listOf(listOf(0), listOf(1))
    isFirstFullWidth || count % COLUMNS == 1 -> listOf(listOf(0)) + (1 until count).chunked(COLUMNS)
    else -> (0 until count).chunked(COLUMNS)
}

@ThemePreviews
@Composable
private fun DataGridPreview() {
    RideCompPreview {
        DataGrid(count = 6, isFirstFullWidth = true) { index, cellModifier ->
            DataField(label = "Field $index", value = "${index * 7}.4", modifier = cellModifier)
        }
    }
}
