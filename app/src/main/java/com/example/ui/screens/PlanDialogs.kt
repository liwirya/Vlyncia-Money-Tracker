package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.CategoryCatalog
import com.example.data.model.IconCatalog
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.WalletEntity
import com.example.ui.BudgetProgressItem
import com.example.ui.components.BrutalActionButton
import com.example.ui.components.brutalShadow
import com.example.ui.theme.BrutalCanvas
import com.example.ui.theme.BrutalInk
import com.example.ui.theme.BrutalMintFill
import com.example.ui.theme.BrutalSand
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.MonoBodyStyle
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.RoseExpense
import com.example.util.CurrencyFormatter
import com.example.util.GoalPhotoStorage
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetEditorDialog(
    initialItem: BudgetProgressItem?,
    existingCategoryKeys: Set<String>,
    onDismiss: () -> Unit,
    onSave: (categoryKey: String, limitAmount: Long) -> Unit,
    onDelete: ((Long) -> Unit)? = null
) {
    val expenseCategories = remember {
        CategoryCatalog.expenseCategories.filter { it.key != "savings" }
    }
    var selectedCategoryKey by remember(initialItem) {
        mutableStateOf(
            initialItem?.budget?.categoryKey
                ?: expenseCategories.firstOrNull { it.key !in existingCategoryKeys }?.key
                ?: expenseCategories.first().key
        )
    }
    var limitText by remember(initialItem) {
        mutableStateOf(
            if (initialItem != null && initialItem.budget.limitAmount > 0L) {
                CurrencyFormatter.formatInputGrouping(initialItem.budget.limitAmount.toString())
            } else ""
        )
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    val quickPresets = remember {
        listOf(300_000L to "300rb", 500_000L to "500rb", 1_000_000L to "1 jt", 2_500_000L to "2,5 jt")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BrutalCanvas,
        titleContentColor = BrutalInk,
        textContentColor = BrutalInk,
        shape = RoundedCornerShape(18.dp),
        title = {
            Text(
                text = if (initialItem == null) "Atur Anggaran Bulanan" else "Ubah Anggaran",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Kategori Pengeluaran",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = BrutalInk
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    expenseCategories.forEach { cat ->
                        val selected = selectedCategoryKey == cat.key
                        Surface(
                            onClick = { selectedCategoryKey = cat.key },
                            shape = RoundedCornerShape(9.dp),
                            color = if (selected) BrutalYellow else BrutalWhite,
                            border = BorderStroke(1.75.dp, BrutalInk)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = cat.label,
                                    tint = BrutalInk,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = BrutalInk
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = limitText,
                    onValueChange = {
                        limitText = CurrencyFormatter.formatInputGrouping(it)
                        errorText = null
                    },
                    label = { Text("Batas Bulanan (Rp)") },
                    prefix = { Text("Rp ", style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold), color = BrutalInk) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorText != null,
                    supportingText = errorText?.let { msg -> { Text(msg) } },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = BrutalWhite,
                        unfocusedContainerColor = BrutalWhite,
                        focusedBorderColor = BrutalInk,
                        unfocusedBorderColor = BrutalInk,
                        focusedLabelColor = BrutalInk,
                        cursorColor = CrimsonPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_limit_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickPresets.forEach { (value, label) ->
                        Surface(
                            onClick = {
                                limitText = CurrencyFormatter.formatInputGrouping(value.toString())
                                errorText = null
                            },
                            shape = RoundedCornerShape(9.dp),
                            color = BrutalWhite,
                            border = BorderStroke(1.5.dp, BrutalInk)
                        ) {
                            Text(
                                text = label,
                                style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                                color = BrutalInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            Row {
                if (initialItem != null && onDelete != null) {
                    TextButton(
                        onClick = { onDelete(initialItem.budget.id) },
                        modifier = Modifier.testTag("budget_delete_button")
                    ) {
                        Text(
                            stringResource(R.string.action_delete),
                            color = RoseExpense,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_cancel), color = MutedSilver)
                }
            }
        },
        confirmButton = {
            BrutalActionButton(
                text = stringResource(R.string.action_save),
                onClick = {
                    val parsed = CurrencyFormatter.parseRupiahInput(limitText)
                    if (parsed <= 0L) {
                        errorText = "Masukkan nominal batas > Rp 0"
                    } else {
                        onSave(selectedCategoryKey, parsed)
                    }
                },
                containerColor = CrimsonPrimary,
                contentColor = BrutalWhite,
                height = 42.dp,
                shadowOffset = 2.dp,
                modifier = Modifier.testTag("budget_save_button")
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsGoalEditorSheet(
    initialGoal: SavingsGoalEntity?,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        name: String,
        targetAmount: Long,
        currentAmount: Long,
        iconKey: String,
        accentHex: Long,
        photoUri: String?
    ) -> Unit,
    onDelete: ((SavingsGoalEntity) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember(initialGoal) { mutableStateOf(initialGoal?.name ?: "") }
    var targetText by remember(initialGoal) {
        mutableStateOf(
            if (initialGoal != null && initialGoal.targetAmount > 0L) {
                CurrencyFormatter.formatInputGrouping(initialGoal.targetAmount.toString())
            } else ""
        )
    }
    var currentText by remember(initialGoal) {
        mutableStateOf(
            if (initialGoal != null && initialGoal.currentAmount > 0L) {
                CurrencyFormatter.formatInputGrouping(initialGoal.currentAmount.toString())
            } else ""
        )
    }
    var selectedIconKey by remember(initialGoal) {
        mutableStateOf(initialGoal?.iconKey ?: IconCatalog.goalIconOptions.first().first)
    }
    var selectedAccentHex by remember(initialGoal) {
        mutableLongStateOf(initialGoal?.accentHex ?: IconCatalog.accentPalette[1])
    }
    var photoPath by remember(initialGoal) {
        mutableStateOf(initialGoal?.photoUri)
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = GoalPhotoStorage.copyPickedPhotoToInternal(context, uri)
                if (savedPath != null) {
                    photoPath = savedPath
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BrutalCanvas,
        contentColor = BrutalInk,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initialGoal == null) "Target Tabungan Baru" else "Ubah Target Tabungan",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = BrutalInk
                )
                if (initialGoal != null && onDelete != null) {
                    IconButton(
                        onClick = { onDelete(initialGoal) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("goal_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = RoseExpense
                        )
                    }
                }
            }

            // 1. Custom Goal Photo Picker (Placed right above Goal Name)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Foto Target / Barang Impian (Opsional)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = BrutalInk
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .brutalShadow(cornerRadius = 14.dp, shadowOffset = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(BrutalWhite)
                        .border(2.dp, BrutalInk, RoundedCornerShape(14.dp))
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("goal_photo_picker_box"),
                    contentAlignment = Alignment.Center
                ) {
                    val currentPhoto = photoPath
                    if (!currentPhoto.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(File(currentPhoto))
                                .crossfade(true)
                                .build(),
                            contentDescription = "Preview foto target tabungan",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = BrutalYellow,
                                border = BorderStroke(1.75.dp, BrutalInk)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoCamera,
                                        contentDescription = "Ganti foto",
                                        tint = BrutalInk,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Ganti",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = BrutalInk
                                    )
                                }
                            }
                            Surface(
                                onClick = { photoPath = null },
                                shape = RoundedCornerShape(8.dp),
                                color = CrimsonPrimary,
                                border = BorderStroke(1.75.dp, BrutalInk),
                                modifier = Modifier.testTag("goal_remove_photo_button")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Hapus foto",
                                        tint = BrutalWhite,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BrutalYellow)
                                    .border(2.dp, BrutalInk, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddAPhoto,
                                    contentDescription = "Tambah foto target",
                                    tint = BrutalInk,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = "Ketuk untuk Tambah Foto dari Galeri",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = BrutalInk
                            )
                            Text(
                                text = "Misal foto laptop, motor, liburan, atau barang impian",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSilver
                            )
                        }
                    }
                }
            }

            // 2. Goal Name
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorText = null
                },
                label = { Text("Nama Target (mis. Dana Darurat, Laptop)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BrutalWhite,
                    unfocusedContainerColor = BrutalWhite,
                    focusedBorderColor = BrutalInk,
                    unfocusedBorderColor = BrutalInk,
                    focusedLabelColor = BrutalInk,
                    cursorColor = CrimsonPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_name_input")
            )

            // 3. Target & Current Amount
            OutlinedTextField(
                value = targetText,
                onValueChange = {
                    targetText = CurrencyFormatter.formatInputGrouping(it)
                    errorText = null
                },
                label = { Text("Target Nominal (Rp)") },
                prefix = { Text("Rp ", style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold), color = BrutalInk) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BrutalWhite,
                    unfocusedContainerColor = BrutalWhite,
                    focusedBorderColor = BrutalInk,
                    unfocusedBorderColor = BrutalInk,
                    focusedLabelColor = BrutalInk,
                    cursorColor = CrimsonPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_target_input")
            )

            OutlinedTextField(
                value = currentText,
                onValueChange = { currentText = CurrencyFormatter.formatInputGrouping(it) },
                label = { Text("Terkumpul Saat Ini (opsional)") },
                prefix = { Text("Rp ", style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold), color = BrutalInk) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BrutalWhite,
                    unfocusedContainerColor = BrutalWhite,
                    focusedBorderColor = BrutalInk,
                    unfocusedBorderColor = BrutalInk,
                    focusedLabelColor = BrutalInk,
                    cursorColor = CrimsonPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_current_input")
            )

            // 4. Icon & Color
            Text(
                "Ikon",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = BrutalInk
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconCatalog.goalIconOptions.forEach { (key, icon) ->
                    val selected = selectedIconKey == key
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) BrutalYellow else BrutalWhite)
                            .border(2.dp, BrutalInk, RoundedCornerShape(10.dp))
                            .clickable { selectedIconKey = key },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = BrutalInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text(
                "Warna Aksen",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = BrutalInk
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconCatalog.accentPalette.forEach { hex ->
                    val color = Color(hex)
                    val selected = selectedAccentHex == hex
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selected) 3.dp else 2.dp,
                                color = BrutalInk,
                                shape = CircleShape
                            )
                            .clickable { selectedAccentHex = hex },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = BrutalWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (errorText != null) {
                Text(
                    errorText!!,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = RoseExpense
                )
            }

            BrutalActionButton(
                text = if (initialGoal == null) "Simpan Target Tabungan" else "Simpan Perubahan",
                onClick = {
                    val target = CurrencyFormatter.parseRupiahInput(targetText)
                    val current = CurrencyFormatter.parseRupiahInput(currentText)
                    when {
                        name.trim().isEmpty() -> errorText = "Nama target wajib diisi"
                        target <= 0L -> errorText = "Target nominal harus > Rp 0"
                        else -> onSave(
                            initialGoal?.id ?: 0L,
                            name.trim(),
                            target,
                            current,
                            selectedIconKey,
                            selectedAccentHex,
                            photoPath
                        )
                    }
                },
                containerColor = CrimsonPrimary,
                contentColor = BrutalWhite,
                height = 52.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_save_button")
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun GoalDepositDialog(
    goal: SavingsGoalEntity,
    wallets: List<WalletEntity>,
    onDismiss: () -> Unit,
    onConfirmDeposit: (amount: Long, sourceWalletId: Long?) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var deductFromWallet by remember { mutableStateOf(wallets.isNotEmpty()) }
    var selectedWalletId by remember(wallets) { mutableLongStateOf(wallets.firstOrNull()?.id ?: 0L) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val remaining = (goal.targetAmount - goal.currentAmount).coerceAtLeast(0L)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BrutalCanvas,
        titleContentColor = BrutalInk,
        textContentColor = BrutalInk,
        shape = RoundedCornerShape(18.dp),
        title = {
            Text(
                "Setor ke ${goal.name}",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (remaining > 0L) {
                        "Sisa menuju target: ${CurrencyFormatter.formatRupiah(remaining)}"
                    } else {
                        "Target sudah tercapai! Anda tetap bisa menambah tabungan."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = CurrencyFormatter.formatInputGrouping(it)
                        errorText = null
                    },
                    label = { Text("Nominal Setoran (Rp)") },
                    prefix = { Text("Rp ", style = MonoBodyStyle.copy(fontWeight = FontWeight.Bold), color = BrutalInk) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorText != null,
                    supportingText = errorText?.let { msg -> { Text(msg) } },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = BrutalWhite,
                        unfocusedContainerColor = BrutalWhite,
                        focusedBorderColor = BrutalInk,
                        unfocusedBorderColor = BrutalInk,
                        focusedLabelColor = BrutalInk,
                        cursorColor = CrimsonPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_deposit_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(50_000L to "50rb", 100_000L to "100rb", 500_000L to "500rb").forEach { (amt, label) ->
                        Surface(
                            onClick = {
                                amountText = CurrencyFormatter.formatInputGrouping(amt.toString())
                                errorText = null
                            },
                            shape = RoundedCornerShape(9.dp),
                            color = BrutalWhite,
                            border = BorderStroke(1.5.dp, BrutalInk)
                        ) {
                            Text(
                                text = label,
                                style = MonoSmallStyle.copy(fontWeight = FontWeight.Bold),
                                color = BrutalInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (remaining > 0L) {
                        Surface(
                            onClick = {
                                amountText = CurrencyFormatter.formatInputGrouping(remaining.toString())
                                errorText = null
                            },
                            shape = RoundedCornerShape(9.dp),
                            color = BrutalMintFill,
                            border = BorderStroke(1.5.dp, BrutalInk)
                        ) {
                            Text(
                                text = "Lunasi",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BrutalInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (wallets.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { deductFromWallet = !deductFromWallet }
                    ) {
                        Checkbox(
                            checked = deductFromWallet,
                            onCheckedChange = { deductFromWallet = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = BrutalInk,
                                checkmarkColor = BrutalYellow
                            )
                        )
                        Text(
                            text = "Potong dari dompet & catat transaksi",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = BrutalInk
                        )
                    }

                    if (deductFromWallet) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            wallets.forEach { wallet ->
                                val selected = wallet.id == selectedWalletId
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedWalletId = wallet.id },
                                    label = {
                                        Text(
                                            wallet.name,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = BrutalWhite,
                                        labelColor = BrutalInk,
                                        selectedContainerColor = BrutalMintFill,
                                        selectedLabelColor = BrutalInk
                                    ),
                                    border = BorderStroke(1.5.dp, BrutalInk)
                                )
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = MutedSilver)
            }
        },
        confirmButton = {
            BrutalActionButton(
                text = "Setor",
                onClick = {
                    val amt = CurrencyFormatter.parseRupiahInput(amountText)
                    if (amt <= 0L) {
                        errorText = "Masukkan nominal > Rp 0"
                    } else {
                        onConfirmDeposit(amt, if (deductFromWallet && selectedWalletId != 0L) selectedWalletId else null)
                    }
                },
                containerColor = BrutalMintFill,
                contentColor = BrutalInk,
                height = 42.dp,
                shadowOffset = 2.dp,
                modifier = Modifier.testTag("goal_deposit_confirm_button")
            )
        }
    )
}
