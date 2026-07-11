package dev.mfm.ren.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.mfm.ren.R
import dev.mfm.ren.data.RenameOrder
import dev.mfm.ren.ui.components.PreviewItem
import dev.mfm.ren.viewmodel.RenViewModel

/**
 * Top-level screen for Ren — UI/UX/a11y overhaul with Snapseed-style
 * microinteractions:
 *
 *  • Every state change is a motion event — no abrupt swaps.
 *  • Physics-based springs for layout shifts; tween for opacity/colour.
 *  • Immediate tactile feedback on button press (scale pulse).
 *  • Staggered list entry so items don't all appear at once.
 *  • AnimatedContent on button labels so text doesn't hard-cut.
 *  • AnimatedVisibility on error lines and the confirm button.
 *  • Folder card colour transitions on selection.
 *
 * Motion spec (mirrors Snapseed's feel):
 *  Spring: dampingRatio=0.7, stiffness=400  → slightly bouncy, not wobbly
 *  Fade:   tween(220ms, FastOutSlowIn)       → crisp, not sluggish
 *  Stagger: 40ms per list item               → cascade, not wall
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenScreen(viewModel: RenViewModel) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri -> if (uri != null) viewModel.onFolderSelected(uri) }

    var orderMenuExpanded by remember { mutableStateOf(false) }
    val appName = stringResource(R.string.app_name)

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = appName,
                        modifier = Modifier.semantics { heading() },
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {

            // ── Folder selection ──────────────────────────────────────────

            val folderSelected = state.folderUri != null

            // Card container colour transitions from surfaceVariant → primaryContainer
            // when a folder is picked — immediate visual confirmation without a toast.
            val cardContainerColor by animateColorAsState(
                targetValue = if (folderSelected)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                label = "folderCardColor",
            )
            val cardContentColor by animateColorAsState(
                targetValue = if (folderSelected)
                    MaterialTheme.colorScheme.onPrimaryContainer
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                label = "folderCardContentColor",
            )

            val folderButtonCd = if (!folderSelected)
                stringResource(R.string.cd_folder_none)
            else
                stringResource(R.string.cd_folder_selected, state.folderName ?: "")

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.label_folder),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // animateContentSize lets the card grow/shrink smoothly if
                // the folder name wraps to a second line.
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium,
                            )
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Icon cross-fades between folder and check on selection.
                        AnimatedContent(
                            targetState = folderSelected,
                            transitionSpec = {
                                fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                            },
                            label = "folderIcon",
                        ) { selected ->
                            Icon(
                                imageVector = if (selected)
                                    Icons.Outlined.CheckCircle
                                else
                                    Icons.Outlined.FolderOpen,
                                contentDescription = null,
                                tint = if (selected)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        // Folder name slides in from below when first set.
                        AnimatedContent(
                            targetState = state.folderName
                                ?: stringResource(R.string.hint_folder_none),
                            transitionSpec = {
                                (slideInVertically(tween(220)) { it / 4 } + fadeIn(tween(220)))
                                    .togetherWith(
                                        slideOutVertically(tween(160)) { -it / 4 } + fadeOut(tween(160))
                                    ).using(SizeTransform(clip = false))
                            },
                            label = "folderName",
                            modifier = Modifier.weight(1f),
                        ) { name ->
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = cardContentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                FilledTonalButton(
                    onClick = { folderPicker.launch(null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = folderButtonCd },
                ) {
                    // Button label cross-fades between "Choose" and "Change".
                    AnimatedContent(
                        targetState = folderSelected,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                        },
                        label = "folderBtnLabel",
                    ) { selected ->
                        Text(
                            stringResource(
                                if (selected) R.string.btn_change_folder
                                else R.string.btn_choose_folder
                            )
                        )
                    }
                }

                // Inline error slides in/out — no dialog interruption.
                AnimatedVisibility(
                    visible = state.showFolderError,
                    enter = expandVertically(
                        animationSpec = spring(stiffness = Spring.StiffnessMedium)
                    ) + fadeIn(tween(180)),
                    exit = shrinkVertically(
                        animationSpec = tween(160, easing = FastOutSlowInEasing)
                    ) + fadeOut(tween(120)),
                ) {
                    Text(
                        text = stringResource(R.string.error_folder_required),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp),
                    )
                }
            }

            HorizontalDivider()

            // ── Base name ─────────────────────────────────────────────────

            OutlinedTextField(
                value = state.baseName,
                onValueChange = viewModel::onBaseNameChanged,
                label = { Text(stringResource(R.string.label_base_name)) },
                placeholder = { Text(stringResource(R.string.placeholder_base_name)) },
                supportingText = {
                    // Supporting text cross-fades between hint and error.
                    AnimatedContent(
                        targetState = state.showBaseNameError,
                        transitionSpec = {
                            fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                        },
                        label = "baseNameSupporting",
                    ) { isError ->
                        Text(
                            text = stringResource(
                                if (isError) R.string.error_base_name_required
                                else R.string.hint_base_name_pattern
                            ),
                            color = if (isError)
                                MaterialTheme.colorScheme.error
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                isError = state.showBaseNameError,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            // ── Sort order ────────────────────────────────────────────────

            ExposedDropdownMenuBox(
                expanded = orderMenuExpanded,
                onExpandedChange = { orderMenuExpanded = it },
            ) {
                OutlinedTextField(
                    value = state.order.label,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.label_order)) },
                    trailingIcon = {
                        // Chevron rotates 180° when menu opens — Snapseed does
                        // the same on its tool-selector arrows.
                        val rotation by animateFloatAsState(
                            targetValue = if (orderMenuExpanded) 180f else 0f,
                            animationSpec = tween(
                                durationMillis = 200,
                                easing = FastOutSlowInEasing,
                            ),
                            label = "chevronRotation",
                        )
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = orderMenuExpanded,
                            modifier = Modifier.graphicsLayer { rotationZ = rotation },
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                )
                DropdownMenu(
                    expanded = orderMenuExpanded,
                    onDismissRequest = { orderMenuExpanded = false },
                ) {
                    RenameOrder.entries.forEach { order ->
                        DropdownMenuItem(
                            text = { Text(order.label) },
                            onClick = {
                                viewModel.onOrderChanged(order)
                                orderMenuExpanded = false
                            },
                        )
                    }
                }
            }

            // ── Preview button ────────────────────────────────────────────

            // Scale pulse: button briefly shrinks to 0.96 on press then
            // springs back — the same tactile pop Snapseed uses on its
            // tool tiles.
            var previewPressed by remember { mutableStateOf(false) }
            val previewScale by animateFloatAsState(
                targetValue = if (previewPressed) 0.96f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessHigh,
                ),
                label = "previewButtonScale",
            )

            Button(
                onClick = {
                    previewPressed = true
                    viewModel.generatePreview()
                },
                enabled = !state.isLoadingPreview && !state.isApplying,
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(previewScale),
            ) {
                // Spinner ↔ label cross-fades inside the button.
                AnimatedContent(
                    targetState = state.isLoadingPreview,
                    transitionSpec = {
                        fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                    },
                    label = "previewBtnContent",
                ) { loading ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            stringResource(
                                if (loading) R.string.btn_previewing
                                else R.string.btn_preview
                            )
                        )
                    }
                }
            }

            // Reset press state after the spring settles (~300ms).
            LaunchedEffect(previewPressed) {
                if (previewPressed) {
                    kotlinx.coroutines.delay(300)
                    previewPressed = false
                }
            }

            // ── Preview list ──────────────────────────────────────────────

            AnimatedVisibility(
                visible = state.previews.isNotEmpty(),
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    expandFrom = Alignment.Top,
                ) + fadeIn(tween(250)),
                exit = shrinkVertically(
                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                ) + fadeOut(tween(180)),
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.label_files_found, state.previews.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .semantics {
                                contentDescription =
                                    "${state.previews.size} files found. Review below."
                            },
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            // Staggered entry: each item fades + slides in 40ms
                            // after the previous, so the list cascades in rather
                            // than appearing as a sudden wall of content.
                            itemsIndexed(
                                state.previews,
                                key = { _, preview -> preview.uri },
                            ) { index, preview ->
                                val itemDelay = (index * 40).coerceAtMost(400)
                                var visible by remember { mutableStateOf(false) }
                                LaunchedEffect(Unit) {
                                    kotlinx.coroutines.delay(itemDelay.toLong())
                                    visible = true
                                }
                                AnimatedVisibility(
                                    visible = visible,
                                    enter = fadeIn(tween(200)) + slideInVertically(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium,
                                        ),
                                        initialOffsetY = { it / 3 },
                                    ),
                                ) {
                                    Column {
                                        PreviewItem(preview)
                                        HorizontalDivider()
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Confirm button slides up from below when the list appears.
                    var confirmPressed by remember { mutableStateOf(false) }
                    val confirmScale by animateFloatAsState(
                        targetValue = if (confirmPressed) 0.96f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessHigh,
                        ),
                        label = "confirmButtonScale",
                    )

                    Button(
                        onClick = {
                            confirmPressed = true
                            viewModel.confirmRenames()
                        },
                        enabled = !state.isApplying,
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(confirmScale),
                    ) {
                        AnimatedContent(
                            targetState = state.isApplying,
                            transitionSpec = {
                                fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                            },
                            label = "confirmBtnContent",
                        ) { applying ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                if (applying) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(
                                    stringResource(
                                        if (applying) R.string.btn_applying
                                        else R.string.btn_confirm
                                    )
                                )
                            }
                        }
                    }

                    LaunchedEffect(confirmPressed) {
                        if (confirmPressed) {
                            kotlinx.coroutines.delay(300)
                            confirmPressed = false
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                }
            }

            if (state.previews.isEmpty()) {
                Box(modifier = Modifier.weight(1f))
            }
        }
    }

    // ── Result dialog ─────────────────────────────────────────────────────────

    state.result?.let { result ->
        val allOk = result.failures.isEmpty()
        AlertDialog(
            onDismissRequest = viewModel::clearPreview,
            title = {
                Text(
                    stringResource(
                        if (allOk) R.string.dialog_result_title_ok
                        else R.string.dialog_result_title_partial
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.dialog_result_success, result.successCount))
                    if (result.failures.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(
                                R.string.dialog_result_failures,
                                result.failures.joinToString("\n"),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::clearPreview) {
                    Text(stringResource(R.string.btn_ok))
                }
            },
        )
    }
}
