package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MonthlyCalculationResult
import com.example.model.SalaryCalculator
import com.example.ui.theme.ShiftPayThemeDefaults
import com.example.ui.theme.TabularNumberStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SummaryBottomBar(
    summary: MonthlyCalculationResult,
    modifier: Modifier = Modifier,
) {
    val ext = ShiftPayThemeDefaults.colors
    val imeVisible = WindowInsets.isImeVisible

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .testTag("summary_bottom_bar"),
        color = ext.summaryBarBg,
        contentColor = ext.summaryBarFg,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        shadowElevation = 10.dp,
    ) {
        AnimatedContent(
            targetState = imeVisible,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "summary_ime_compact",
        ) { compact ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        horizontal = 16.dp,
                        vertical = if (compact) 8.dp else 12.dp,
                    ),
            ) {
                if (compact) {
                    // Sleek single-line summary while keyboard is open
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "P ${summary.presentDays} · A ${summary.absentDays} · OT ${SalaryCalculator.formatHours(summary.totalOvertimeHours)}h",
                            style = MaterialTheme.typography.labelLarge.merge(TabularNumberStyle),
                            color = ext.summaryBarMuted,
                        )
                        Text(
                            text = SalaryCalculator.formatMoney(summary.totalSalary),
                            style = MaterialTheme.typography.titleLarge.merge(TabularNumberStyle).copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = ext.summaryBarFg,
                        )
                    }
                } else {
                    // Full 2-tier fixed ledger summary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.summary_total_salary).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 0.8.sp,
                                ),
                                color = ext.summaryBarMuted,
                            )
                            val formulaParts = buildString {
                                append(SalaryCalculator.formatMoney(summary.monthlySalary))
                                if (summary.totalDeduction > 0.0) {
                                    append(" − ${SalaryCalculator.formatMoney(summary.totalDeduction)}")
                                }
                                if (summary.overtimePay > 0.0) {
                                    append(" + ${SalaryCalculator.formatMoney(summary.overtimePay)}")
                                }
                            }
                            Text(
                                text = formulaParts,
                                style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle),
                                color = ext.summaryBarMuted.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = SalaryCalculator.formatMoney(summary.totalSalary),
                            style = MaterialTheme.typography.headlineMedium.merge(TabularNumberStyle).copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                            ),
                            color = ext.summaryBarFg,
                            maxLines = 1,
                            modifier = Modifier.testTag("summary_total_salary"),
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = ext.summaryBarFg.copy(alpha = 0.14f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        SummaryMetricCell(
                            label = stringResource(R.string.summary_present),
                            value = "${summary.presentDays}",
                            valueColor = ext.summaryBarFg,
                            mutedColor = ext.summaryBarMuted,
                            testTag = "summary_present_days",
                            modifier = Modifier.weight(1f),
                        )
                        SummaryMetricCell(
                            label = stringResource(R.string.summary_absent),
                            value = "${summary.absentDays}",
                            valueColor = if (summary.absentDays > 0) Color(0xFFFFB4AB) else ext.summaryBarFg,
                            mutedColor = ext.summaryBarMuted,
                            testTag = "summary_absent_days",
                            modifier = Modifier.weight(1f),
                        )
                        SummaryMetricCell(
                            label = stringResource(R.string.summary_ot_hours),
                            value = "${SalaryCalculator.formatHours(summary.totalOvertimeHours)}h",
                            valueColor = if (summary.totalOvertimeHours > 0.0) Color(0xFFFCD34D) else ext.summaryBarFg,
                            mutedColor = ext.summaryBarMuted,
                            testTag = "summary_ot_hours",
                            modifier = Modifier.weight(1f),
                        )
                        SummaryMetricCell(
                            label = stringResource(R.string.summary_ot_pay),
                            value = SalaryCalculator.formatMoney(summary.overtimePay),
                            valueColor = if (summary.overtimePay > 0.0) Color(0xFFFCD34D) else ext.summaryBarFg,
                            mutedColor = ext.summaryBarMuted,
                            testTag = "summary_ot_pay",
                            alignment = Alignment.End,
                            modifier = Modifier.weight(1.35f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricCell(
    label: String,
    value: String,
    valueColor: Color,
    mutedColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    alignment: Alignment.Horizontal = Alignment.Start,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = mutedColor,
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.merge(TabularNumberStyle).copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag(testTag),
        )
    }
}
