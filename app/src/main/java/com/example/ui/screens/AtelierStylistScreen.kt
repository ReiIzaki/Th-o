package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.BodyType
import com.example.model.OutfitLook
import com.example.model.StyleCategory
import com.example.model.formatVnd
import com.example.render3d.Mannequin3DViewport
import com.example.ui.components.BudgetInputDialog
import com.example.ui.components.BudgetStatusCard
import com.example.ui.components.EquippedGarmentMenuBar
import com.example.ui.components.GarmentDetailSheet
import com.example.ui.theme.BudgetOverBg
import com.example.ui.theme.BudgetOverRed
import com.example.ui.theme.BudgetWithinBg
import com.example.ui.theme.BudgetWithinGreen
import com.example.viewmodel.StylistViewModel

@Composable
fun AtelierStylistScreen(
    viewModel: StylistViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentLook = state.currentLook

    if (state.showBudgetDialog) {
        BudgetInputDialog(
            currentBudgetVnd = state.budgetVnd,
            onConfirmBudget = { viewModel.updateBudget(it) },
            onDismiss = { viewModel.dismissBudgetDialog() }
        )
    }

    state.activeGarmentDetail?.let { activeItem ->
        val alternatives = viewModel.alternativesFor(activeItem)
        GarmentDetailSheet(
            item = activeItem,
            alternatives = alternatives,
            currentOutfitTotal = currentLook?.totalPriceVnd ?: 0L,
            userBudgetVnd = state.budgetVnd,
            onSwapItem = { viewModel.swapGarment(it) },
            onRemoveOptionalSlot = { viewModel.removeOptionalSlot(it) },
            onDismiss = { viewModel.closeGarmentDetail() }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWide = maxWidth >= 720.dp

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MannequinStudioCard(
                        state = state,
                        currentLook = currentLook,
                        viewModel = viewModel,
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                    )

                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AtelierTopTitleRow(
                            bodyType = state.mannequinBodyType,
                            onToggleBodyType = { viewModel.toggleMannequinBodyType() }
                        )
                        BudgetStatusCard(
                            budgetVnd = state.budgetVnd,
                            outfitTotalVnd = currentLook?.totalPriceVnd ?: 0L,
                            onEditBudgetClick = { viewModel.openBudgetDialog() }
                        )
                        FilterChipsBar(
                            selectedCategory = state.selectedCategory,
                            bodyFilter = state.bodyFilter,
                            onSelectCategory = { viewModel.selectStyleCategory(it) },
                            onSelectBodyFilter = { viewModel.selectBodyFilter(it) }
                        )
                        Text(
                            text = "Gợi ý phối đồ phù hợp (${state.recommendedLooks.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            itemsIndexed(
                                state.recommendedLooks,
                                key = { idx, item -> "${item.id}_$idx" }
                            ) { index, look ->
                                OutfitSuggestionCard(
                                    look = look,
                                    isSelected = index == state.selectedLookIndex,
                                    budgetVnd = state.budgetVnd,
                                    onClick = { viewModel.selectOutfitLook(index) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp)
                        .padding(top = 8.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AtelierTopTitleRow(
                        bodyType = state.mannequinBodyType,
                        onToggleBodyType = { viewModel.toggleMannequinBodyType() }
                    )

                    BudgetStatusCard(
                        budgetVnd = state.budgetVnd,
                        outfitTotalVnd = currentLook?.totalPriceVnd ?: 0L,
                        onEditBudgetClick = { viewModel.openBudgetDialog() }
                    )

                    FilterChipsBar(
                        selectedCategory = state.selectedCategory,
                        bodyFilter = state.bodyFilter,
                        onSelectCategory = { viewModel.selectStyleCategory(it) },
                        onSelectBodyFilter = { viewModel.selectBodyFilter(it) }
                    )

                    // Centerpiece: 3D Mannequin Stage + Inside Garment Menu Bar
                    MannequinStudioCard(
                        state = state,
                        currentLook = currentLook,
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )

                    // Bottom Outfit Carousel
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Gợi ý phối đồ theo ngân sách",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${state.recommendedLooks.size} bộ phù hợp",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(end = 4.dp),
                            modifier = Modifier.testTag("outfit_suggestions_row")
                        ) {
                            itemsIndexed(
                                state.recommendedLooks,
                                key = { idx, item -> "${item.id}_$idx" }
                            ) { index, look ->
                                OutfitSuggestionCard(
                                    look = look,
                                    isSelected = index == state.selectedLookIndex,
                                    budgetVnd = state.budgetVnd,
                                    onClick = { viewModel.selectOutfitLook(index) },
                                    modifier = Modifier.width(214.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AtelierTopTitleRow(
    bodyType: BodyType,
    onToggleBodyType: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Atelier 3D",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Phối đồ thông minh • Thử 3D theo ngân sách",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Surface(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleBodyType)
                .testTag("toggle_mannequin_body"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccessibilityNew,
                    contentDescription = "Đổi dáng ma-nơ-canh",
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = bodyType.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
private fun FilterChipsBar(
    selectedCategory: StyleCategory,
    bodyFilter: BodyType?,
    onSelectCategory: (StyleCategory) -> Unit,
    onSelectBodyFilter: (BodyType?) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item {
            val femaleSelected = bodyFilter == BodyType.FEMALE
            FilterChip(
                selected = femaleSelected,
                onClick = { onSelectBodyFilter(if (femaleSelected) null else BodyType.FEMALE) },
                label = { Text("Đồ Nữ") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                ),
                modifier = Modifier.testTag("filter_female")
            )
        }
        item {
            val maleSelected = bodyFilter == BodyType.MALE
            FilterChip(
                selected = maleSelected,
                onClick = { onSelectBodyFilter(if (maleSelected) null else BodyType.MALE) },
                label = { Text("Đồ Nam") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                ),
                modifier = Modifier.testTag("filter_male")
            )
        }
        items(StyleCategory.entries) { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onSelectCategory(category) },
                label = { Text(category.label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("filter_style_${category.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun MannequinStudioCard(
    state: com.example.viewmodel.StylistUiState,
    currentLook: OutfitLook?,
    viewModel: StylistViewModel,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Mannequin3DViewport(
                bodyType = state.mannequinBodyType,
                outfit = currentLook?.items ?: emptyMap(),
                selectedSlot = state.highlightedSlot,
                autoRotate = state.autoRotate3D,
                zoomLevel = state.zoom3D,
                snapRequestToken = state.snapToken,
                targetYawDeg = state.targetYawDeg,
                onAutoRotateChanged = { viewModel.setAutoRotate(it) },
                onZoomChanged = { viewModel.setZoom(it) },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("mannequin_3d_viewport")
            )

            // Bottom-left 3D Camera Controls (Auto-spin, Back View, Zoom +/-, Reset)
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.setAutoRotate(!state.autoRotate3D) },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("toggle_autorotate_button")
                    ) {
                        Icon(
                            imageVector = if (state.autoRotate3D) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = if (state.autoRotate3D) "Tạm dừng xoay" else "Tự xoay 360°",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { viewModel.flipFrontBackView() },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("flip_back_view_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FlipCameraAndroid,
                            contentDescription = "Xem mặt trước / mặt sau",
                            tint = if (state.isBackView) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = { viewModel.adjustZoom(0.18f) },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("zoom_in_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Phóng to"
                        )
                    }
                    IconButton(
                        onClick = { viewModel.adjustZoom(-0.18f) },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("zoom_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Remove,
                            contentDescription = "Thu nhỏ"
                        )
                    }
                    IconButton(
                        onClick = { viewModel.resetCameraView() },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("reset_camera_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Đặt lại góc nhìn"
                        )
                    }
                }
            }

            // Inside Right Edge: Floating Garment Menu Bar showing worn items
            EquippedGarmentMenuBar(
                items = currentLook?.orderedItems ?: emptyList(),
                selectedSlot = state.highlightedSlot,
                onItemClick = { viewModel.openGarmentDetail(it) },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp, top = 12.dp, bottom = 12.dp)
            )
        }
    }
}

@Composable
private fun OutfitSuggestionCard(
    look: OutfitLook,
    isSelected: Boolean,
    budgetVnd: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val withinBudget = look.totalPriceVnd <= budgetVnd
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("outfit_card_${look.id}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        tonalElevation = if (isSelected) 4.dp else 1.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "${look.styleCategory.label} • ${look.items.size} món",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                if (look.isBudgetAdapted) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Tối ưu giá",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = look.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = look.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatVnd(look.totalPriceVnd),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (withinBudget) BudgetWithinBg else BudgetOverBg
                ) {
                    Text(
                        text = if (withinBudget) "Đủ tiền" else "Vượt mức",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (withinBudget) BudgetWithinGreen else BudgetOverRed,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
