# 0-bosqich: Umumiy reja

Ishchi nom: **MathArena** (repo nomi `zukko-math-app`, yakuniy nom quyidagi savollarda).
Hujjatlar:

- [00-reja.md](00-reja.md): arxitektura, modullar, bosqichlar, ochiq savollar (shu fayl)
- [01-ekran-xaritasi.md](01-ekran-xaritasi.md): barcha ekranlar, navigatsiya, holatlar
- [02-malumotlar-modeli.md](02-malumotlar-modeli.md): jadvallar, ball formulalari, savol generatori
- [../design/samples/](../design/samples/): 3 ta rasm namunasi (uslubni tasdiqlash uchun)

## 1. Arxitektura

```
┌──────────────────────── composeApp (Android, keyinroq iOS/Desktop) ─────────────────────┐
│  UI: Compose Multiplatform ekranlari  ←→  MVI Store (State / Intent / Effect)            │
└───────────────┬──────────────────────────────────────────────────────────────────────────┘
                │ use-case'lar (domain)
┌───────────────▼───────────────┐      ┌──────────────────────────────┐
│ data: Repository'lar           │      │ game-engine: savol generatori,│
│  ├─ local: SQLDelight (offline)│      │ moslashuvchan qiyinlik, taymer │
│  └─ remote: Ktor Client + WS   │      └──────────────────────────────┘
└───────────────┬───────────────┘
                │ HTTPS (REST) + WebSocket (duel)
┌───────────────▼───────────────────────────────────────────────────┐
│ server (Ktor): auth, savollar, ball hisoblash, reyting, duel, admin │
│   PostgreSQL (asosiy ma'lumot, ledger'lar)  ·  Redis (reyting ZSET) │
└───────────────────────────────────────────────────────────────────┘
```

**Asosiy qoidalar**

- Clean Architecture qatlamlari: `domain` (sof Kotlin, hech qanday framework yo‘q) → `data` → `presentation`.
- MVI: har ekranda bitta `Store<State, Intent, Effect>`, holat `StateFlow` orqali, bir martalik hodisalar `Channel` orqali.
- DI: Koin. Asinxronlik: Coroutines + Flow.
- **Ball va tanga faqat serverda hisoblanadi.** Klient offline’da taxminiy natija ko‘rsatadi, sinxronda server qayta hisoblaydi va yakuniy qiymat serverdan keladi (`XpLedger`/`CoinLedger` faqat serverda yoziladi).
- Duel va turnirda klientga to‘g‘ri javob yuborilmaydi; javob serverda tekshiriladi, vaqt server soatida o‘lchanadi.
- Savol generatori `game-engine`da sof Kotlin bo‘lib, klient (offline mashq) ham, server (duel/turnir) ham bir xil kodni ishlatadi. Seed asosida deterministik.

## 2. Modullar

| Modul | Vazifasi | Bog‘liqligi |
| --- | --- | --- |
| `core` | Umumiy turlar (`Result`, `GradeLevel`, `Difficulty`), vaqt, logger, MVI bazasi, i18n kalitlari | — |
| `design-system` | Ranglar, Nunito, tipografiya, tugmalar (≥56 dp), kartalar, vector rasmlar, animatsiyalar | `core` |
| `game-engine` | `Game` interfeysi, savol generatorlari, javob tekshirish, moslashuvchan qiyinlik, taymer, ball **taxmini** | `core` |
| `games` | 8 o‘yin + test rejimi, har biri alohida paket (`quickmath`, `bridge`, `sequence`, `scale`, `sudoku`, `tangram`, `fractionpizza`, `boss`) | `game-engine`, `design-system` |
| `leaderboard` | Reyting, ligalar, kesimlar | `core`, `design-system` |
| `rewards` | Do‘kon, nishonlar, streak, sertifikat | `core`, `design-system` |
| `auth` | Ro‘yxatdan o‘tish, taxallus, sinf, ota-ona roziligi | `core` |
| `teacher` | Sinf, kod, topshiriq, natijalar | `core`, `design-system` |
| `parent` | Haftalik hisobot, vaqt limiti, ruxsatlar | `core`, `design-system` |
| `server` | Ktor backend + admin web panel API | `core`, `game-engine` |
| `composeApp` | Android ilova kirish nuqtasi, navigatsiya, Koin sozlash | hammasi |

