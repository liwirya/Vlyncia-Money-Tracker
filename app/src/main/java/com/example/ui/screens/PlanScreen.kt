package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.IconCatalog
import com.example.data.model.SavingsGoalEntity
import com.example.ui.BudgetProgressItem
import com.example.ui.BudgetStatus
import com.example.ui.VlynciaUiState
import com.example.ui.components.BrutalActionButton
import com.example.ui.components.BrutalProgressBar
import com.example.ui.components.BrutalTokens
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MonthSelectorPill
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.VlynciaSurfaceCard
import com.example.ui.components.brutalShadow
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalMintFill
import com.example.ui.theme.BrutalSand
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MonoTitleStyle
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseExpense
import com.example.util.CurrencyFormatter
import com.example.util.GoalPhotoStorage
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun PlanScreen(
    state: VlynciaUiState,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onBackToHome: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSaveBudget: (categoryKey: String, limitAmount: Long) -> Unit,
    onDeleteBudget: (Long) -> Unit,
    onSaveGoal: (
        id: Long,
        name: String,
        targetAmount: Long,
        currentAmount: Long,
        iconKey: String,
        accentHex: Long,
        photoUri: String?
    ) -> Unit,
    onUpdateGoalPhoto: (SavingsGoalEntity, String?) -> Unit,
    onDeleteGoal: (SavingsGoalEntity) -> Unit,
    onDepositGoal: (SavingsGoalEntity, Long, Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showBudgetDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<BudgetProgressItem?>(null) }

    var showGoalSheet by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var depositingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var photoTargetGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    val quickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val goal = photoTargetGoal
        photoTargetGoal = null
        if (uri != null && goal != null) {
            scope.launch {
                val savedPath = GoalPhotoStorage.copyPickedPhotoToInternal(context, uri)
                if (savedPath != null) {
                    onUpdateGoalPhoto(goal, savedPath)
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Unified Neo-Brutalist Header
        item {
            ScreenTopHeader(
                title = stringResource(R.string.nav_plan),
                trailing = if (selectedSubTab == 0) {
                    {
                        MonthSelectorPill(
                            monthKey = state.selectedMonthKey,
                            onPreviousMonth = onPreviousMonth,
                            onNextMonth = onNextMonth
                        )
                    }
                } else null
            )
        }

        // 2. Neo-Brutalist Sub-Tab Switcher
        item {
            val switcherShape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .brutalShadow(cornerRadius = 12.dp, shadowOffset = BrutalTokens.ShadowMedium)
                    .clip(switcherShape)
                    .background(BrutalWhite)
                    .border(BrutalTokens.BorderCard, BrutalInk, switcherShape)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PlanSubTabButton(
                        label = stringResource(R.string.tab_budgets),
                        selected = selectedSubTab == 0,
                        onClick = { onSelectSubTab(0) },
                        testTag = "plan_tab_budgets",
                        modifier = Modifier.weight(1f)
                    )
                    PlanSubTabButton(
                        label = stringResource(R.string.tab_goals),
                        selected = selectedSubTab == 1,
                        onClick = { onSelectSubTab(1) },
                        testTag = "plan_tab_goals",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (selectedSubTab == 0) {
            // === ANGGARAN BULANAN ===
            item {
                BudgetSummaryBanner(
                    spent = state.totalBudgetSpent,
                    limit = state.totalBudgetLimit,
                    isHidden = state.isBalanceHidden,
                    onAddBudgetClick = {
                        editingBudget = null
                        showBudgetDialog = true
                    }
                )
            }

            if (state.budgetItems.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.PieChart,
                        title = stringResource(R.string.empty_budgets_title),
                        description = stringResource(R.string.empty_budgets_desc),
                        ctaLabel = stringResource(R.string.action_set_budget),
                        onCtaClick = {
                            editingBudget = null
                            showBudgetDialog = true
                        },
                        ctaTestTag = "empty_add_budget_button"
                    )
                }
            } else {
                items(state.budgetItems, key = { it.budget.id }) { item ->
                    BudgetProgressCard(
                        item = item,
                        isHidden = state.isBalanceHidden,
                        onClick = {
                            editingBudget = item
                            showBudgetDialog = true
                        }
                    )
                }
            }
        } else {
            // === TARGET TABUNGAN ===
            item {
                GoalsSummaryBanner(
                    saved = state.totalGoalsSaved,
                    target = state.totalGoalsTarget,
                    goalCount = state.savingsGoals.size,
                    isHidden = state.isBalanceHidden,
                    onAddGoalClick = {
                        editingGoal = null
                        showGoalSheet = true
                    }
                )
            }

            if (state.savingsGoals.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.Flag,
                        title = stringResource(R.string.empty_goals_title),
                        description = stringResource(R.string.empty_goals_desc),
                        ctaLabel = stringResource(R.string.action_add_goal),
                        onCtaClick = {
                            editingGoal = null
                            showGoalSheet = true
                        },
                        ctaTestTag = "empty_add_goal_button"
                    )
                }
            } else {
                items(state.savingsGoals, key = { it.id }) { goal ->
                    SavingsGoalCard(
                        goal = goal,
                        isHidden = state.isBalanceHidden,
                        onEditClick = {
                            editingGoal = goal
                            showGoalSheet = true
                        },
                        onDepositClick = {
                            depositingGoal = goal
                        },
                        onPickPhotoClick = {
                            photoTargetGoal = goal
                            quickPhotoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }
            }
        }
    }

    if (showBudgetDialog) {
        BudgetEditorDialog(
            initialItem = editingBudget,
            existingCategoryKeys = state.budgetItems.map { it.budget.categoryKey }.toSet(),
            onDismiss = { showBudgetDialog = false },
            onSave = { catKey, limit ->
                onSaveBudget(catKey, limit)
                showBudgetDialog = false
            },
            onDelete = { id ->
                onDeleteBudget(id)
                showBudgetDialog = false
            }
        )
    }

    if (showGoalSheet) {
        SavingsGoalEditorSheet(
            initialGoal = editingGoal,
            onDismiss = { showGoalSheet = false },
            onSave = { id, name, target, current, iconKey, accentHex, photoUri ->
                onSaveGoal(id, name, target, current, iconKey, accentHex, photoUri)
                showGoalSheet = false
            },
            onDelete = { goal ->
                onDeleteGoal(goal)
                showGoalSheet = false
            }
        )
    }

    depositingGoal?.let { goal ->
        GoalDepositDialog(
            goal = goal,
            wallets = state.wallets,
            onDismiss = { depositingGoal = null },
            onConfirmDeposit = { amount, walletId ->
                onDepositGoal(goal, amount, walletId)
                depositingGoal = null
            }
        )
    }
}

@Composable
private fun PlanSubTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) BrutalYellow else Color.Transparent)
            .border(
                width = if (selected) 1.75.dp else 0.dp,
                color = if (selected) BrutalInk else Color.Transparent,
                shape = RoundedCornerShape(9.dp)
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = if (selected) BrutalInk else MutedSilver,
            maxLines = 1
        )
    }
}

