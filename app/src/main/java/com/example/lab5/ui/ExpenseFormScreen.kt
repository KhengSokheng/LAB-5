package com.example.lab5.ui

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.lab5.model.Currency
import com.example.lab5.model.Expense
import com.example.lab5.model.ExpenseCategory
import com.example.lab5.util.Strings
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormScreen(
    initialExpense: Expense?,
    isKhmer: Boolean,
    onBack: () -> Unit,
    onSave: (Expense) -> Unit
) {
    val context = LocalContext.current
    val isEdit = initialExpense != null

    // Form state holder
    var amountText by remember { mutableStateOf(initialExpense?.amount?.let { if (it % 1 == 0.0) it.toLong().toString() else it.toString() } ?: "") }
    var currency by remember { mutableStateOf(initialExpense?.currency ?: Currency.KHR) }
    var category by remember { mutableStateOf<ExpenseCategory?>(initialExpense?.category) }

    val todayFormatted = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
    var dateText by remember { mutableStateOf(initialExpense?.date ?: todayFormatted) }
    var remarkText by remember { mutableStateOf(initialExpense?.remark ?: "") }

    // Track touch state for error visibility (No error shows when Form opens!)
    var amountTouched by remember { mutableStateOf(false) }
    var categoryTouched by remember { mutableStateOf(false) }
    var remarkTouched by remember { mutableStateOf(false) }

    // Validation logic
    val amountVal = amountText.toDoubleOrNull()
    val isAmountValid = amountVal != null && amountVal > 0.0
    val isCategoryValid = category != null
    val isRemarkValid = remarkText.length <= 60

    val isFormValid = isAmountValid && isCategoryValid && isRemarkValid

    // Track if user changed any field from initial values
    val initialAmountText = initialExpense?.amount?.let { if (it % 1 == 0.0) it.toLong().toString() else it.toString() } ?: ""
    val initialCurrency = initialExpense?.currency ?: Currency.KHR
    val initialCategory = initialExpense?.category
    val initialDate = initialExpense?.date ?: todayFormatted
    val initialRemark = initialExpense?.remark ?: ""

    val hasUnsavedChanges = amountText != initialAmountText ||
            currency != initialCurrency ||
            category != initialCategory ||
            dateText != initialDate ||
            remarkText != initialRemark

    var showDiscardDialog by remember { mutableStateOf(false) }

    fun handleBack() {
        if (hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    // Intercept hardware / gesture back button
    BackHandler(onBack = { handleBack() })

    // DatePicker setup
    val calendar = Calendar.getInstance()
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val cal = Calendar.getInstance()
                cal.set(year, month, dayOfMonth)
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                dateText = sdf.format(cal.time)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isEdit) Strings.editFormTitle(isKhmer) else Strings.addFormTitle(isKhmer))
                },
                navigationIcon = {
                    IconButton(onClick = { handleBack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    // Placement D8: Save button in TopAppBar (also bottom button below for convenience)
                    IconButton(
                        enabled = isFormValid,
                        onClick = {
                            if (isFormValid && category != null && amountVal != null) {
                                val expenseToSave = Expense(
                                    id = initialExpense?.id ?: UUID.randomUUID().toString(),
                                    amount = amountVal,
                                    currency = currency,
                                    category = category!!,
                                    date = dateText,
                                    remark = remarkText
                                )
                                onSave(expenseToSave)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = Strings.save(isKhmer),
                            tint = if (isFormValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Amount & Currency Row
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            amountText = it
                            amountTouched = true
                        },
                        label = { Text(Strings.amountLabel(isKhmer)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = amountTouched && !isAmountValid,
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    // Currency Selector (KHR / USD)
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.height(56.dp)
                    ) {
                        SegmentedButton(
                            selected = currency == Currency.KHR,
                            onClick = { currency = Currency.KHR },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                        ) {
                            Text("KHR")
                        }
                        SegmentedButton(
                            selected = currency == Currency.USD,
                            onClick = { currency = Currency.USD },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                        ) {
                            Text("USD")
                        }
                    }
                }

                // Error message slides in smoothly (AnimatedVisibility)
                AnimatedVisibility(
                    visible = amountTouched && !isAmountValid,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Text(
                        text = Strings.errorAmount(isKhmer),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }
            }

            // Category Picker (D7)
            Column {
                Text(
                    text = Strings.categoryLabel(isKhmer),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                var dropdownExpanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = {
                        dropdownExpanded = !dropdownExpanded
                        categoryTouched = true
                    }
                ) {
                    OutlinedTextField(
                        value = category?.getLabel(isKhmer) ?: "",
                        onValueChange = {},
                        readOnly = true,
                        placeholder = { Text(Strings.selectCategoryHint(isKhmer)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        isError = categoryTouched && !isCategoryValid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )

                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        ExpenseCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.getLabel(isKhmer)) },
                                onClick = {
                                    category = cat
                                    categoryTouched = true
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Animated Error message for Category
                AnimatedVisibility(
                    visible = categoryTouched && !isCategoryValid,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Text(
                        text = Strings.errorCategory(isKhmer),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }
            }

            // Date Picker (Never typed, calendar dialog only)
            Column {
                OutlinedTextField(
                    value = dateText,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(Strings.dateLabel(isKhmer)) },
                    trailingIcon = {
                        IconButton(onClick = { datePickerDialog.show() }) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Pick Date"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() }
                )
            }

            // Remark (Optional, max 60 chars)
            Column {
                OutlinedTextField(
                    value = remarkText,
                    onValueChange = {
                        remarkText = it
                        remarkTouched = true
                    },
                    label = { Text(Strings.remarkLabel(isKhmer)) },
                    placeholder = { Text(Strings.optionalRemarkHint(isKhmer)) },
                    isError = remarkTouched && !isRemarkValid,
                    supportingText = {
                        Text("${remarkText.length}/60")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Animated Error message for Remark
                AnimatedVisibility(
                    visible = remarkTouched && !isRemarkValid,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Text(
                        text = Strings.errorRemark(isKhmer),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // D8: Save Button (Full Width, disabled until every field passes rule)
            Button(
                onClick = {
                    if (isFormValid && category != null && amountVal != null) {
                        val expenseToSave = Expense(
                            id = initialExpense?.id ?: UUID.randomUUID().toString(),
                            amount = amountVal,
                            currency = currency,
                            category = category!!,
                            date = dateText,
                            remark = remarkText
                        )
                        onSave(expenseToSave)
                    }
                },
                enabled = isFormValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = Strings.save(isKhmer),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }

    // Discard Unsaved Changes Dialog
    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(Strings.discardTitle(isKhmer)) },
            text = { Text(Strings.discardMessage(isKhmer)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    }
                ) {
                    Text(
                        text = Strings.discard(isKhmer),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(Strings.keepEditing(isKhmer))
                }
            }
        )
    }
}
