package com.abdulbosit.personalhub

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

private const val CS_LESSONS_URL =
    "https://raw.githubusercontent.com/abdulbositerkinboyev262-ui/PersonalHub/main/Cs_lessons.json"

private const val CS_PREFS = "personalhub_cs_study"
private const val KEY_COMPLETED = "completed_lesson_ids"
private const val CACHE_FILE_NAME = "cs_remote_lessons.json"

private data class CsLesson(
    val id: String,
    val category: String,
    val title: String,
    val readTime: String,
    val summary: String,
    val theory: String,
    val exampleCode: String,
    val quizQuestion: String,
    val quizOptions: List<String>,
    val correctOptionIndex: Int,
    val accent: Color
)

private val offlineCsLessons = listOf(
    CsLesson(
        id = "logic_vars",
        category = "Dasturlash",
        title = "O‘zgaruvchilar va ma’lumot turlari",
        readTime = "4 daq",
        summary = "val vs var, Int, String, Boolean va null xavfsizligi",
        theory = "Dastur ma’lumotni xotirada saqlashi uchun o‘zgaruvchidan foydalanadi. Kotlin’da:\n\n" +
            "• val — o‘zgarmas (bir marta qiymat beriladi).\n" +
            "• var — o‘zgaruvchan (keyinchalik o‘zgartirish mumkin).\n" +
            "• String? — bo‘sh (null) bo‘lishi mumkin bo‘lgan tur.",
        exampleCode = "val name: String = \"Abdulbosit\"\nvar score: Int = 0\nscore += 10\nval note: String? = null",
        quizQuestion = "Qiymati keyinchalik o‘zgarmaydigan o‘zgaruvchi qaysi?",
        quizOptions = listOf("var", "val", "fun", "class"),
        correctOptionIndex = 1,
        accent = Color(0xFF3949AB)
    ),
    CsLesson(
        id = "logic_loops",
        category = "Dasturlash",
        title = "Shartlar, sikllar va funksiyalar",
        readTime = "5 daq",
        summary = "if/when, for/while va kodni qayta ishlatish",
        theory = "Dastur qaror qabul qilishi uchun if yoki when ishlatiladi. Takrorlash uchun for yoki while sikllari kerak.",
        exampleCode = "fun isPassed(ball: Int): Boolean = ball >= 60",
        quizQuestion = "Kotlinda ko‘p variantli tekshiruv uchun qaysi qulay?",
        quizOptions = listOf("when", "val", "import", "package"),
        correctOptionIndex = 0,
        accent = Color(0xFF3949AB)
    ),
    CsLesson(
        id = "algo_bigo",
        category = "Algoritmlar",
        title = "Big-O murakkabligi nima?",
        readTime = "5 daq",
        summary = "O(1), O(log n), O(n), O(n²)",
        theory = "Algoritmning ma’lumot ko‘payganda qanchalik sekinlashishini ko‘rsatadi. O(1) — eng tez, O(n²) — sekinroq.",
        exampleCode = "val first = items[0] // O(1)",
        quizQuestion = "Saralangan ro‘yxatda eng tez qidirish qaysi?",
        quizOptions = listOf("O(n²)", "O(n)", "O(log n)", "O(n log n)"),
        correctOptionIndex = 2,
        accent = Color(0xFF00897B)
    ),
    CsLesson(
        id = "algo_ds",
        category = "Algoritmlar",
        title = "Stek, Navbat va HashMap",
        readTime = "5 daq",
        summary = "LIFO, FIFO va kalit-qiymat",
        theory = "Stek — oxirgi kirgan birinchi chiqadi. Navbat — birinchi kirgan birinchi chiqadi. Map — kalit bo‘yicha tez topish.",
        exampleCode = "val capitals = mapOf(\"UZ\" to \"Toshkent\", \"MY\" to \"Kuala Lumpur\")",
        quizQuestion = "Oxirgi kirgan birinchi chiqadigan tuzilma qaysi?",
        quizOptions = listOf("Queue", "Stack", "Array", "SQL"),
        correctOptionIndex = 1,
        accent = Color(0xFF00897B)
    ),
    CsLesson(
        id = "arch_binary",
        category = "Kompyuter",
        title = "Ikkilik sanoq sistemasi",
        readTime = "4 daq",
        summary = "0 va 1, bit, bayt",
        theory = "Kompyuter 0 va 1 ni tushunadi. 8 bit = 1 bayt.",
        exampleCode = "5 -> 101\n8 -> 1000",
        quizQuestion = "1 bayt necha bit?",
        quizOptions = listOf("4 bit", "8 bit", "16 bit", "1024 bit"),
        correctOptionIndex = 1,
        accent = Color(0xFFD84315)
    ),
    CsLesson(
        id = "arch_ram_cpu",
        category = "Kompyuter",
        title = "CPU, RAM va SSD farqi",
        readTime = "4 daq",
        summary = "Protsessor, tezkor va doimiy xotira",
        theory = "CPU — hisoblaydi. RAM — vaqtincha saqlaydi. SSD — doimiy saqlaydi.",
        exampleCode = "CPU = Oshpaz\nRAM = Stol\nSSD = Ombor",
        quizQuestion = "Qurilma o‘chsa qaysi xotira tozalanadi?",
        quizOptions = listOf("SSD", "RAM", "Flash", "HDD"),
        correctOptionIndex = 1,
        accent = Color(0xFFD84315)
    ),
    CsLesson(
        id = "net_http",
        category = "Tarmoq & SQL",
        title = "HTTP, API va JSON",
        readTime = "5 daq",
        summary = "Ilova va server aloqasi",
        theory = "So‘rov HTTP/HTTPS orqali yuboriladi, javob ko‘pincha JSON ko‘rinishida keladi.",
        exampleCode = "{ \"status\": 200, \"ok\": true }",
        quizQuestion = "200 kodi nimani bildiradi?",
        quizOptions = listOf("Topilmadi", "Muvaffaqiyatli", "Xato", "Uzilgan"),
        correctOptionIndex = 1,
        accent = Color(0xFF0277BD)
    ),
    CsLesson(
        id = "net_sql",
        category = "Tarmoq & SQL",
        title = "SQL asoslari",
        readTime = "5 daq",
        summary = "SELECT, WHERE, INSERT",
        theory = "Jadvaldagi ma’lumotlar bilan ishlash tili.",
        exampleCode = "SELECT * FROM lessons WHERE id = 'git_basics';",
        quizQuestion = "Shart bo‘yicha filtrlash qaysi?",
        quizOptions = listOf("INSERT", "SELECT", "WHERE", "DROP"),
        correctOptionIndex = 2,
        accent = Color(0xFF0277BD)
    )
)

