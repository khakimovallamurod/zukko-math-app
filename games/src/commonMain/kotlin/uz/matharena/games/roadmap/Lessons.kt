package uz.matharena.games.roadmap

import uz.matharena.core.model.AppLanguage

/** Tushuntirish kartochkasi. [example] qatorlari tilga bog'liq emas ({m}/{dm}/{cm} UI'da tarjima qilinadi). */
data class LessonCard(val title: String, val body: String, val example: List<String>)

/** 1–4-sinf mavzulari bo'yicha qisqa darslar (metodist tekshirishi kerak). */
object Lessons {
    fun forTopic(topicCode: String, language: AppLanguage): List<LessonCard> =
        (cards[topicCode] ?: emptyList()).map { it.of(language) }

    val topics: Set<String> get() = cards.keys

    private class Card(val uz: Pair<String, String>, val ru: Pair<String, String>, val en: Pair<String, String>, val example: List<String>) {
        fun of(language: AppLanguage): LessonCard {
            val (title, body) = when (language) {
                AppLanguage.UZBEK -> uz
                AppLanguage.RUSSIAN -> ru
                AppLanguage.ENGLISH -> en
            }
            return LessonCard(title, body, example)
        }
    }

    private val cards: Map<String, List<Card>> = mapOf(
        "g1.add20" to listOf(
            Card("Qo‘shish nima?" to "Qo‘shish — ikki to‘plamni birlashtirish. 3 ta olma va yana 2 ta olma — jami 5 ta.", "Что такое сложение?" to "Сложение — это объединение. 3 яблока и ещё 2 яблока — всего 5.", "What is adding?" to "Adding puts groups together. 3 apples and 2 more apples make 5.", listOf("3 + 2 = 5")),
            Card("10 gacha to‘ldir" to "Yig‘indi 10 dan oshsa, avval 10 gacha to‘ldir, keyin qolganini qo‘sh.", "Дополни до 10" to "Если сумма больше 10, сначала дополни до 10, потом прибавь остаток.", "Make a ten" to "If the sum is more than 10, first make 10, then add the rest.", listOf("7 + 5 = 7 + 3 + 2", "= 10 + 2 = 12")),
            Card("O‘rin almashtir" to "Qo‘shiluvchilarning o‘rni almashsa, natija o‘zgarmaydi.", "Переставь" to "От перестановки слагаемых сумма не меняется.", "Swap them" to "Changing the order of numbers does not change the sum.", listOf("5 + 7 = 7 + 5 = 12")),
        ),
        "g1.sub20" to listOf(
            Card("Ayirish nima?" to "Ayirish — bor narsadan bir qismini olib tashlash. 8 ta shardan 3 tasi uchib ketsa, 5 ta qoladi.", "Что такое вычитание?" to "Вычитание — это когда часть убирают. Было 8 шаров, 3 улетели — осталось 5.", "What is subtracting?" to "Subtracting takes some away. 8 balloons, 3 fly off — 5 are left.", listOf("8 − 3 = 5")),
            Card("10 orqali ayir" to "13 − 7: avval 3 ni ayirib 10 ga tush, keyin yana 4 ni ayir.", "Вычитай через 10" to "13 − 7: сначала вычти 3 и получи 10, потом вычти ещё 4.", "Go through 10" to "13 − 7: take away 3 to get 10, then take away 4 more.", listOf("13 − 7 = 13 − 3 − 4", "= 10 − 4 = 6")),
            Card("Qo‘shish bilan tekshir" to "Javobga ayrilgan sonni qo‘shsang, boshidagi son chiqadi.", "Проверь сложением" to "Прибавь к ответу вычитаемое — получится уменьшаемое.", "Check by adding" to "Add the answer and the number you took away — you get the start number.", listOf("6 + 7 = 13 ✓")),
        ),
        "g2.add100" to listOf(
            Card("O‘nliklar va birliklar" to "46 — bu 4 ta o‘nlik va 6 ta birlik.", "Десятки и единицы" to "46 — это 4 десятка и 6 единиц.", "Tens and ones" to "46 is 4 tens and 6 ones.", listOf("46 = 40 + 6")),
            Card("Alohida qo‘sh" to "O‘nliklarni o‘nliklarga, birliklarni birliklarga qo‘sh.", "Складывай по разрядам" to "Десятки складывай с десятками, единицы — с единицами.", "Add by place" to "Add tens to tens and ones to ones.", listOf("46 + 27 = (40 + 20) + (6 + 7)", "= 60 + 13 = 73")),
            Card("Yangi o‘nlik" to "Birliklar yig‘indisi 10 dan oshsa, 10 tasi yangi o‘nlik bo‘ladi.", "Новый десяток" to "Если единиц больше 10, десять из них — это новый десяток.", "A new ten" to "If the ones add up to more than 10, ten of them make a new ten.", listOf("6 + 7 = 13 = 10 + 3")),
        ),
        "g2.sub100" to listOf(
            Card("Bo‘lib ayir" to "Avval o‘nliklarni, keyin birliklarni ayir.", "Вычитай по частям" to "Сначала вычти десятки, потом единицы.", "Subtract in parts" to "Take away the tens first, then the ones.", listOf("58 − 23 = 58 − 20 − 3", "= 38 − 3 = 35")),
            Card("O‘nlikdan olish" to "52 − 27: 52 dan 20 ni ayir (32), keyin 7 ni (25).", "Занимай десяток" to "52 − 27: вычти 20 (будет 32), потом 7 (будет 25).", "Borrow a ten" to "52 − 27: take away 20 (32), then 7 (25).", listOf("52 − 27 = 32 − 7 = 25")),
            Card("Tekshir" to "Javob + ayrilgan son = boshidagi son.", "Проверь" to "Ответ + вычитаемое = уменьшаемое.", "Check" to "Answer + the number taken away = the start number.", listOf("25 + 27 = 52 ✓")),
        ),
        "g2.length" to listOf(
            Card("Uzunlik birliklari" to "Metr, detsimetr va santimetr — uzunlikni o‘lchaydi.", "Единицы длины" to "Метр, дециметр и сантиметр измеряют длину.", "Units of length" to "Metres, decimetres and centimetres measure length.", listOf("1 {m} = 10 {dm}", "1 {dm} = 10 {cm}", "1 {m} = 100 {cm}")),
            Card("Kattadan kichikka" to "Katta birlikni kichigiga o‘tkazish uchun ko‘paytir.", "Из крупных в мелкие" to "Чтобы перевести в более мелкие единицы, умножай.", "Big to small" to "To change to a smaller unit, multiply.", listOf("3 {dm} = 3 × 10 = 30 {cm}")),
            Card("Aralash o‘lchov" to "Har qismini bir xil birlikka o‘tkazib, qo‘sh.", "Смешанные единицы" to "Переведи каждую часть в одни единицы и сложи.", "Mixed units" to "Change each part to the same unit, then add.", listOf("2 {m} 4 {dm} = 20 {dm} + 4 {dm}", "= 24 {dm}")),
        ),
        "g3.multiply" to listOf(
            Card("Takroriy qo‘shish" to "Ko‘paytirish — bir xil sonni bir necha marta qo‘shish.", "Повторное сложение" to "Умножение — это сложение одинаковых чисел.", "Repeated adding" to "Multiplying adds the same number several times.", listOf("4 × 3 = 4 + 4 + 4 = 12")),
            Card("Jadval — kalit" to "Ko‘paytirish jadvali tez hisoblashga yordam beradi. O‘rin almashsa ham natija bir xil.", "Таблица — ключ" to "Таблица умножения помогает считать быстро. От перестановки результат не меняется.", "Tables are the key" to "Times tables make you fast. Swapping the numbers gives the same answer.", listOf("6 × 7 = 7 × 6 = 42")),
            Card("Katta sonni bo‘l" to "23 × 4 ni 20 × 4 va 3 × 4 ga ajratib hisobla.", "Разбей большое число" to "Посчитай 23 × 4 как 20 × 4 и 3 × 4.", "Split the big number" to "Work out 23 × 4 as 20 × 4 and 3 × 4.", listOf("23 × 4 = 80 + 12 = 92")),
        ),
        "g3.divide" to listOf(
            Card("Teng bo‘lish" to "12 ta konfetni 3 bolaga teng bo‘lsak, har biriga 4 tadan tegadi.", "Деление поровну" to "12 конфет на 3 детей поровну — каждому по 4.", "Sharing equally" to "12 sweets shared by 3 children — 4 each.", listOf("12 ÷ 3 = 4")),
            Card("Ko‘paytirish orqali" to "Qaysi son 3 ga ko‘paytirilsa 12 bo‘ladi? 4.", "Через умножение" to "Какое число на 3 даёт 12? Это 4.", "Use multiplying" to "Which number times 3 makes 12? It is 4.", listOf("4 × 3 = 12", "12 ÷ 3 = 4")),
            Card("Katta sonni bo‘l" to "96 ni 80 va 16 ga ajrat, har birini bo‘l.", "Разбей большое число" to "Раздели 96 на 80 и 16, каждое раздели.", "Split the big number" to "Split 96 into 80 and 16, then divide each.", listOf("96 ÷ 4 = 80 ÷ 4 + 16 ÷ 4", "= 20 + 4 = 24")),
        ),
        "g4.perimeter" to listOf(
            Card("Perimetr nima?" to "Shaklning barcha tomonlari uzunliklari yig‘indisi.", "Что такое периметр?" to "Сумма длин всех сторон фигуры.", "What is perimeter?" to "The total length of all sides of a shape.", listOf("P = a + b + a + b")),
            Card("To‘g‘ri to‘rtburchak" to "Ikki xil tomonni qo‘shib, 2 ga ko‘paytir.", "Прямоугольник" to "Сложи две разные стороны и умножь на 2.", "Rectangle" to "Add the two different sides and multiply by 2.", listOf("P = 2 × (a + b)", "P = 2 × (12 + 7) = 38")),
            Card("Kvadrat" to "Kvadratning 4 ta tomoni teng.", "Квадрат" to "У квадрата 4 равные стороны.", "Square" to "A square has 4 equal sides.", listOf("P = 4 × a", "P = 4 × 5 = 20")),
        ),
        "g4.area" to listOf(
            Card("Yuza nima?" to "Shakl ichini nechta kichik kvadratcha qoplashi.", "Что такое площадь?" to "Сколько маленьких квадратиков помещается внутри фигуры.", "What is area?" to "How many small squares cover the inside of a shape.", listOf("1 {cm} × 1 {cm} = 1 {cm}²")),
            Card("To‘g‘ri to‘rtburchak yuzi" to "Uzunlikni enga ko‘paytir.", "Площадь прямоугольника" to "Умножь длину на ширину.", "Area of a rectangle" to "Multiply the length by the width.", listOf("S = a × b", "S = 12 × 7 = 84")),
            Card("Noma’lum tomon" to "Yuza va bir tomon ma’lum bo‘lsa, yuzani shu tomonga bo‘l.", "Неизвестная сторона" to "Если известны площадь и одна сторона, раздели площадь на сторону.", "Missing side" to "If you know the area and one side, divide the area by that side.", listOf("b = S ÷ a", "b = 84 ÷ 12 = 7")),
        ),
    )
}
