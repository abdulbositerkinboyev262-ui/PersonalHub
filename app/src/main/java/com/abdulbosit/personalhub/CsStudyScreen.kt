package com.abdulbosit.personalhub

import android.content.Context
import android.speech.tts.TextToSpeech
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import java.util.Locale

private const val CS_LESSONS_URL =
    "https://raw.githubusercontent.com/abdulbositerkinboyev262-ui/PersonalHub/main/Cs_lessons.json"

private const val CS_PREFS = "personalhub_cs_study"
private const val KEY_COMPLETED = "completed_lesson_ids"
private const val KEY_BOOKMARKS = "bookmarked_lesson_ids"
private const val KEY_MISTAKES = "mistake_lesson_ids"
private const val KEY_QUIZ_BONUS = "quiz_bonus_lesson_ids"
private const val KEY_LAST_READ = "last_read_lesson_id"
private const val KEY_STREAK_COUNT = "streak_count"
private const val KEY_LAST_STUDY_DAY = "last_study_day"
private const val CACHE_FILE_NAME = "cs_remote_lessons.json"

private data class CsLesson(
    val id: String,
    val category: String,
    val title: String,
    val readTime: String,
    val summary: String,
    val analogy: String,
    val eli5: String,
    val theory: String,
    val whyNote: String,
    val commonMistake: String,
    val vocabList: List<String>,
    val visualDiagram: String,
    val exampleCode: String,
    val quizQuestion: String,
    val quizOptions: List<String>,
    val correctOptionIndex: Int,
    val quizExplanation: String,
    val accent: Color
)