private fun categoryAccent(category: String): Color = when (category) {
    "Dasturlash" -> Color(0xFF3949AB)
    "Algoritmlar" -> Color(0xFF00897B)
    "Kompyuter" -> Color(0xFFD84315)
    "Tarmoq & SQL" -> Color(0xFF0277BD)
    else -> Color(0xFF5E35B1)
}

private fun parseLessonsJson(jsonText: String): List<CsLesson> {
    val array = JSONArray(jsonText)
    val result = mutableListOf<CsLesson>()
    for (i in 0 until array.length()) {
        val obj = array.getJSONObject(i)
        val optionsArr = obj.getJSONArray("quizOptions")
        val options = mutableListOf<String>()
        for (j in 0 until optionsArr.length()) {
            options.add(optionsArr.getString(j))
        }
        val cat = obj.optString("category", "Dasturlash")
        result.add(
            CsLesson(
                id = obj.getString("id"),
                category = cat,
                title = obj.getString("title"),
                readTime = obj.optString("readTime", "4 daq"),
                summary = obj.optString("summary", ""),
                theory = obj.getString("theory"),
                exampleCode = obj.optString("exampleCode", ""),
                quizQuestion = obj.getString("quizQuestion"),
                quizOptions = options,
                correctOptionIndex = obj.optInt("correctOptionIndex", 0),
                accent = categoryAccent(cat)
            )
        )
    }
    return result
}

private fun loadCachedRemoteLessons(context: Context): List<CsLesson> =
    try {
        val file = File(context.filesDir, CACHE_FILE_NAME)
        if (!file.exists()) emptyList() else parseLessonsJson(file.readText())
    } catch (_: Exception) {
        emptyList()
    }

