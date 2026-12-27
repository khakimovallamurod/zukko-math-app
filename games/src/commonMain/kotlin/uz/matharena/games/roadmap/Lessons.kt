package uz.matharena.games.roadmap

import uz.matharena.core.model.AppLanguage

/** Tushuntirish kartochkasi. [example] qatorlari tilga bog'liq emas ({m}/{dm}/{cm} UI'da tarjima qilinadi). */
data class LessonCard(val title: String, val body: String, val example: List<String>)

/** 1–4-sinf mavzulari va tez hisoblash usullari bo'yicha qisqa darslar (metodist tekshirishi kerak). */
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
        "trick.make10" to listOf(
            Card("Do‘st sonlar" to "Yig‘indisi 10 bo‘ladigan juftlar: 1 va 9, 2 va 8, 3 va 7, 4 va 6, 5 va 5. Ularni yod bil.", "Числа-друзья" to "Пары, которые дают 10: 1 и 9, 2 и 8, 3 и 7, 4 и 6, 5 и 5. Запомни их.", "Number friends" to "Pairs that make 10: 1 and 9, 2 and 8, 3 and 7, 4 and 6, 5 and 5. Learn them by heart.", listOf("3 + 7 = 10", "6 + 4 = 10")),
            Card("Avval 10 ga yet" to "Ikkinchi sondan birinchisiga 10 gacha yetmaganini ol. Qolganini keyin qo‘sh.", "Сначала дойди до 10" to "Возьми из второго числа столько, сколько не хватает до 10. Остаток прибавь потом.", "Reach 10 first" to "Take from the second number what the first one needs to reach 10. Add the rest after.", listOf("8 + 5 = 8 + 2 + 3", "= 10 + 3 = 13")),
            Card("Katta sonlarda ham" to "Xuddi shu yo‘l bilan keyingi o‘nlikka yet.", "И с большими числами" to "Так же дойди до следующего десятка.", "Bigger numbers too" to "Do the same to reach the next ten.", listOf("47 + 6 = 47 + 3 + 3", "= 50 + 3 = 53")),
        ),
        "trick.round" to listOf(
            Card("Yaxlit son qulay" to "9 yoki 8 bilan tugagan sonni yaxlit o‘nlikka aylantirish oson: 49 → 50.", "Круглое число удобнее" to "Число, оканчивающееся на 9 или 8, легко округлить до десятка: 49 → 50.", "Round numbers are easy" to "A number ending in 9 or 8 is easy to round to a ten: 49 → 50.", listOf("49 = 50 − 1", "38 = 40 − 2")),
            Card("Qo‘shishda" to "Yaxlit sonni qo‘sh, keyin ortiqcha qo‘shganingni ayir.", "При сложении" to "Прибавь круглое число, потом вычти лишнее.", "When adding" to "Add the round number, then take away the extra.", listOf("49 + 27 = 50 + 27 − 1", "= 77 − 1 = 76")),
            Card("Ayirishda" to "Yaxlit sonni ayir, keyin ortiqcha ayirganingni qaytarib qo‘sh.", "При вычитании" to "Вычти круглое число, потом верни лишнее.", "When subtracting" to "Subtract the round number, then add back the extra.", listOf("73 − 29 = 73 − 30 + 1", "= 43 + 1 = 44")),
        ),
        "trick.x5" to listOf(
            Card("5 — bu 10 ning yarmi" to "5 ga ko‘paytirish o‘rniga 10 ga ko‘paytirib, 2 ga bo‘l.", "5 — это половина 10" to "Вместо умножения на 5 умножь на 10 и раздели на 2.", "5 is half of 10" to "Instead of times 5, multiply by 10 and halve it.", listOf("a × 5 = a × 10 ÷ 2")),
            Card("Juft son bilan" to "Avval sonning yarmini ol, keyin oxiriga 0 qo‘y.", "С чётным числом" to "Сначала возьми половину числа, потом допиши 0.", "With an even number" to "Halve the number first, then put a 0 at the end.", listOf("46 × 5", "46 ÷ 2 = 23 → 230")),
            Card("Toq son bilan" to "Oxiriga 0 qo‘y, keyin yarmini ol.", "С нечётным числом" to "Допиши 0, потом возьми половину.", "With an odd number" to "Put a 0 at the end, then halve it.", listOf("37 × 5 = 370 ÷ 2", "= 185")),
        ),
        "trick.x9" to listOf(
            Card("9 — bu 10 dan bitta kam" to "Sonni 10 ga ko‘paytir, keyin sonning o‘zini ayir.", "9 — это на один меньше 10" to "Умножь число на 10, потом вычти само число.", "9 is one less than 10" to "Multiply by 10, then subtract the number itself.", listOf("a × 9 = a × 10 − a")),
            Card("Misol" to "34 ni 10 ga ko‘paytirsak 340. Undan 34 ni ayiramiz.", "Пример" to "34 умножить на 10 — это 340. Вычитаем 34.", "Example" to "34 times 10 is 340. Now subtract 34.", listOf("34 × 9 = 340 − 34", "= 306")),
            Card("Barmoq bilan tekshir" to "9 jadvalida javob raqamlari yig‘indisi 9 ga teng: 9 × 7 = 63, 6 + 3 = 9.", "Проверь по цифрам" to "В таблице на 9 сумма цифр ответа равна 9: 9 × 7 = 63, 6 + 3 = 9.", "Check the digits" to "In the 9 times table the digits of the answer add up to 9: 9 × 7 = 63, 6 + 3 = 9.", listOf("9 × 7 = 63", "6 + 3 = 9 ✓")),
        ),
        "trick.x11" to listOf(
            Card("Raqamlarni ajrat" to "Ikki xonali sonni 11 ga ko‘paytirganda raqamlari chetga suriladi, o‘rtasiga ularning yig‘indisi yoziladi.", "Раздвинь цифры" to "При умножении двузначного числа на 11 цифры раздвигаются, а в середину пишется их сумма.", "Spread the digits" to "When you multiply a two-digit number by 11, spread its digits and write their sum in the middle.", listOf("36 × 11 = 3 | 3+6 | 6", "= 396")),
            Card("Yig‘indi 10 dan oshsa" to "O‘rtadagi yig‘indining birligini yoz, 1 ni chapdagi raqamga qo‘sh.", "Если сумма больше 9" to "Запиши единицы суммы в середину, а 1 прибавь к левой цифре.", "If the sum is 10 or more" to "Write the ones of the sum in the middle and add 1 to the left digit.", listOf("78 × 11 = 7 | 15 | 8", "= 858")),
            Card("Uch xonali son" to "Chetdagi raqamlar o‘z joyida, o‘rtaga qo‘shni raqamlar yig‘indisi yoziladi.", "Трёхзначное число" to "Крайние цифры остаются, в середину пишутся суммы соседних цифр.", "Three-digit numbers" to "The end digits stay, and the sums of neighbouring digits go in between.", listOf("123 × 11 = 1 | 1+2 | 2+3 | 3", "= 1353")),
        ),
        "trick.sq5" to listOf(
            Card("Oxiri doim 25" to "5 bilan tugagan sonning kvadrati doim 25 bilan tugaydi.", "В конце всегда 25" to "Квадрат числа, оканчивающегося на 5, всегда оканчивается на 25.", "Always ends in 25" to "The square of a number ending in 5 always ends in 25.", listOf("15 × 15 = 225", "25 × 25 = 625")),
            Card("Boshi: n × (n + 1)" to "5 dan oldingi sonni o‘zidan bitta kattasiga ko‘paytir va oxiriga 25 yoz.", "Начало: n × (n + 1)" to "Число перед 5 умножь на следующее за ним и допиши 25.", "Front: n × (n + 1)" to "Multiply the number before the 5 by the next number up, then write 25.", listOf("35 × 35: 3 × 4 = 12", "12 | 25 = 1225")),
            Card("Katta sonlar" to "Xuddi shunday: 105 uchun 10 × 11 = 110, javob 11025.", "Большие числа" to "Так же: для 105 будет 10 × 11 = 110, ответ 11025.", "Bigger numbers" to "The same way: for 105, 10 × 11 = 110, so the answer is 11025.", listOf("105 × 105: 10 × 11 = 110", "110 | 25 = 11025")),
        ),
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