Eslatma: promptda `composeApp` (ilovaning o‘zi) va umumiy `data` qatlami alohida aytilmagan. Men `data`ni har bir feature-modul ichida (`auth/data`, `leaderboard/data`…), umumiy SQLDelight bazasini esa `core` ichidagi `core-database` sub-modulida qilishni taklif qilaman.

### `Game` interfeysi (loyiha)

```kotlin
interface Game<Q : Question, A : Answer> {
    val id: GameId
    val rules: GameRules                    // vaqt limiti, savollar soni, jonlar
    fun start(config: GameConfig): GameSession<Q, A>
}

interface GameSession<Q, A> {
    val state: StateFlow<GameState<Q>>      // Loading / Playing / Finished
    fun submit(answer: A): AnswerFeedback   // to‘g‘ri/noto‘g‘ri + tushuntirish
    fun tick(nowMillis: Long)
    fun finish(): GameResult                // serverga yuboriladigan xom natija
}
```

## 3. Bosqichlar (promptdagi tartib)

| Bosqich | Natija | Tekshiruv |
| --- | --- | --- |
| **0 (hozir)** | Reja, ekran xaritasi, ma’lumotlar modeli, 3 rasm namunasi | Siz ko‘rib tasdiqlaysiz |
| 1 | Gradle KMP karkasi, `design-system`, Tezkor hisob (1–4-sinf), offline | `./gradlew build`, unit testlar, generator 1000×mavzu testi, emulatorda ishga tushirish |
| 2 | Qolgan 7 o‘yin, test rejimi, ball, nishonlar (lokal) | Har o‘yinga unit test |
| 3 | Ktor server, PostgreSQL, Redis reyting, do‘kon, sinxronlash | Testcontainers bilan integratsion testlar |
| 4 | Duel (WebSocket), turnir, o‘qituvchi va ota-ona paneli, admin panel | WebSocket testlari |
| 5 | 5–11-sinf mazmuni, UI testlar, Play Market materiallari, Families siyosati tekshiruvi | Release build |

Har bosqich oxirida to‘xtayman va tasdiqni kutaman.

## 4. Kutubxonalar

Joriy barqaror versiyalarni 1-bosqich boshida tekshirib, `gradle/libs.versions.toml`ga yozaman (bu bosqichda kod yo‘q, shuning uchun versiyalar hali belgilanmagan): Kotlin, Compose Multiplatform, AGP, Koin, Ktor, SQLDelight, kotlinx.serialization, kotlinx.coroutines, kotlinx-datetime, Navigation Compose (multiplatform). Testlar: kotlin.test, Turbine, Kotest property testing (generator uchun).

## 5. Xavf va e’tibor talab joylar

- **Mazmun**: matnli masalalar bazasi (har sinfga ≥300 ta, inson tekshiruvidan o‘tgan) kod bilan yaratib bo‘lmaydi. Men qoralama yozib bera olaman, lekin tekshiruvni metodist qilishi kerak. O‘zbekiston dasturi bilan solishtirish ham inson ishi; men faqat taxminiy mavzu ro‘yxatini beraman.
- **Ovozli ko‘rsatma (1–4-sinf)**: Android TTS’da o‘zbek tili ko‘p qurilmalarda yo‘q. Variantlar: oldindan yozilgan audio fayllar yoki faqat rus/ingliz TTS. Savol pastda.
- **Google Play Families**: ilovada ota-ona roziligi, reklama yo‘qligi va ma’lumot yig‘ilmasligi hozirgi rejaga mos. Siyosatning joriy matnini 5-bosqichda (va server dizaynidan oldin, 3-bosqichda) qayta tekshiraman.
- **Reyting soxta foydalanuvchisiz**: ishga tushgan kunlarda ligalar bo‘sh bo‘ladi. Liga 30 kishiga to‘lmasa, kamroq odam bilan ishlaydi (ko‘tarilish/tushish soni proporsional kamayadi). Bot faqat duelda, ochiq belgi bilan.
- **iOS**: Play Market maqsad, shuning uchun 1-bosqichda faqat Android target qo‘shaman; kod KMP bo‘lib qoladi.