private suspend fun fetchAndCacheRemoteLessons(context: Context): Result<List<CsLesson>> =
    withContext(Dispatchers.IO) {
        try {
            val conn = (URL(CS_LESSONS_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 7000
                requestMethod = "GET"
            }
            if (conn.responseCode !in 200..299) {
                return@withContext Result.failure(Exception("HTTP ${conn.responseCode}"))
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val parsed = parseLessonsJson(body)
            File(context.filesDir, CACHE_FILE_NAME).writeText(body)
            Result.success(parsed)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

private fun mergeLessons(base: List<CsLesson>, remote: List<CsLesson>): List<CsLesson> {
    val map = LinkedHashMap<String, CsLesson>()
    base.forEach { map[it.id] = it }
    remote.forEach { map[it.id] = it }
    return map.values.toList()
}

private fun loadCompletedIds(context: Context): Set<String> {
    val prefs = context.getSharedPreferences(CS_PREFS, Context.MODE_PRIVATE)
    return prefs.getStringSet(KEY_COMPLETED, emptySet())?.toSet() ?: emptySet()
}

private fun saveCompletedIds(context: Context, ids: Set<String>) {
    context.getSharedPreferences(CS_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putStringSet(KEY_COMPLETED, ids)
        .apply()
}

@Composable
fun CsStudyScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var completedIds by remember { mutableStateOf(loadCompletedIds(context)) }
    var remoteLessons by remember { mutableStateOf(loadCachedRemoteLessons(context)) }
    var selectedCategory by remember { mutableStateOf("Hammasi") }
    var activeLesson by remember { mutableStateOf<CsLesson?>(null) }
    var isSyncing by remember { mutableStateOf(false) }
    var syncStatus by remember { mutableStateOf<String?>(null) }

    val allLessons = remember(remoteLessons) { mergeLessons(offlineCsLessons, remoteLessons) }

    val lesson = activeLesson
    if (lesson != null) {
        CsLessonDetailView(
            lesson = lesson,
            isCompleted = lesson.id in completedIds,
            onToggleComplete = {
                val updated = completedIds.toMutableSet()
                if (lesson.id in updated) updated.remove(lesson.id) else updated.add(lesson.id)
                completedIds = updated
                saveCompletedIds(context, updated)
            },
            onBack = { activeLesson = null }
        )
        return
    }

    val categories = remember(allLessons) {
        listOf("Hammasi") + allLessons.map { it.category }.distinct()
    }
    val filteredLessons = if (selectedCategory == "Hammasi") {
        allLessons
    } else {
        allLessons.filter { it.category == selectedCategory }
    }
    val progress = if (allLessons.isEmpty()) 0f else completedIds.size.toFloat() / allLessons.size.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF1A237E), Color(0xFF00695C))
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "CS Darslik",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        TextButton(
                            onClick = {
                                if (!isSyncing) {
                                    isSyncing = true
                                    syncStatus = "Yuklanmoqda..."
                                    scope.launch {
                                        val res = fetchAndCacheRemoteLessons(context)
                                        isSyncing = false
                                        res.onSuccess { list ->
                                            remoteLessons = list
                                            syncStatus = "Yangilandi: ${list.size} ta online dars"
                                        }.onFailure {
                                            syncStatus = "Offline rejimda qolindi"
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Yangilash")
                        }
                    }

                    Text(
                        text = "${completedIds.size} / ${allLessons.size} dars tugatildi",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = Color(0xFF80CBC4),
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                    if (syncStatus != null) {
                        Text(
                            text = syncStatus ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        items(filteredLessons, key = { it.id }) { item ->
            val done = item.id in completedIds
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { activeLesson = item },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (done) Color(0xFF2E7D32) else item.accent,
                        modifier = Modifier.size(26.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = item.accent.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = item.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = item.accent,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = item.readTime,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = item.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CsLessonDetailView(
    lesson: CsLesson,
    isCompleted: Boolean,
    onToggleComplete: () -> Unit,
    onBack: () -> Unit
) {
    var selectedAnswer by remember(lesson.id) { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text("Darslar ro‘yxatiga")
        }

        Text(
            text = lesson.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Text(
                text = lesson.theory,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Code,
                        contentDescription = null,
                        tint = Color(0xFF80CBC4),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Misol",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF80CBC4),
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = lesson.exampleCode,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFF1F5F9)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Tekshiruv savoli",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = lesson.accent
                )
                Text(
                    text = lesson.quizQuestion,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                lesson.quizOptions.forEachIndexed { index, option ->
                    val isSelected = selectedAnswer == index
                    val isCorrect = index == lesson.correctOptionIndex
                    val bgColor = when {
                        selectedAnswer == null -> MaterialTheme.colorScheme.surface
                        isSelected && isCorrect -> Color(0xFF2E7D32).copy(alpha = 0.18f)
                        isSelected && !isCorrect -> Color(0xFFC62828).copy(alpha = 0.18f)
                        isCorrect -> Color(0xFF2E7D32).copy(alpha = 0.12f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedAnswer = index },
                        color = bgColor,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                if (selectedAnswer != null) {
                    val right = selectedAnswer == lesson.correctOptionIndex
                    Text(
                        text = if (right) "To‘g‘ri javob!" else "Xato — to‘g‘ri javob yashil bilan belgilandi.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (right) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                }
            }
        }

        Button(
            onClick = onToggleComplete,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isCompleted) Color(0xFF2E7D32) else lesson.accent
            )
        ) {
            Text(if (isCompleted) "O‘qib tugatilgan ✓" else "Tugatildi deb belgilash")
        }
    }
}
