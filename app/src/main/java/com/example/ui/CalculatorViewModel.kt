package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CalculationHistory
import com.example.data.CalculationRepository
import com.example.math.MathParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = CalculationRepository(database.calculationHistoryDao())

    val historyList: StateFlow<List<CalculationHistory>> = repository.allHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _liveResult = MutableStateFlow("")
    val liveResult: StateFlow<String> = _liveResult.asStateFlow()

    private var isResultCalculated = false

    private val operators = setOf('+', '-', '×', '÷')

    fun onDigitClick(digit: String) {
        if (isResultCalculated) {
            _expression.value = ""
            isResultCalculated = false
        }

        val currentExpr = _expression.value

        if (digit == ".") {
            if (currentExpr.isEmpty()) {
                _expression.value = "0."
            } else {
                val lastChar = currentExpr.last()
                if (operators.contains(lastChar)) {
                    _expression.value = currentExpr + "0."
                } else {
                    // Get the last number token in the expression
                    val lastOperatorIndex = currentExpr.indexOfLast { operators.contains(it) }
                    val lastToken = if (lastOperatorIndex == -1) currentExpr else currentExpr.substring(lastOperatorIndex + 1)
                    if (!lastToken.contains(".")) {
                        _expression.value = currentExpr + "."
                    }
                }
            }
        } else {
            _expression.value = currentExpr + digit
        }
        updateLiveResult()
    }

    fun onOperatorClick(op: String) {
        isResultCalculated = false
        val currentExpr = _expression.value

        if (currentExpr.isEmpty()) {
            // Allow minus as a prefix for negative numbers
            if (op == "-") {
                _expression.value = "-"
            }
            return
        }

        val lastChar = currentExpr.last()

        if (operators.contains(lastChar)) {
            // Replace the last operator with the newly selected one
            _expression.value = currentExpr.dropLast(1) + op
        } else {
            _expression.value = currentExpr + op
        }
        updateLiveResult()
    }

    fun onPercentageClick() {
        if (isResultCalculated) {
            isResultCalculated = false
        }
        val currentExpr = _expression.value
        if (currentExpr.isEmpty() || operators.contains(currentExpr.last())) {
            return
        }
        // Append percentage suffix
        _expression.value = currentExpr + "%"
        updateLiveResult()
    }

    fun onClearClick() {
        _expression.value = ""
        _liveResult.value = ""
        isResultCalculated = false
    }

    fun onBackspaceClick() {
        if (isResultCalculated) {
            _expression.value = ""
            _liveResult.value = ""
            isResultCalculated = false
            return
        }

        val currentExpr = _expression.value
        if (currentExpr.isNotEmpty()) {
            _expression.value = currentExpr.dropLast(1)
        }
        updateLiveResult()
    }

    fun onEqualClick() {
        val expr = _expression.value
        if (expr.isEmpty()) return

        // Prevent calculating lonely operators or incomplete expressions
        val lastChar = expr.last()
        if (operators.contains(lastChar)) return

        try {
            val numericResult = MathParser.evaluate(expr)
            val formattedResult = MathParser.formatResult(numericResult)

            if (formattedResult != "Error") {
                // Store in history
                viewModelScope.launch {
                    repository.insert(
                        CalculationHistory(
                            expression = expr,
                            result = formattedResult
                        )
                    )
                }
            }

            _expression.value = formattedResult
            _liveResult.value = ""
            isResultCalculated = true
        } catch (e: Exception) {
            _liveResult.value = "Error"
        }
    }

    fun onSelectHistoryItem(history: CalculationHistory) {
        _expression.value = history.expression
        _liveResult.value = "= ${history.result}"
        isResultCalculated = false
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    fun deleteHistoryItem(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    private fun updateLiveResult() {
        val expr = _expression.value
        if (expr.isEmpty()) {
            _liveResult.value = ""
            return
        }

        // Only show live preview if there's actually some calculation to perform (at least one operation or unary operand)
        val hasOperator = expr.any { operators.contains(it) || it == '%' }
        val lastChar = expr.last()

        if (!hasOperator || operators.contains(lastChar)) {
            // If it's just a single number or has a trailing operator, do not compute live yet
            _liveResult.value = ""
            return
        }

        try {
            val resultValue = MathParser.evaluate(expr)
            _liveResult.value = "= " + MathParser.formatResult(resultValue)
        } catch (e: Exception) {
            // Silence evaluation failures when user is mid-typing
            _liveResult.value = ""
        }
    }
}