@Composable
private fun BudgetSummaryBanner(
    spent: Long,
    limit: Long,
    isHidden: Boolean,
    onAddBudgetClick: () -> Unit
) {
    val remaining = limit - spent
    val ratio = if (limit > 0L) spent.toFloat() / limit.toFloat() else 0f
    val animProgress by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 280f),
        label = "total_budget_progress"
    )
    val barColor = when {
        ratio > 1f -> CrimsonPrimary
        ratio >= 0.8f -> BrutalYellow
        else -> BrutalMintFill
    }

    VlynciaSurfaceCard(
        containerColor = BrutalYellow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.label_budget_remaining).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = BrutalInk
                    )
                    Text(
                        text = CurrencyFormatter.formatRupiah(remaining, hidden = isHidden),
                        style = MonoTitleStyle.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (remaining < 0L) RoseExpense else BrutalInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
                BrutalActionButton(
                    text = "Atur",
                    onClick = onAddBudgetClick,
                    containerColor = CrimsonPrimary,
                    contentColor = BrutalWhite,
                    icon = Icons.Rounded.Add,
                    height = 42.dp,
                    shadowOffset = 2.dp,
                    modifier = Modifier.testTag("add_budget_banner_button")
                )
            }
            if (limit > 0L) {
                BrutalProgressBar(
                    progress = animProgress,
                    fillColor = barColor,
                    trackColor = BrutalWhite,
                    height = 12.dp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Terpakai ${CurrencyFormatter.formatRupiah(spent, hidden = isHidden)}",
                        style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                        color = BrutalInk
                    )
                    Text(
                        text = "Batas ${CurrencyFormatter.formatRupiah(limit, hidden = isHidden)}",
                        style = MonoSmallStyle,
                        color = BrutalInk.copy(alpha = 0.78f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetProgressCard(
    item: BudgetProgressItem,
    isHidden: Boolean,
    onClick: () -> Unit
) {
    val animProgress by animateFloatAsState(
        targetValue = item.clampedProgress,
        animationSpec = spring(stiffness = 260f),
        label = "budget_item_${item.budget.id}"
    )

    val (statusLabel, fillColor, badgeBg) = when (item.status) {
        BudgetStatus.OVER -> Triple(stringResource(R.string.label_budget_over), CrimsonPrimary, CrimsonPrimary)
        BudgetStatus.WARNING -> Triple(stringResource(R.string.label_budget_warning), BrutalYellow, BrutalYellow)
        BudgetStatus.SAFE -> Triple(stringResource(R.string.label_budget_safe), BrutalMintFill, BrutalMintFill)
    }
    val badgeFg = if (item.status == BudgetStatus.OVER) BrutalWhite else BrutalInk

    VlynciaSurfaceCard(
        onClick = onClick,
        containerColor = BrutalWhite,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("budget_card_${item.budget.categoryKey}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(item.category.color.copy(alpha = 0.24f))
                        .border(1.75.dp, BrutalInk, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.category.icon,
                        contentDescription = item.category.label,
                        tint = BrutalInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.category.label,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = BrutalInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.percentage}% dari batas bulanan",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg,
                    border = BorderStroke(1.5.dp, BrutalInk)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            BrutalProgressBar(
                progress = animProgress,
                fillColor = fillColor,
                height = 11.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = CurrencyFormatter.formatRupiah(item.spentAmount, hidden = isHidden),
                    style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold),
                    color = BrutalInk
                )
                Text(
                    text = "/ ${CurrencyFormatter.formatRupiah(item.budget.limitAmount, hidden = isHidden)}",
                    style = MonoSmallStyle,
                    color = MutedSilver
                )
            }
        }
    }
}

@Composable
private fun GoalsSummaryBanner(
    saved: Long,
    target: Long,
    goalCount: Int,
    isHidden: Boolean,
    onAddGoalClick: () -> Unit
) {
    val ratio = if (target > 0L) saved.toFloat() / target.toFloat() else 0f
    val animProgress by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 280f),
        label = "goals_total_progress"
    )

    VlynciaSurfaceCard(
        containerColor = BrutalMintFill,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TOTAL TABUNGAN ($goalCount TARGET)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = BrutalInk
                    )
                    Text(
                        text = CurrencyFormatter.formatRupiah(saved, hidden = isHidden),
                        style = MonoTitleStyle.copy(fontWeight = FontWeight.ExtraBold),
                        color = BrutalInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
                BrutalActionButton(
                    text = "Target",
                    onClick = onAddGoalClick,
                    containerColor = CrimsonPrimary,
                    contentColor = BrutalWhite,
                    icon = Icons.Rounded.Add,
                    height = 42.dp,
                    shadowOffset = 2.dp,
                    modifier = Modifier.testTag("add_goal_banner_button")
                )
            }
            if (target > 0L) {
                BrutalProgressBar(
                    progress = animProgress,
                    fillColor = BrutalYellow,
                    trackColor = BrutalWhite,
                    height = 12.dp
                )
                Text(
                    text = "Dari total target ${CurrencyFormatter.formatRupiah(target, hidden = isHidden)} (${(ratio * 100).toInt()}%)",
                    style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                    color = BrutalInk
                )
            }
        }
    }
}

