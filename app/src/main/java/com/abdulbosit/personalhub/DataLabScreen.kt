package com.abdulbosit.personalhub

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class ExpenseEntry(
    val title: String,
    val amount: Long
)

private data class DataLesson(
    val title: String,
    val explanation: String,
    val example: String
)

private data class DataQuiz(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val tip: String
)

private data class BudgetSummary(
    val count: Int,
    val total: Long,
    val average: Long,
    val median: Long,
    val max: Long,
    val min: Long,
    val grouped: List<Pair<String, Long>>,
    val outliers: List<ExpenseEntry>
)

private fun loadBudgetSummary(context: Context): BudgetSummary {
    val raw = context.getSharedPreferences("personalhub_budget", Context.MODE_PRIVATE)
        .getString("expenses_list", "") ?: ""
    if (raw.isBlank()) return BudgetSummary(0, 0, 0, 0, 0, 0, emptyList(), emptyList())

    val entries = raw.split("\u001E").mapNotNull { row ->
        val parts = row.split("\u001F")
        val amount = parts.getOrNull(1)?.toLongOrNull() ?: return@mapNotNull null
        val title = parts.getOrNull(0)?.trim().orEmpty().ifBlank { "Boshqa" }
        ExpenseEntry(title = title, amount = amount)
    }
    if (entries.isEmpty()) return BudgetSummary(0, 0, 0, 0, 0, 0, emptyList(), emptyList())

    val amounts = entries.map { it.amount }
    val total = amounts.sum()
    val sorted = amounts.sorted()
    val median = if (sorted.size % 2 == 1) {
        sorted[sorted.size / 2]
    } else {
        (sorted[sorted.size / 2 - 1] + sorted[sorted.size / 2]) / 2
    }
    val grouped = entries
        .groupBy { it.title }
        .mapValues { (_, list) -> list.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }
    val threshold = if (median > 0L) median * 2 else Long.MAX_VALUE
    val outliers = entries.filter { it.amount >= threshold }.sortedByDescending { it.amount }

    return BudgetSummary(
        count = entries.size,
        total = total,
        average = total / entries.size,
        median = median,
        max = sorted.last(),
        min = sorted.first(),
        grouped = grouped,
        outliers = outliers
    )
}

@Composable
fun DataLabScreen() {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }

    val lessons = remember {
        listOf(
            DataLesson(
                title = "O‘rtacha (Mean)",
                explanation = "Barcha sonlar yig‘indisini ularning soniga bo‘lish orqali topiladi.",
                example = "10, 20, 30 -> (10+20+30)/3 = 20"
            ),
            DataLesson(
                title = "Mediana (Median)",
                explanation = "Sonlar o‘sish tartibida terilganda eng o‘rtadagi qiymat. Outlier’ga chidamli.",
                example = "10, 12, 100 -> mediana = 12"
            ),
            DataLesson(
                title = "Outlier (Chetga chiqish)",
                explanation = "Qolgan ma’lumotlardan keskin katta yoki kichik qiymat.",
                example = "Kunlik sarf 50 ming, bir kun 2 mln -> outlier"
            ),
            DataLesson(
                title = "Pareto (80/20)",
                explanation = "Xarajatlarning katta qismini oz sonli asosiy kategoriyalar tashkil qiladi.",
                example = "Ovqat + yo‘l + ijara"
            ),
            DataLesson(
                title = "SQL: GROUP BY",
                explanation = "Bir xil qiymatlarni guruhlab, yig‘indi yoki o‘rtacha hisoblaydi.",
                example = "SELECT kategoriya, SUM(summa) FROM xarajatlar GROUP BY kategoriya;"
            )
        )
    }

    val quizzes = remember {
        listOf(
            DataQuiz(
                question = "10, 15, 20, 25, 1000 da qaysi ko‘rsatkich real o‘rtani yaxshiroq ko‘rsatadi?",
                options = listOf("O‘rtacha (Mean)", "Mediana (Median)", "Eng katta son"),
                correctIndex = 1,
                tip = "1000 outlier bo‘lgani uchun o‘rtachani buzadi."
            ),
            DataQuiz(
                question = "Qaysi SQL buyrug‘i kategoriya bo‘yicha guruhlaydi?",
                options = listOf("ORDER BY", "GROUP BY", "DELETE"),
                correctIndex = 1,
                tip = "GROUP BY bir xil qiymatlarni birlashtiradi."
            ),
            DataQuiz(
                question = "Faqat 100 000 dan katta xarajatlarni filtrlash uchun nima ishlatiladi?",
                options = listOf("WHERE", "JOIN", "INSERT"),
                correctIndex = 0,
                tip = "WHERE shart bo‘yicha qatorlarni saralaydi."
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Data Lab",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Byudjet tahlili • Ulush & Outlier • Darslar • Test",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                label = { Text("Tahlil") }
            )
            FilterChip(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                label = { Text("Darslar") }
            )
            FilterChip(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                label = { Text("Test") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            0 -> BudgetAnalysisTab(context)
            1 -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(lessons) { lesson ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(lesson.explanation, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Misol: ${lesson.example}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            else -> QuizTab(quizzes)
        }
    }
}

@Composable
private fun BudgetAnalysisTab(context: Context) {
    var summary by remember(context) { mutableStateOf<BudgetSummary?>(null) }

    LaunchedEffect(context) {
        summary = HubBackgroundTasks.runIo(context, ::loadBudgetSummary)
    }

    val data = summary
    if (data == null) {
        CircularProgressIndicator()
        return
    }

    if (data.count == 0) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Hozircha ma’lumot yo‘q", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Byudjet bo‘limiga xarajat qo‘shsangiz, shu yerda o‘rtacha, mediana, kategoriya ulushi va outlier’lar chiqadi.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard("Yozuvlar", "${data.count} ta", Modifier.weight(1f))
                MetricCard("Jami", "${data.total}", Modifier.weight(1f))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard("O‘rtacha", "${data.average}", Modifier.weight(1f))
                MetricCard("Mediana", "${data.median}", Modifier.weight(1f))
            }
        }
        item {
            MetricCard(
                "Eng katta / Eng kichik",
                "${data.max} / ${data.min}",
                Modifier.fillMaxWidth()
            )
        }
        item {
            Text(
                text = "Kategoriya ulushi (%)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(data.grouped) { (name, sum) ->
            val ratio = if (data.total > 0L) {
                (sum.toFloat() / data.total.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            val percent = (ratio * 100).toInt()
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(name, fontWeight = FontWeight.SemiBold)
                        Text("$sum ($percent%)")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = ratio,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        if (data.outliers.isNotEmpty()) {
            item {
                Text(
                    text = "Outlier (keskin katta xarajat)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            items(data.outliers) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.title, fontWeight = FontWeight.SemiBold)
                        Text("${item.amount}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun QuizTab(quizzes: List<DataQuiz>) {
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    val quiz = quizzes[index]

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Savol ${index + 1} / ${quizzes.size}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = quiz.question,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                quiz.options.forEachIndexed { i, option ->
                    if (selected == i) {
                        Button(
                            onClick = { selected = i },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(option)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { selected = i },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(option)
                        }
                    }
                }
                val chosen = selected
                if (chosen != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val ok = chosen == quiz.correctIndex
                    Text(
                        text = if (ok) "To‘g‘ri! ${quiz.tip}" else "Noto‘g‘ri. ${quiz.tip}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            selected = null
                            index = (index + 1) % quizzes.size
                        }
                    ) {
                        Text("Keyingi savol")
                    }
                }
            }
        }
    }
}