private val offlineCsLessons = listOf(
    CsLesson(
        id = "logic_vars",
        category = "Dasturlash",
        title = "O‘zgaruvchilar va ma’lumot turlari",
        readTime = "4 daq",
        summary = "val vs var, Int, String, Boolean va null xavfsizligi",
        analogy = "O‘zgaruvchi — bu ustiga yorliq yopishtirilgan quti. `val` qutining qopqog‘i yelimlangan (ichidagini almashtirib bo‘lmaydi), `var` esa oddiy quti (ichidagini xohlagancha almashtirish mumkin).",
        eli5 = "Dastur biror son yoki ismni eslab qolishi uchun ularga nom berib qo‘yadi. O‘zgarmas nom — `val`, o‘zgaruvchan nom — `var`.",
        theory = "Dastur ma’lumotni xotirada saqlashi uchun o‘zgaruvchidan foydalanadi. Kotlin’da:\n\n" +
            "• val — o‘zgarmas (bir marta qiymat beriladi).\n" +
            "• var — o‘zgaruvchan (keyinchalik o‘zgartirish mumkin).\n" +
            "• String? — bo‘sh (null) bo‘lishi mumkin bo‘lgan tur.",
        whyNote = "Kodda xato chiqmasligi uchun avval doim `val` ishlatish tavsiya etiladi. Qiymat rostdan ham o‘zgarishi kerak bo‘lsagina `var` ga o‘ting.",
        commonMistake = "Hamma narsani `var` qilib yozish. Natijada kodingizning boshqa joyida qiymat tasodifan o‘zgarib ketib, topish qiyin bo‘lgan xato chiqadi.",
        vocabList = listOf(
            "Variable [verieybl] — O‘zgaruvchi",
            "Value [velyu] — Qiymat",
            "Null [nal] — Bo‘sh / qiymat yo‘q"
        ),
        visualDiagram = "  [ val name ] ──► \"Abdulbosit\"  (qulflangan)\n  [ var score ] ─► 0 ──► 10     (o‘zgaruvchan)",
        exampleCode = "val name: String = \"Abdulbosit\"\nvar score: Int = 0\nscore += 10\nval note: String? = null",
        quizQuestion = "Qiymati keyinchalik o‘zgarmaydigan o‘zgaruvchi qaysi?",
        quizOptions = listOf("var", "val", "fun", "class"),
        correctOptionIndex = 1,
        quizExplanation = "Chunki `val` (value) faqat bir marta qiymat oladi va keyin o‘zgartirishga ruxsat bermaydi. `var` (variable) esa o‘zgaruvchan.",
        accent = Color(0xFF3949AB)
    ),
    CsLesson(
        id = "logic_loops",
        category = "Dasturlash",
        title = "Shartlar, sikllar va funksiyalar",
        readTime = "5 daq",
        summary = "if/when, for/while va kodni qayta ishlatish",
        analogy = "Shart (`if`) — svetoforga o‘xshaydi: yashil bo‘lsa yur, qizil bo‘lsa to‘xta. Sikl (`for`) esa — stadion atrofida 5 marta aylanib yugurish.",
        eli5 = "Dastur 'agar bunday bo‘lsa, shuni qil' deb qaror qiladi (`if/when`) va kerakli ishni o‘zi takrorlab beradi (`for/while`).",
        theory = "Dastur qaror qabul qilishi uchun `if` yoki `when` ishlatiladi. Bir xil ishni ko‘p marta bajarish uchun `for` yoki `while` sikllari kerak.",
        whyNote = "`when` ko‘plab `if / else if` yozishdan ko‘ra o‘qishga oson va xato qilish ehtimolini kamaytiradi.",
        commonMistake = "`while` siklida to‘xtash shartini unutib qo‘yish — dastur abadiy aylanib, telefonni qotirib qo‘yadi (Infinite loop).",
        vocabList = listOf(
            "Condition [kondishn] — Shart",
            "Loop [lup] — Sikl / takrorlash",
            "Function [fankshn] — Funksiya"
        ),
        visualDiagram = "  Kirish (ball)\n      │\n   [ >= 60 ? ]\n   ├─ Ha  ─► O‘tdi\n   └─ Yo‘q ─► Qayta urinish",
        exampleCode = "fun isPassed(ball: Int): Boolean = ball >= 60",
        quizQuestion = "Kotlinda ko‘p variantli tekshiruv uchun qaysi qulay?",
        quizOptions = listOf("when", "val", "import", "package"),
        correctOptionIndex = 0,
        quizExplanation = "`when` bir qiymatni bir nechta variant bilan toza va tushunarli solishtiradi. Qolganlari o‘zgaruvchi va fayl ulash uchun ishlatiladi.",
        accent = Color(0xFF3949AB)
    ),
    CsLesson(
        id = "algo_bigo",
        category = "Algoritmlar",
        title = "Big-O murakkabligi nima?",
        readTime = "5 daq",
        summary = "O(1), O(log n), O(n), O(n²)",
        analogy = "Qalin kitobdan bitta so‘z izlash: hammasini boshidan o‘qib chiqish = `O(n)`, o‘rtasidan ochib yarmidan qidirish = `O(log n)`, sahifa raqamini bilib birdan ochish = `O(1)`.",
        eli5 = "Big-O — bu dastur ma’lumot ko‘payganda qanchalik sekinlashishini ko‘rsatadigan baho.",
        theory = "Big-O — ma’lumot ko‘payganda algoritm qanchalik sekinlashishini o‘lchaydi. O(1) — eng tez, O(log n) — juda tez, O(n²) — katta ro‘yxatda sekin.",
        whyNote = "10 ta odamni qidirishda farq sezilmaydi, lekin 1 million foydalanuvchi bo‘lsa, noto‘g‘ri algoritm ilovani qotirib qo‘yadi.",
        commonMistake = "Big-O ni soniyalar bilan adashtirish. U vaqtni emas, ma’lumot o‘sganida qadamlar soni qanday o‘sishini o‘lchaydi.",
        vocabList = listOf(
            "Algorithm [algorizm] — Yechim rejasi",
            "Complexity [kompleksiti] — Murakkablik",
            "Search [sörch] — Qidirish"
        ),
        visualDiagram = "  Tez ◄──────────────────────────► Sekin\n  O(1)  │  O(log n)  │  O(n)  │  O(n²)",
        exampleCode = "val first = items[0] // O(1) - bir zumda",
        quizQuestion = "Saralangan ro‘yxatda eng tez qidirish qaysi?",
        quizOptions = listOf("O(n²)", "O(n)", "O(log n)", "O(n log n)"),
        correctOptionIndex = 2,
        quizExplanation = "Saralangan ro‘yxatda Binary Search ishlaydi: har qadamda ro‘yxat ikkiga bo‘linadi, shuning uchun tezligi O(log n) bo‘ladi.",
        accent = Color(0xFF00897B)
    ),
    CsLesson(
        id = "algo_ds",
        category = "Algoritmlar",
        title = "Stek, Navbat va HashMap",
        readTime = "5 daq",
        summary = "LIFO, FIFO va kalit-qiymat",
        analogy = "`Stack` — ustma-ust qo‘yilgan tarelkalar (eng ustidagini birinchi olasiz). `Queue` — do‘kondagi navbat (kim birinchi kelsa, o‘sha birinchi chiqadi).",
        eli5 = "Ma’lumotlarni saqlash usullari: oxirgi kelgan birinchi chiqsa `Stack`, birinchi kelgan birinchi chiqsa `Queue`.",
        theory = "Stek (Stack) — oxirgi kirgan birinchi chiqadi (LIFO). Navbat (Queue) — birinchi kirgan birinchi chiqadi (FIFO). Map — kalit bo‘yicha tez topish.",
        whyNote = "Telefoningizdagi 'Orqaga' (Back) tugmasi aynan Stack tamoyili bilan ishlaydi: oxirgi ochilgan oyna birinchi yopiladi.",
        commonMistake = "Stack (LIFO) va Queue (FIFO) ni aralashtirib yuborish. Yodda tutish oson: *Queue* inglizchada oddiy 'navbat' degani.",
        vocabList = listOf(
            "Stack [stek] — Ustma-ust to‘plam",
            "Queue [kyu] — Navbat",
            "Key [ki] — Kalit"
        ),
        visualDiagram = "  STACK (LIFO)        QUEUE (FIFO)\n   [C] ──► chiqadi    kirish ─► [C][B][A] ─► chiqadi\n   [B]\n   [A]",
        exampleCode = "val capitals = mapOf(\"UZ\" to \"Toshkent\", \"MY\" to \"Kuala Lumpur\")",
        quizQuestion = "Oxirgi kirgan birinchi chiqadigan tuzilma qaysi?",
        quizOptions = listOf("Queue", "Stack", "Array", "SQL"),
        correctOptionIndex = 1,
        quizExplanation = "Stack (Stek) idishlar ustuniga o‘xshaydi — eng ustiga qo‘yilgani (oxirgisi) birinchi olinadi.",
        accent = Color(0xFF00897B)
    ),
    CsLesson(
        id = "arch_binary",
        category = "Kompyuter",
        title = "Ikkilik sanoq sistemasi",
        readTime = "4 daq",
        summary = "0 va 1, bit, bayt",
        analogy = "Xonadagi chiroq o‘chirgichi: yo yonadi (1), yo o‘chadi (0). Kompyuter ichida shunday milliardlab mayda o‘chirgichlar bor.",
        eli5 = "Kompyuter odamlar kabi 0 dan 9 gacha emas, faqat 0 (tok yo‘q) va 1 (tok bor) bilan ishlaydi.",
        theory = "Kompyuter faqat 0 (tok yo‘q) va 1 (tok bor) ni tushunadi. Har bir 0 yoki 1 — bu 1 bit. 8 ta bit yig‘ilib 1 bayt bo‘ladi.",
        whyNote = "Rasmlar, videolar, matn va ilovalarning barchasi oxir-oqibat telefonda millionlab 0 va 1 lar ko‘rinishida saqlanadi.",
        commonMistake = "Internet tezligidagi `Mbps` (Megabit) va fayl hajmidagi `MB` (Megabayt) ni bir xil deb o‘ylash. 1 bayt = 8 bit!",
        vocabList = listOf(
            "Binary [bayneri] — Ikkilik",
            "Bit [bit] — Eng kichik birlik (0/1)",
            "Byte [bayt] — 8 ta bit"
        ),
        visualDiagram = "  8 bit = 1 bayt\n  [1][0][1][0][0][0][1][1]\n   │\n   └── har bir katak = 1 bit",
        exampleCode = "5 -> 101\n8 -> 1000\n1 KB = 1024 bayt",
        quizQuestion = "1 bayt necha bit?",
        quizOptions = listOf("4 bit", "8 bit", "16 bit", "1024 bit"),
        correctOptionIndex = 1,
        quizExplanation = "Standart bo‘yicha 1 bayt har doim 8 ta bitdan iborat (bitta oddiy harfni saqlashga yetadi).",
        accent = Color(0xFFD84315)
    ),
    CsLesson(
        id = "arch_ram_cpu",
        category = "Kompyuter",
        title = "CPU, RAM va SSD farqi",
        readTime = "4 daq",
        summary = "Protsessor, tezkor va doimiy xotira",
        analogy = "`CPU` — oshpaz (ishni bajaradi), `RAM` — oshpazning ish stoli (hozir kerakli narsalar turadi), `SSD` — katta ombor (hamma narsa uzoq saqlanadi).",
        eli5 = "CPU hisoblaydi, RAM ochiq ilovalarni vaqtincha ushlab turadi, SSD esa rasm va ilovalaringizni doimiy saqlaydi.",
        theory = "CPU — buyruqlarni hisoblaydi. RAM — ochiq ilovalarni vaqtincha saqlaydi. SSD — fayllarni doimiy saqlaydi.",
        whyNote = "RAM kam bo‘lsa ilovalar fonda yopilib qoladi; SSD to‘lib qolsa yangi video yoki ilova yuklab bo‘lmaydi.",
        commonMistake = "Telefon sekin ishlayotganda RAM (operativka) va SSD (umumiy xotira) ni chalkashtirish. Ikkalasi ikki xil vazifani bajaradi.",
        vocabList = listOf(
            "CPU [si-pi-yu] — Markaziy protsessor",
            "RAM [rem] — Tezkor xotira",
            "Storage [storij] — Doimiy xotira"
        ),
        visualDiagram = "  [ CPU: Oshpaz ] ◄──► [ RAM: Ish stoli ]\n                            ▲\n                            ▼\n                      [ SSD: Ombor ]",
        exampleCode = "CPU = Miya / Oshpaz\nRAM = Tezkor stol\nSSD = Doimiy ombor",
        quizQuestion = "Qurilma o‘chsa qaysi xotira tozalanadi?",
        quizOptions = listOf("SSD", "RAM", "Flash", "HDD"),
        correctOptionIndex = 1,
        quizExplanation = "RAM — vaqtinchalik tezkor xotira; u faqat elektr tok bor paytda ma’lumotni ushlab turadi.",
        accent = Color(0xFFD84315)
    ),
    CsLesson(
        id = "net_http",
        category = "Tarmoq & SQL",
        title = "HTTP, API va JSON",
        readTime = "5 daq",
        summary = "Ilova va server aloqasi",
        analogy = "`API` — restorandagi ofitsiant. Siz (ilova) buyurtma berasiz, ofitsiant (API) oshxonaga (serverga) olib boradi va taomni (JSON) olib keladi.",
        eli5 = "Ilovangiz internetdan ma’lumot olish uchun maxsus so‘rov yuboradi va server unga tushunarli matn (JSON) qaytaradi.",
        theory = "Ilova internetdan ma’lumot so‘raganda HTTP/HTTPS so‘rov yuboradi. Server esa ko‘pincha JSON formatida javob qaytaradi.",
        whyNote = "Xuddi sizning `PersonalHub` ilovangiz GitHub’dan `Cs_lessons.json` faylini yuklab olgani kabi!",
        commonMistake = "JSON faylda eng oxirgi elementdan keyin vergul qoldirib ketish — bitta ortiqcha vergul butun darslarni ochilmaydigan qilib qo‘yadi.",
        vocabList = listOf(
            "Request [rikvest] — So‘rov",
            "Response [rispons] — Javob",
            "Server [sörver] — Ma’lumot saqlovchi kompyuter"
        ),
        visualDiagram = "  [ PersonalHub ]\n     │ GET Cs_lessons.json\n     ▼\n  [ GitHub Server ]\n     │ 200 OK (JSON)\n     ▼\n  [ Ilovada darslar ]",
        exampleCode = "{ \"status\": 200, \"ok\": true }",
        quizQuestion = "200 kodi nimani bildiradi?",
        quizOptions = listOf("Topilmadi", "Muvaffaqiyatli", "Xato", "Uzilgan"),
        correctOptionIndex = 1,
        quizExplanation = "HTTP 200 OK — so‘rov muvaffaqiyatli bajarilganini va server javob qaytarganini bildiradi. (404 esa topilmadi degani).",
        accent = Color(0xFF0277BD)
    ),
    CsLesson(
        id = "net_sql",
        category = "Tarmoq & SQL",
        title = "SQL asoslari",
        readTime = "5 daq",
        summary = "SELECT, WHERE, INSERT",
        analogy = "Excel jadvalini tasavvur qiling. SQL — bu o‘sha jadvalga 'menga faqat 5 baho olgan o‘quvchilarni ko‘rsat' deb aytadigan til.",
        eli5 = "SQL — katta jadvallardan kerakli ma’lumotni bir soniyada topib, qo‘shib yoki o‘chirib beradigan buyruqlar tili.",
        theory = "SQL — jadvallar ko‘rinishidagi ma’lumotlar bazasidan kerakli qatorlarni topish, qo‘shish va o‘zgartirish tili.",
        whyNote = "Banklar, internet do‘konlar va deyarli barcha yirik ilovalar ma’lumotni SQL bazalarda saqlaydi.",
        commonMistake = "`DELETE` buyrug‘ini `WHERE` siz ishlatish — natijada bitta qator emas, butun jadval o‘chib ketadi!",
        vocabList = listOf(
            "Database [deytabeys] — Ma’lumotlar bazasi",
            "Query [kveri] — So‘rov",
            "Table [teybl] — Jadval"
        ),
        visualDiagram = "  +----+------------+--------+\n  | id | title      | done   |\n  +----+------------+--------+\n  |  1 | Big-O      | true   |\n  |  2 | SQL        | false  |\n  +----+------------+--------+",
        exampleCode = "SELECT * FROM lessons WHERE id = 'git_basics';",
        quizQuestion = "Shart bo‘yicha filtrlash qaysi?",
        quizOptions = listOf("INSERT", "SELECT", "WHERE", "DROP"),
        correctOptionIndex = 2,
        quizExplanation = "`WHERE` faqat berilgan shartga mos keladigan qatorlarni ajratib beradi. `SELECT` esa qaysi ustunlarni olishni tanlaydi.",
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
        val vocabList = mutableListOf<String>()
        val vocabArr = obj.optJSONArray("vocab")
        if (vocabArr != null) {
            for (k in 0 until vocabArr.length()) {
                vocabList.add(vocabArr.getString(k))
            }
        }
        val cat = obj.optString("category", "Dasturlash")
        result.add(
            CsLesson(
                id = obj.getString("id"),
                category = cat,
                title = obj.getString("title"),
                readTime = obj.optString("readTime", "4 daq"),
                summary = obj.optString("summary", ""),
                analogy = obj.optString("analogy", ""),
                eli5 = obj.optString("eli5", ""),
                theory = obj.getString("theory"),
                whyNote = obj.optString("whyNote", ""),
                commonMistake = obj.optString("commonMistake", ""),
                vocabList = vocabList,
             