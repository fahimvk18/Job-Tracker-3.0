package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.SalaryCalculator
import com.example.model.ShiftType
import com.example.ui.DayRowUi
import com.example.ui.WeekGroupUi
import com.example.ui.theme.ShiftPayThemeDefaults
import com.example.ui.theme.TabularNumberStyle

@Composable
fun WeekHeaderItem(
    weekGroup: WeekGroupUi,
    onSelectShift: (ShiftType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = ShiftPayThemeDefaults.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(
                        R.string.label_week_range,
                        weekGroup.weekIndex,
                        weekGroup.startDate.shortRowLabel,
                        weekGroup.endDate.shortRowLabel,
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val metaParts = buildList {
                    if (weekGroup.presentCount > 0) add("${weekGroup.presentCount}d")
                    if (weekGroup.overtimeTotal > 0.0) {
                        add("${SalaryCalculator.formatHours(weekGroup.overtimeTotal)}h OT")
                    }
                }
                if (metaParts.isNotEmpty()) {
                    Text(
                        text = metaParts.joinToString(" · "),
                        style = MaterialTheme.typography.labelMedium.merge(TabularNumberStyle),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // 3-state Shift selector: empty (Unset), Day, Night — each with 48dp min touch target
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_shift),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f),
                    modifier = Modifier.padding(end = 2.dp),
                )
                ShiftChip(
                    label = stringResource(R.string.shift_none),
                    selected = weekGroup.shift == ShiftType.NONE,
                    selectedBg = MaterialTheme.colorScheme.surface,
                    selectedFg = MaterialTheme.colorScheme.onSurface,
                    icon = null,
                    onClick = { onSelectShift(ShiftType.NONE) },
                    testTag = "shift_none_w${weekGroup.weekIndex}",
                    modifier = Modifier.weight(1f),
                )
                ShiftChip(
                    label = stringResource(R.string.shift_day),
                    selected = weekGroup.shift == ShiftType.DAY,
                    selectedBg = ext.dayShiftBg,
                    selectedFg = ext.dayShiftFg,
                    icon = Icons.Rounded.WbSunny,
                    onClick = { onSelectShift(ShiftType.DAY) },
                    testTag = "shift_day_w${weekGroup.weekIndex}",
                    modifier = Modifier.weight(1f),
                )
                ShiftChip(
                    label = stringResource(R.string.shift_night),
                    selected = weekGroup.shift == ShiftType.NIGHT,
                    selectedBg = ext.nightShiftBg,
                    selectedFg = ext.nightShiftFg,
                    icon = Icons.Rounded.NightsStay,
                    onClick = { onSelectShift(ShiftType.NIGHT) },
                    testTag = "shift_night_w${weekGroup.weekIndex}",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ShiftChip(
    label: String,
    selected: Boolean,
    selectedBg: androidx.compose.ui.graphics.Color,
    selectedFg: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) selectedBg else MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun DailyRowItem(
    row: DayRowUi,
    onTogglePresent: (Boolean) -> Unit,
    onOvertimeChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = ShiftPayThemeDefaults.colors

    val containerColor = when {
        row.isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        row.isHoliday -> ext.holidayRowBg
        row.isAbsent -> ext.absentRowBg.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderStroke = when {
        row.isToday -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        row.isAbsent -> BorderStroke(1.dp, ext.absentAccent.copy(alpha = 0.35f))
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f))
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = borderStroke,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(start = 2.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Attendance checkbox — keeps full 48dp minimum target
            Checkbox(
                checked = row.isPresent,
                onCheckedChange = onTogglePresent,
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    checkmarkColor = MaterialTheme.colorScheme.onPrimary,
                    uncheckedColor = if (row.isAbsent) {
                        ext.absentAccent
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                ),
                modifier = Modifier.testTag("day_check_${row.date.isoString}"),
            )

            // Date and Day label (e.g. "01 Fri") + compact status badge
            Column(
                modifier = Modifier
                    .width(74.dp)
                    .clickable { onTogglePresent(!row.isPresent) }
                    .padding(vertical = 4.dp),
            ) {
                Text(
                    text = row.date.shortRowLabel,
                    style = MaterialTheme.typography.titleSmall.merge(TabularNumberStyle).copy(
                        fontWeight = if (row.isToday || row.isPresent) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 14.sp,
                    ),
                    color = when {
                        row.isToday -> MaterialTheme.colorScheme.primary
                        row.isAbsent -> ext.absentAccent
                        row.isHoliday -> MaterialTheme.colorScheme.onSurfaceVariant
                        row.isFuture -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                )
                when {
                    row.isToday -> StatusMiniBadge(
                        text = stringResource(R.string.badge_today),
                        bg = MaterialTheme.colorScheme.primary,
                        fg = MaterialTheme.colorScheme.onPrimary,
                    )
                    row.isHoliday -> StatusMiniBadge(
                        text = stringResource(R.string.badge_holiday),
                        bg = MaterialTheme.colorScheme.outlineVariant,
                        fg = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    row.isAbsent -> StatusMiniBadge(
                        text = stringResource(R.string.status_absent),
                        bg = MaterialTheme.colorScheme.errorContainer,
                        fg = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Overtime hours decimal input (compact, crisp pill box)
            BasicTextField(
                value = row.overtimeText,
                onValueChange = onOvertimeChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.merge(TabularNumberStyle).copy(
                    color = if (row.overtimeValue > 0.0) {
                        ext.overtimeAccent
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textAlign = TextAlign.Center,
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .width(64.dp)
                    .height(40.dp)
                    .testTag("day_ot_${row.date.isoString}"),
                decorationBox = { innerTextField ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (row.overtimeValue > 0.0) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (row.overtimeValue > 0.0) {
                                ext.overtimeAccent.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 6.dp),
                        ) {
                            if (row.overtimeText.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.label_ot_hours),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    maxLines = 1,
                                )
                            }
                            innerTextField()
                        }
                    }
                },
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Short note input
            BasicTextField(
                value = row.note,
                onValueChange = onNoteChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .testTag("day_note_${row.date.isoString}"),
                decorationBox = { innerTextField ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    ) {
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        ) {
                            if (row.note.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.placeholder_note),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                    maxLines = 1,
                                )
                            }
                            innerTextField()
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun StatusMiniBadge(
    text: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
) {
    Surface(
        shape = RoundedCornerShape(5.dp),
        color = bg,
        modifier = Modifier.padding(top = 2.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.3.sp),
            color = fg,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
            maxLines = 1,
        )
    }
}
