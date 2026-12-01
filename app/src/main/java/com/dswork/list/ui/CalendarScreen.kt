package com.dswork.list.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dswork.list.R
import com.dswork.list.data.Todo
import com.dswork.list.data.TodoStore
import com.dswork.list.data.weekdayCn
import com.dswork.list.ui.theme.LocalListPalette
import java.time.LocalDate
import java.time.YearMonth

/**
 * 日历：按月浏览，点任意日期查看/添加/编辑那天的计划。
 * 日历卡片入口在首页顶部卡片行最右侧。
 */
@Composable
fun CalendarScreen(store: TodoStore, onBack: () -> Unit) {
    val palette = LocalListPalette.current
    val today = LocalDate.now()
    var month by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedEpochDay by remember { mutableStateOf(today.toEpochDay()) }
    val selected = LocalDate.ofEpochDay(selectedEpochDay)

    var editorOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Todo?>(null) }

    val datesWithTodos = store.items.map { it.date }.toSet()

    fun shiftMonth(delta: Long) {
        val next = month.plusMonths(delta)
        month = next
        if (YearMonth.from(selected) != next) {
            selectedEpochDay = next.atDay(1).toEpochDay()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = "返回",
                tint = palette.textPrimary,
                modifier = Modifier
                    .size(24.dp)
                    .clickable(onClick = onBack),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "日历",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary,
            )
            Spacer(Modifier.weight(1f))
            if (month != YearMonth.from(today)) {
                Text(
                    text = "回今天",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            month = YearMonth.from(today)
                            selectedEpochDay = today.toEpochDay()
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { shiftMonth(-1) }) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_left),
                    contentDescription = "上个月",
                    tint = palette.textPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = "${month.year} 年 ${month.monthValue} 月",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary,
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { shiftMonth(1) }) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = "下个月",
                    tint = palette.textPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        WeekdayHeader()
        MonthGrid(
            month = month,
            today = today,
            selected = selected,
            datesWithTodos = datesWithTodos,
            onSelect = { selectedEpochDay = it.toEpochDay() },
        )

        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(1.dp)
                .background(palette.border),
        )
        Spacer(Modifier.height(14.dp))

        val dayTodos = store.itemsFor(selected)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${selected.monthValue} 月 ${selected.dayOfMonth} 日 · ${selected.weekdayCn()}",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary,
            )
            if (selected == today) {
                Spacer(Modifier.width(8.dp))
                Surface(shape = CircleShape, color = palette.accent.copy(alpha = 0.13f)) {
                    Text(
                        text = "今天",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.accent,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Surface(
                onClick = {
                    editing = null
                    editorOpen = true
                },
                shape = CircleShape,
                color = palette.accent,
                modifier = Modifier.size(38.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_plus),
                        contentDescription = "添加计划",
                        tint = palette.card,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        if (dayTodos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "这天还没有安排，点右上角 + 添加",
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(vertical = 40.dp),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(dayTodos, key = { it.id }) { todo ->
                    TodoRow(
                        todo = todo,
                        onToggle = { store.toggle(todo.id) },
                        onClick = {
                            editing = todo
                            editorOpen = true
                        },
                    )
                }
            }
        }
    }

    if (editorOpen) {
        TodoEditorDialog(
            editing = editing,
            date = selected,
            onDismiss = { editorOpen = false },
            onSave = { title, minutes ->
                val current = editing
                if (current == null) {
                    store.add(selected, minutes, title)
                } else {
                    store.update(current.copy(title = title, minutes = minutes))
                }
                editorOpen = false
            },
            onDelete = editing?.let { todo ->
                {
                    store.delete(todo.id)
                    editorOpen = false
                }
            },
        )
    }
}

@Composable
private fun WeekdayHeader() {
    val palette = LocalListPalette.current
    val labels = listOf("一", "二", "三", "四", "五", "六", "日")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        labels.forEach { label ->
            Text(
                text = label,
                fontSize = 11.sp,
                color = palette.textSecondary,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    today: LocalDate,
    selected: LocalDate,
    datesWithTodos: Set<LocalDate>,
    onSelect: (LocalDate) -> Unit,
) {
    val firstOffset = month.atDay(1).dayOfWeek.value - 1
    val daysInMonth = month.lengthOfMonth()
    val rowCount = (firstOffset + daysInMonth + 6) / 7

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
        for (row in 0 until rowCount) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (col in 0 until 7) {
                    val index = row * 7 + col
                    val dayNumber = index - firstOffset + 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (dayNumber in 1..daysInMonth) {
                            val date = month.atDay(dayNumber)
                            DateCell(
                                date = date,
                                today = today,
                                selected = selected,
                                hasTodos = date in datesWithTodos,
                                onClick = { onSelect(date) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateCell(
    date: LocalDate,
    today: LocalDate,
    selected: LocalDate,
    hasTodos: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalListPalette.current
    val isToday = date == today
    val isSelected = date == selected

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(3.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (isSelected) palette.accent else Color.Transparent)
                .then(
                    if (isToday && !isSelected) {
                        Modifier.border(1.dp, palette.accent, CircleShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "${date.dayOfMonth}",
                fontSize = 14.sp,
                fontWeight = if (isToday || isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) palette.card else palette.textPrimary,
            )
        }
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(4.dp)
                .clip(CircleShape)
                .background(
                    if (hasTodos && !isSelected) palette.accent else Color.Transparent
                ),
        )
    }
}
