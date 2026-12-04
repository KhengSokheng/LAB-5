package com.example.lab5.util

object Strings {
    fun appTitle(isKhmer: Boolean) = if (isKhmer) "កម្មវិធីគ្រប់គ្រងចំណាយ" else "Expense Tracker"
    fun totalExpenses(isKhmer: Boolean) = if (isKhmer) "ចំណាយសរុប (រៀល)" else "Total Expenses (KHR)"
    fun filterAll(isKhmer: Boolean) = if (isKhmer) "ទាំងអស់" else "All"
    fun noExpenses(isKhmer: Boolean) = if (isKhmer) "គ្មានចំណាយទេ" else "No expenses yet"
    fun addExpense(isKhmer: Boolean) = if (isKhmer) "បន្ថែមចំណាយ" else "Add Expense"

    // Detail Screen
    fun expenseDetail(isKhmer: Boolean) = if (isKhmer) "ព័ត៌មានលម្អិតចំណាយ" else "Expense Details"
    fun amountLabel(isKhmer: Boolean) = if (isKhmer) "ចំនួនទឹកប្រាក់" else "Amount"
    fun currencyLabel(isKhmer: Boolean) = if (isKhmer) "រូបិយប័ណ្ណ" else "Currency"
    fun categoryLabel(isKhmer: Boolean) = if (isKhmer) "ប្រភេទចំណាយ" else "Category"
    fun dateLabel(isKhmer: Boolean) = if (isKhmer) "កាលបរិច្ឆេទ" else "Date"
    fun remarkLabel(isKhmer: Boolean) = if (isKhmer) "កំណត់ចំណាំ" else "Remark"
    fun edit(isKhmer: Boolean) = if (isKhmer) "កែប្រែ" else "Edit"
    fun delete(isKhmer: Boolean) = if (isKhmer) "លុប" else "Delete"
    fun expenseNotFound(isKhmer: Boolean) = if (isKhmer) "រកមិនឃើញទិន្នន័យចំណាយទេ" else "Expense not found"

    // Dialogs
    fun confirmDeleteTitle(isKhmer: Boolean) = if (isKhmer) "តើអ្នកពិតជាចង់លុបឬ?" else "Delete Expense?"
    fun confirmDeleteMessage(isKhmer: Boolean) = if (isKhmer) "តើអ្នកប្រាកដជាចង់លុបចំណាយនេះទេ?" else "Are you sure you want to delete this expense?"
    fun confirm(isKhmer: Boolean) = if (isKhmer) "យល់ព្រម" else "Confirm"
    fun cancel(isKhmer: Boolean) = if (isKhmer) "បោះបង់" else "Cancel"

    // Form Screen
    fun addFormTitle(isKhmer: Boolean) = if (isKhmer) "បន្ថែមចំណាយថ្មី" else "Add New Expense"
    fun editFormTitle(isKhmer: Boolean) = if (isKhmer) "កែប្រែចំណាយ" else "Edit Expense"
    fun save(isKhmer: Boolean) = if (isKhmer) "រក្សាទុក" else "Save"
    fun selectCategoryHint(isKhmer: Boolean) = if (isKhmer) "ជ្រើសរើសប្រភេទចំណាយ" else "Choose a category"
    fun optionalRemarkHint(isKhmer: Boolean) = if (isKhmer) "កំណត់ចំណាំ (ជម្រើស)" else "Optional remark"

    // Validation Errors (exact matches from Lab 5 specification!)
    fun errorAmount(isKhmer: Boolean) = if (isKhmer) "បញ្ចូលចំនួនទឹកប្រាក់ច្រើនជាង ០" else "Enter an amount more than 0"
    fun errorCategory(isKhmer: Boolean) = if (isKhmer) "ជ្រើសរើសប្រភេទចំណាយ" else "Choose a category"
    fun errorRemark(isKhmer: Boolean) = if (isKhmer) "ប្រើប្រាស់ ៦០ តួអក្សរ ឬ តិចជាងនេះ" else "Use 60 characters or fewer"

    // Discard Unsaved Changes Dialog
    fun discardTitle(isKhmer: Boolean) = if (isKhmer) "បោះបង់ការផ្លាស់ប្តូរ?" else "Discard changes?"
    fun discardMessage(isKhmer: Boolean) = if (isKhmer) "អ្នកមានការផ្លាស់ប្តូរដែលមិនទាន់បានរក្សាទុក។ តើអ្នកចង់បោះបង់វាទេ?" else "You have unsaved changes. Do you want to discard them?"
    fun keepEditing(isKhmer: Boolean) = if (isKhmer) "បន្តកែប្រែ" else "Keep editing"
    fun discard(isKhmer: Boolean) = if (isKhmer) "បោះបង់" else "Discard"

    // Snackbar Messages
    fun expenseSaved(isKhmer: Boolean) = if (isKhmer) "បានរក្សាទុកចំណាយ" else "Expense saved"
    fun expenseDeleted(isKhmer: Boolean) = if (isKhmer) "បានលុបចំណាយ" else "Expense deleted"
    fun undo(isKhmer: Boolean) = if (isKhmer) "សារឡើងវិញ" else "Undo"
}
