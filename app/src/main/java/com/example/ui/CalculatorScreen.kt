package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalculationHistory
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.KeypadGrey
import com.example.ui.theme.TextAccentGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.flow.StateFlow

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val expression by viewModel.expression.collectAsState()
    val liveResult by viewModel.liveResult.collectAsState()
    val historyList by viewModel.historyList.collectAsState()

    var showHistory by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                // Top Bar / Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Calculator",
                        color = TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.testTag("app_title")
                    )

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showHistory = !showHistory
                        },
                        modifier = Modifier.testTag("history_toggle_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Show history",
                            tint = if (historyList.isNotEmpty()) TextAccentGreen else TextSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // Display Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.5f)
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.End
                ) {
                    // Recent calculations inline preview (if history has items, show the very last one as smaller text)
                    if (historyList.isNotEmpty() && expression.isEmpty()) {
                        val lastHistory = historyList.first()
                        Text(
                            text = "${lastHistory.expression} = ${lastHistory.result}",
                            color = TextSecondary.copy(alpha = 0.7f),
                            fontSize = 18.sp,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.onSelectHistoryItem(lastHistory)
                                }
                                .padding(vertical = 4.dp)
                                .testTag("last_history_preview")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Input / Current Expression
                    val fontSize = when {
                        expression.length > 20 -> 26.sp
                        expression.length > 12 -> 36.sp
                        else -> 48.sp
                    }

                    Text(
                        text = if (expression.isEmpty()) "0" else expression,
                        color = if (expression.isEmpty()) TextSecondary else TextPrimary,
                        fontSize = fontSize,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                        maxLines = 3,
                        lineHeight = fontSize * 1.15f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("expression_display")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live preview of computation
                    Text(
                        text = liveResult,
                        color = TextAccentGreen,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp)
                            .testTag("live_result_display")
                    )
                }

                // Keypad Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(3.5f)
                        .background(
                            color = DarkSurface,
                            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                        )
                        .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
                        .padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Keypad row layouts
                        val rows = listOf(
                            listOf("AC" to "C", "⌫" to "backspace", "%" to "%", "÷" to "÷"),
                            listOf("7" to "7", "8" to "8", "9" to "9", "×" to "×"),
                            listOf("4" to "4", "5" to "5", "6" to "6", "-" to "-"),
                            listOf("1" to "1", "2" to "2", "3" to "3", "+" to "+"),
                            listOf("0" to "0", "00" to "00", "." to ".", "=" to "=")
                        )

                        for (row in rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                for ((label, code) in row) {
                                    CalculatorButton(
                                        label = if (label == "AC" && expression.isNotEmpty()) "C" else label,
                                        code = code,
                                        onSelection = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            when (it) {
                                                "C" -> viewModel.onClearClick()
                                                "backspace" -> viewModel.onBackspaceClick()
                                                "%" -> viewModel.onPercentageClick()
                                                "÷", "×", "-", "+" -> viewModel.onOperatorClick(it)
                                                "=" -> viewModel.onEqualClick()
                                                else -> viewModel.onDigitClick(it)
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatioSafe()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Slide-up History Panel Overlay
            AnimatedVisibility(
                visible = showHistory,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(durationMillis = 300)
                ),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(durationMillis = 300)
                )
            ) {
                HistoryPanel(
                    historyList = historyList,
                    onSelect = { historyItem ->
                        viewModel.onSelectHistoryItem(historyItem)
                        showHistory = false
                    },
                    onDelete = { id ->
                        viewModel.deleteHistoryItem(id)
                    },
                    onClearAll = {
                        viewModel.clearHistory()
                    },
                    onClose = {
                        showHistory = false
                    }
                )
            }
        }
    }
}

@Composable
fun CalculatorButton(
    label: String,
    code: String,
    onSelection: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Determine visual colors
    val isAction = label == "AC" || label == "C" || code == "backspace" || label == "%"
    val isOperator = label == "÷" || label == "×" || label == "-" || label == "+"
    val isEqual = label == "="

    val backgroundColor = when {
        isEqual -> GreenPrimary
        isOperator -> KeypadGrey
        isAction -> KeypadGrey
        else -> DarkSurfaceVariant
    }

    val contentColor = when {
        isEqual -> Color.Black
        isOperator -> TextAccentGreen
        isAction -> TextAccentGreen
        else -> TextPrimary
    }

    Box(
        modifier = modifier
            .padding(6.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable { onSelection(label) }
            .testTag("btn_${code}"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = if (label.length > 2) 18.sp else 24.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif
        )
    }
}

// Ensure symmetrical rounded aspect ratio on buttons
@Composable
fun Modifier.aspectRatioSafe(): Modifier {
    return this.height(68.dp) // Generous sizing & optimal spacing for responsive displays
}

@Composable
fun HistoryPanel(
    historyList: List<CalculationHistory>,
    onSelect: (CalculationHistory) -> Unit,
    onDelete: (Int) -> Unit,
    onClearAll: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    Surface(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        color = DarkBackground.copy(alpha = 0.98f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .statusBarsPadding()
        ) {
            // Drag handle / bar header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onClose() },
                    modifier = Modifier.testTag("history_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Close history",
                        tint = TextAccentGreen,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = "History",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = {
                        if (historyList.isNotEmpty()) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onClearAll()
                        }
                    },
                    enabled = historyList.isNotEmpty(),
                    modifier = Modifier.testTag("history_clear_all_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear all history",
                        tint = if (historyList.isNotEmpty()) Color(0xFFE57373) else TextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (historyList.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = null,
                        tint = TextSecondary.copy(alpha = 0.3f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No history yet",
                        color = TextSecondary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Perform calculation computations to see logs here.",
                        color = TextSecondary.copy(alpha = 0.6f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(historyList, key = { it.id }) { item ->
                        HistoryCard(
                            item = item,
                            onSelect = onSelect,
                            onDelete = onDelete
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(
                    containerColor = KeypadGrey,
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("history_back_to_calc_btn")
            ) {
                Text(
                    text = "Back to Calculator",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryCard(
    item: CalculationHistory,
    onSelect: (CalculationHistory) -> Unit,
    onDelete: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onSelect(item) }
            )
            .testTag("history_item_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.expression,
                    color = TextSecondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "= ${item.result}",
                    color = TextAccentGreen,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = { onDelete(item.id) },
                modifier = Modifier.testTag("delete_item_btn_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete record",
                    tint = TextSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