## 6. Ochiq savollar (javobingizni kutaman)

1. **Nom**: ilova “MathArena” bo‘ladimi yoki repo nomidagidek “Zukko”? (Paket nomi va ikonkaga ta’sir qiladi, masalan `uz.zukko.math`.)
2. **Paket nomi (applicationId)**: qaysi domen? Masalan `uz.zukko.matharena`.
3. **Ovozli ko‘rsatma**: o‘zbekcha audio yozdirasizmi yoki birinchi versiyada TTS (qurilmada bor tilda)?
4. **Ro‘yxatdan o‘tish usuli**: bola uchun ism-familiya, telefon yig‘ilmaydi. Taklif: ota-ona email + bir martalik kod orqali tasdiqlaydi, bola faqat taxallus va avatar tanlaydi. Ma’qulmi?
5. **Maktablar ro‘yxati**: viloyat/tuman/maktab ma’lumoti sizda bormi (CSV/JSON)? Yo‘q bo‘lsa, admin panelda qo‘lda kiritiladi.
6. **Admin web panel**: alohida veb-ilova (masalan Compose for Web yoki oddiy React) yoki Ktor server ichida oddiy HTML panel? Taklifim: 4-bosqichda server ichida oddiy panel.
7. **Hosting**: server qayerda turadi (o‘z VPS, bulut)? 3-bosqichgacha hal bo‘lishi kerak.
8. ~~**Rasm uslubi**~~: tasdiqlandi (2026-12-27). Qolgan rasmlar [design/samples](../design/samples/) dagi uslubda chiziladi.

## 7. Qabul qilingan qarorlar (2026-12-27)

| Masala | Qaror |
| --- | --- |
| Ilova nomi | **MathArena** |
| applicationId / paket | `uz.matharena.app` |
| Ovozli ko‘rsatma | Birinchi versiyada qurilma TTS’i; o‘zbekcha ovoz bo‘lmasa matn kattalashtirib ko‘rsatiladi. Yozilgan audio keyinroq |
| Mavzu bo‘yicha kunlik limit | 500 XP’dan keyin XP **20%** beriladi (`floor(xp × 0.2)`) |
| Ro‘yxatdan o‘tish | Ota-ona emailiga bir martalik kod; bola faqat taxallus va avatar tanlaydi |
| Rasm uslubi | [design/samples](../design/samples/) tasdiqlandi |