@Composable
private fun SavingsGoalCard(
    goal: SavingsGoalEntity,
    isHidden: Boolean,
    onEditClick: () -> Unit,
    onDepositClick: () -> Unit,
    onPickPhotoClick: () -> Unit
) {
    val context = LocalContext.current
    val accent = Color(goal.accentHex)
    val ratio = if (goal.targetAmount > 0L) goal.currentAmount.toFloat() / goal.targetAmount.toFloat() else 0f
    val achieved = ratio >= 1f
    val animProgress by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 260f),
        label = "goal_progress_${goal.id}"
    )

    VlynciaSurfaceCard(
        onClick = onEditClick,
        containerColor = BrutalWhite,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_card_${goal.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // === TOP PHOTO BANNER ABOVE GOAL NAME ===
            val photoPath = goal.photoUri
            if (!photoPath.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .background(BrutalSand)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(File(photoPath))
                            .crossfade(true)
                            .build(),
                        contentDescription = "Foto target ${goal.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top-left progress pill
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (achieved) BrutalMintFill else BrutalYellow,
                        border = BorderStroke(1.75.dp, BrutalInk),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (achieved) "TERCAPAI!" else "${(ratio * 100).toInt()}%",
                            style = MonoSmallStyle.copy(fontWeight = FontWeight.ExtraBold),
                            color = BrutalInk,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }

                    // Top-right Change Photo button (exact-bounds containment)
                    val changePhotoShape = RoundedCornerShape(8.dp)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .brutalShadow(cornerRadius = 8.dp, shadowOffset = BrutalTokens.ShadowControl)
                            .clip(changePhotoShape)
                            .background(BrutalWhite)
                            .border(BrutalTokens.BorderControl, BrutalInk, changePhotoShape)
                            .clickable(onClick = onPickPhotoClick)
                            .testTag("change_goal_photo_${goal.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = "Ganti foto target",
                                tint = BrutalInk,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Foto",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BrutalInk
                            )
                        }
                    }
                }
                HorizontalDivider(color = BrutalInk, thickness = 2.dp)
            } else {
                // Clean Neo-Brutalist Add Photo Strip above Goal Name
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(accent.copy(alpha = 0.16f))
                        .clickable(onClick = onPickPhotoClick)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("add_goal_photo_${goal.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(BrutalWhite)
                                .border(1.75.dp, BrutalInk, RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddAPhoto,
                                contentDescription = "Tambah foto target",
                                tint = BrutalInk,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Tambah Foto Barang / Impian",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = BrutalInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Ketuk untuk pasang foto di atas target ini",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = BrutalYellow,
                        border = BorderStroke(1.5.dp, BrutalInk)
                    ) {
                        Text(
                            text = "+ Foto",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BrutalInk,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                HorizontalDivider(color = BrutalInk, thickness = 2.dp)
            }

            // === GOAL NAME, DEPOSIT ACTION & PROGRESS ===
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.25f))
                            .border(1.75.dp, BrutalInk, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = IconCatalog.goalIcon(goal.iconKey),
                            contentDescription = goal.name,
                            tint = BrutalInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = goal.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = BrutalInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (achieved) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = stringResource(R.string.label_goal_achieved),
                                    tint = EmeraldIncome,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = if (achieved) {
                                stringResource(R.string.label_goal_achieved)
                            } else {
                                "${(ratio * 100).toInt()}% terkumpul"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (achieved) EmeraldIncome else MutedSilver
                        )
                    }

                    BrutalActionButton(
                        text = stringResource(R.string.action_deposit_goal),
                        onClick = onDepositClick,
                        containerColor = BrutalMintFill,
                        contentColor = BrutalInk,
                        height = 40.dp,
                        shadowOffset = 2.dp,
                        modifier = Modifier.testTag("deposit_goal_${goal.id}")
                    )
                }

                BrutalProgressBar(
                    progress = animProgress,
                    fillColor = if (achieved) BrutalMintFill else accent,
                    height = 12.dp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = CurrencyFormatter.formatRupiah(goal.currentAmount, hidden = isHidden),
                        style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold),
                        color = BrutalInk
                    )
                    Text(
                        text = "Target ${CurrencyFormatter.formatRupiah(goal.targetAmount, hidden = isHidden)}",
                        style = MonoSmallStyle,
                        color = MutedSilver
                    )
                }
            }
        }
    }
}
