package com.ridecomp.ui.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.ridecomp.ui.theme.RideCompDimens
import com.ridecomp.ui.theme.RideCompTheme

/**
 * Dialog shell of the design system (Fase 18 lanjutan): replaces the generic Material [AlertDialog]
 * chrome (grey surfaceVariant, flat text buttons) with RideComp's own card tokens — surface
 * background, card corner radius, a bold title with an optional caption, and an accent-colored
 * confirm action. [content] is the picker/body between the title and the buttons.
 */
@Composable
fun RideCompDialog(
    onDismissRequest: () -> Unit,
    title: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    dismissLabel: String? = null,
    onDismiss: () -> Unit = onDismissRequest,
    isConfirmDestructive: Boolean = false,
    content: (@Composable () -> Unit)? = null,
) {
    val colors = RideCompTheme.colors
    val shape = RoundedCornerShape(RideCompDimens.cornerRadiusCard)
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier.then(
            if (colors.isAmoled) Modifier.border(RideCompDimens.borderThin, colors.divider, shape) else Modifier,
        ),
        shape = shape,
        containerColor = colors.surface,
        title = {
            Column {
                Text(text = title, style = RideCompTheme.typography.cardTitle, color = colors.textPrimary)
                subtitle?.let {
                    Text(text = it, style = RideCompTheme.typography.caption, color = colors.textSecondary)
                }
            }
        },
        text = content,
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.heightIn(min = RideCompDimens.touchTargetMin)) {
                Text(text = confirmLabel, color = if (isConfirmDestructive) colors.danger else colors.accent)
            }
        },
        dismissButton = dismissLabel?.let {
            {
                TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = RideCompDimens.touchTargetMin)) {
                    Text(text = it)
                }
            }
        },
    )
}

/**
 * Bottom sheet shell of the design system (Fase 18 lanjutan): RideComp's own surface/corner tokens
 * and an uppercase [SectionHeader]-style title above [content], instead of the default Material
 * sheet's plain drag handle and no title slot.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RideCompBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    /** Null when [content] already carries its own heading (e.g. a single [ChoiceChips] group). */
    title: String? = null,
    sheetState: SheetState = rememberModalBottomSheetState(),
    /** `surface` by default; a sheet with chips raised above it (e.g. a metric picker) may need
     * `surfaceRaised` so its unselected chips stay visible, or `bg` to blend into the page behind it. */
    containerColor: Color = RideCompTheme.colors.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = RideCompTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = RideCompDimens.cornerRadiusHero,
            topEnd = RideCompDimens.cornerRadiusHero,
        ),
        containerColor = containerColor,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.divider) },
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = RideCompDimens.screenPaddingHorizontal,
                vertical = RideCompDimens.spacingSm,
            ),
        ) {
            title?.let { SectionHeader(text = it, horizontalPadding = RideCompDimens.none) }
            content()
        }
    }
}
