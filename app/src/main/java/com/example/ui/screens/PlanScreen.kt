package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.IconCatalog
import com.example.data.model.SavingsGoalEntity
import com.example.ui.BudgetProgressItem
import com.example.ui.BudgetStatus
import com.example.ui.VlynciaUiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MonthSelectorPill
import com.example.ui.components.VlynciaSurfaceCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldIncome
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MonoTitleStyle
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseExpense
import com.example.ui.theme.SilverInk
import com.example.util.CurrencyFormatter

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
        accentHex: Long
    ) -> Unit,
    onDeleteGoal: (SavingsGoalEntity) -> Unit,
    onDepositGoal: (SavingsGoalEntity, Long, Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)

    var showBudgetDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<BudgetProgressItem?>(null) }

    var showGoalDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var depositingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Month Picker (when on Budgets tab)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.nav_plan),
                    style = MaterialTheme.typography.headlineMedium,
                    color = SilverInk
                )
                if (selectedSubTab == 0) {
                    MonthSelectorPill(
                        monthKey = state.selectedMonthKey,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth
                    )
                }
            }
        }

        // Sub-Tab Switcher: Anggaran Bulanan | Target Tabungan
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedSlate,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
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
                        showGoalDialog = true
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
                            showGoalDialog = true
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
                            showGoalDialog = true
                        },
                        onDepositClick = {
                            depositingGoal = goal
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

    if (showGoalDialog) {
        SavingsGoalEditorDialog(
            initialGoal = editingGoal,
            onDismiss = { showGoalDialog = false },
            onSave = { id, name, target, current, iconKey, accentHex ->
                onSaveGoal(id, name, target, current, iconKey, accentHex)
                showGoalDialog = false
            },
            onDelete = { goal ->
                onDeleteGoal(goal)
                showGoalDialog = false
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
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) CrimsonContainer else Color.Transparent)
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) CrimsonGlow else MutedSilver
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
        ratio > 1f -> RoseExpense
        ratio >= 0.8f -> AmberWarning
        else -> CrimsonGlow
    }

    VlynciaSurfaceCard(
        borderColor = CrimsonGlow.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.label_budget_remaining),
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSilver
                    )
                    Text(
                        text = CurrencyFormatter.formatRupiah(remaining, hidden = isHidden),
                        style = MonoTitleStyle,
                        color = if (remaining < 0L) RoseExpense else SilverInk
                    )
                }
                Button(
                    onClick = onAddBudgetClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("add_budget_banner_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Atur", style = MaterialTheme.typography.labelLarge)
                }
            }
            if (limit > 0L) {
                LinearProgressIndicator(
                    progress = { animProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = barColor,
                    trackColor = ElevatedSlate,
                    strokeCap = StrokeCap.Round
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Terpakai ${CurrencyFormatter.formatRupiah(spent, hidden = isHidden)}",
                        style = MonoSmallStyle,
                        color = MoonlightSilver
                    )
                    Text(
                        text = "Batas ${CurrencyFormatter.formatRupiah(limit, hidden = isHidden)}",
                        style = MonoSmallStyle,
                        color = MutedSilver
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

    val (statusLabel, statusColor, statusBg) = when (item.status) {
        BudgetStatus.OVER -> Triple(stringResource(R.string.label_budget_over), RoseExpense, RoseContainer)
        BudgetStatus.WARNING -> Triple(stringResource(R.string.label_budget_warning), AmberWarning, AmberContainer)
        BudgetStatus.SAFE -> Triple(stringResource(R.string.label_budget_safe), EmeraldIncome, EmeraldContainer)
    }

    VlynciaSurfaceCard(
        onClick = onClick,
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
                        .clip(RoundedCornerShape(12.dp))
                        .background(item.category.color.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.category.icon,
                        contentDescription = item.category.label,
                        tint = item.category.color,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.category.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = SilverInk,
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
                    shape = RoundedCornerShape(999.dp),
                    color = statusBg
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = statusColor,
                trackColor = ElevatedSlate,
                strokeCap = StrokeCap.Round
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = CurrencyFormatter.formatRupiah(item.spentAmount, hidden = isHidden),
                    style = MonoBodyStyle,
                    color = SilverInk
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
        borderColor = EmeraldIncome.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total Tabungan ($goalCount target)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSilver
                    )
                    Text(
                        text = CurrencyFormatter.formatRupiah(saved, hidden = isHidden),
                        style = MonoTitleStyle,
                        color = EmeraldIncome
                    )
                }
                Button(
                    onClick = onAddGoalClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("add_goal_banner_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Target", style = MaterialTheme.typography.labelLarge)
                }
            }
            if (target > 0L) {
                LinearProgressIndicator(
                    progress = { animProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = EmeraldIncome,
                    trackColor = ElevatedSlate,
                    strokeCap = StrokeCap.Round
                )
                Text(
                    text = "Dari total target ${CurrencyFormatter.formatRupiah(target, hidden = isHidden)} (${(ratio * 100).toInt()}%)",
                    style = MonoSmallStyle,
                    color = MoonlightSilver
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
    onDepositClick: () -> Unit
) {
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
        borderColor = (if (achieved) EmeraldIncome else accent).copy(alpha = 0.4f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_card_${goal.id}")
    ) {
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
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IconCatalog.goalIcon(goal.iconKey),
                        contentDescription = goal.name,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = goal.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = SilverInk,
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
                        style = MaterialTheme.typography.labelSmall,
                        color = if (achieved) EmeraldIncome else MutedSilver
                    )
                }

                Button(
                    onClick = onDepositClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldContainer,
                        contentColor = EmeraldIncome
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("deposit_goal_${goal.id}")
                ) {
                    Text(
                        text = stringResource(R.string.action_deposit_goal),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = if (achieved) EmeraldIncome else accent,
                trackColor = ElevatedSlate,
                strokeCap = StrokeCap.Round
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = CurrencyFormatter.formatRupiah(goal.currentAmount, hidden = isHidden),
                    style = MonoBodyStyle,
                    color = SilverInk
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