Hali ochiq: maktablar ro‘yxati manbasi (5), admin panel shakli (6), hosting (7) — 3-bosqichgacha hal qilinadi. Kombo, duel tezlik bonusi va haftalik reyting asosi ([02-malumotlar-modeli.md](02-malumotlar-modeli.md#6-noaniq-joylar-tasdiqlang)) — 2-bosqichgacha.

## 8. 2-bosqich qarorlari (2026-12-27)

2-bosqich ikki qismga bo‘linadi, har biridan keyin to‘xtab, tasdiq kutiladi:

- **2a**: Sonlar ko‘prigi, Ketma-ketlik, Tarozi, Boss jangi, test rejimi (10/20/30), nishonlar, streak, kunlik topshiriq, qolgan 11 avatar, ovozli o‘qish (TTS).
- **2b**: Mini-sudoku, Shakl ustasi (tangram), Kasr pitsasi (3–4-sinf: oddiy ulushlar; kasrlarni qo‘shish 5-bosqichda).

Promptda berilmagan 12 ta nishonni men taklif qildim ([04-nishonlar.md](04-nishonlar.md)); ro‘yxatni istalgan vaqtda tahrirlash mumkin.

## 9. Profil va shaxsiy ma'lumotlar (2026-12-27)

Promptning 12-bo‘limidagi “ism-familiya yig‘ilmaydi” qoidasi o‘zgartirildi:

- Bola ism, familiya (ixtiyoriy) va yoshini (majburiy, 5–18) kiritadi.
- Bu ma’lumot **faqat telefonda** saqlanadi: serverga yuborilmaydi, reytingda va boshqa o‘quvchilarga ko‘rinmaydi. Boshqalar faqat taxallus va avatarni ko‘radi.
- Profil oynasi: avatar (o‘zgartirish shu yerda), ism, yosh, sinf, daraja, statistika, nishonlar. Reyting o‘rni 3-bosqichda server bilan qo‘shiladi.
- “Dasturchi haqida” bo‘limi matni berilgach qo‘shiladi; tashqi havolalar ota-ona darvozasi orqali ochiladi.
- Maxfiylik siyosati (3-bosqich) shunga ko‘ra yoziladi.

## 10. 3-bosqich qarorlari (2026-12-27) — BEKOR QILINDI, 11-bo‘limga qarang

- **Deploy yo‘q**: server kodi yoziladi va CI’da testlanadi (PostgreSQL, Redis — Testcontainers). Ilova server manzili berilmaguncha onlayn qismlarni “server ulanmagan” holatida ko‘rsatadi.
- **Ota-ona roziligi telefonda**: ota-ona darvozasi (kattalar uchun misol) + rozilik matni. Email orqali tasdiqlash keyin qo‘shiladi.
- **Maktablar**: admin API orqali qo‘shiladi (CSV import bilan); 14 ta viloyat oldindan kiritiladi.

## 11. Yo‘nalish o‘zgardi (2026-12-27)

Buyurtmachi qarori:

- **Server yo‘q.** Ilova to‘liq offline, ochilib darhol muammosiz ishlaydi. Shu sababli reyting, ligalar, duel, turnir, admin roli va o‘qituvchi paneli rejadan **olib tashlandi** (promptning 5, 8, 11-bo‘limlaridagi server qismlari).
- **Profil — bolaning o‘z ismi.** Telefonda saqlanadi.
- **Asosiy maqsad — qiziqarli “yo‘l xaritasi” (road map).** Bola o‘yin o‘ynab o‘tirmasdan emas, xarita bo‘ylab yurib bilim oladi: har bekatda qisqa tushuntirish, mashq va o‘yin; aql va zehn rivojlanadi.

Yangi bosqichlar rejasi [07-yol-xaritasi-reja.md](07-yol-xaritasi-reja.md) da (tasdiq kutilmoqda).

## 12. Ota-ona nazorati yo‘q (2026-12-27)

Buyurtmachi qarori:

- Ilova **hamma uchun**: asosan yoshlar, lekin kattalar ham foydalanishi mumkin.
- Bola ilovani **o‘z xohishi bilan** ishlatadi, ota-ona majburlashi orqali emas. Shu sababli ota-ona bo‘limi, vaqt limiti, ota-ona darvozasi va ota-onaga haftalik hisobot **qilinmaydi**.
- Reklama, pulli xaridlar va qurilma identifikatorlari baribir yo‘q: Play Market’da maqsadli auditoriyaga bolalar kiradi, shuning uchun Families talablari amal qiladi.

## 13. Asosiy maqsad: aqlni rivojlantirish (2026-12-27)

Buyurtmachi qarori: do‘kon va boyqush do‘st **qilinmaydi**. Ilovaning asosiy maqsadi bolaning aqliy hisobi, xotirasi, diqqati va mantiqini kuchaytirish. 4-bosqich: aqliy hisob (anzan va tez hisoblash usullari), xotira, diqqat, mantiq (IQ masalalari) va kunlik miya mashqi. Reja: [09-bosqich-4-reja.md](09-bosqich-4-reja.md).

## 14. Ilova nomi (2026-12-27)

Buyurtmachi qarori: ilova nomi **Zukko Matematika** (ruscha “Zukko Математика”, inglizcha “Zukko Math”), ilova identifikatori `uz.zukko.app`. Kod ichidagi paket nomlari (`uz.matharena.*`) foydalanuvchiga ko‘rinmaydi, shuning uchun o‘zgartirilmadi.
