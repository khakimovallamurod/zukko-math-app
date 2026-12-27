# 1-bosqich hisoboti

Holat: **tasdiqlandi** (2026-12-27). CI: 32 test, debug APK.

Natija: loyiha karkasi, dizayn tizimi, Tezkor hisob (1–4-sinf), offline saqlash.

## Nima qilindi

| Qism | Tafsilot |
| --- | --- |
| Karkas | Gradle 9.9.4, Kotlin 2.5.0, AGP 9.5.3, Compose Multiplatform 1.13.0; targetlar: Android (minSdk 26, compileSdk 37.1 — Compose 1.13 talabi, targetSdk 36) va JVM (testlar uchun) |
| `core` | `GradeLevel`, `Difficulty`, `AppLanguage`, `ThemeMode`, MVI bazasi (`MviViewModel`), Toshkent vaqti bo‘yicha kun, taxallus generatori |
| `core:database` | SQLDelight: `LocalProfile`, `PendingSession` (3-bosqichda serverga sinxronlanadi), `TopicState` (mavzu qiyinligi va bugungi XP) |
| `design-system` | Ranglar (yorug‘/qorong‘i), Nunito, tugmalar (≥56 dp, 1–4-sinfda 72 dp, shrift 1,25×), javob tugmasi (rang + ✓/✕ belgisi + ekran o‘quvchi matni), XP chizig‘i, holat ekranlari, yulduz sachrash animatsiyasi; uz/ru/en matnlar (tarjima tushib qolsa kompilyatsiya bo‘lmaydi) |
| `game-engine` | `Game` interfeysi, 1–4-sinf uchun 9 mavzu generatori (har biri 3 qiyinlikda), bosqichma-bosqich yechim, moslashuvchan qiyinlik (5 to‘g‘ri ↑, 3 xato ↓), ball qoidalari (tezlik bonusi, kombo, 500 XP’dan keyin 20%), daraja formulasi |
| `games` | Tezkor hisob: mavzu tanlash (yoki aralash), 3-2-1, 60 soniya, javobdan keyin to‘g‘risini ko‘rsatish, xatoda boyqush dalda beradi, natija (yulduzlar, XP, tanga), xatolar tahlili |
| `app` | Navigatsiya, onboarding (til → sinf → taxallus), bosh ekran (daraja, XP, tanga), sozlamalar (til, ko‘rinish, sinf), Koin |
| Rasmlar | Boyqush ×3, tulki avatar, ikonka (adaptive), tanga, yulduz, olov, Tezkor hisob ikonkasi, 4 UI belgisi; `tools/svg2vector.py` |
| CI | GitHub Actions: `jvmTest` + debug APK artefakti |

## 1–4-sinf mavzulari

O‘zbekiston maktab dasturi bilan metodist tasdiqlashi kerak.

| Kod | Mavzu | Oson | O‘rta | Qiyin |
| --- | --- | --- | --- | --- |
| g1.add20 | 20 ichida qo‘shish | yig‘indi ≤ 10 | 11–19, o‘nlikdan o‘tmasdan | o‘nlikdan o‘tib (7 + 5) |
| g1.sub20 | 20 ichida ayirish | kamayuvchi ≤ 10 | o‘nlikdan olmasdan | o‘nlikdan olib (13 − 7) |
| g2.add100 | 100 ichida qo‘shish | 2 xonali + 1 xonali | 2 xonali, o‘tmasdan | o‘nlikka o‘tib (46 + 27) |
| g2.sub100 | 100 ichida ayirish | 2 xonali − 1 xonali | olmasdan | o‘nlikdan olib |
| g2.length | m, dm, sm | 4 dm = ? sm | 3 dm 5 sm = ? sm | 2 m 3 dm = ? dm, 60 sm = ? dm |
| g3.multiply | Ko‘paytirish | 2–5 jadvali | 6–9 jadvali | 2 xonali × 1 xonali |
| g3.divide | Bo‘lish | 2–5 ga | 6–9 ga | 96 ÷ 4 |
| g4.perimeter | Perimetr | kvadrat | to‘g‘ri to‘rtburchak | perimetr va tomondan ikkinchi tomon |
| g4.area | Yuza | kvadrat | 12 × 7 = 84 | yuza va tomondan ikkinchi tomon |

## Testlar

- Generator: har mavzu × har qiyinlik × 1000 savol. Javob mustaqil yechuvchi bilan solishtiriladi, variantlar (4 ta, takrorsiz, manfiy emas), sinf va qiyinlik chegaralari, yechim javobga olib kelishi tekshiriladi. Promptdagi namunalar (7 + 5, 46 + 27, 96 ÷ 4, 12 × 7) generatsiya bo‘lishi tekshiriladi.
- Ball: tezlik bonusi yaxlitlash, kombo, kunlik limit, daraja chegaralari, moslashuvchan qiyinlik.
- Tezkor hisob sessiyasi va ViewModel (virtual vaqt bilan to‘liq o‘yin, taymer, xato holati).
- SQLDelight repozitoriylari (xotiradagi baza), onboarding oqimi, Koin grafi.

## Men qo‘shgan qoidalar (2026-12-27 da tasdiqlandi)

- Tezkor hisobda tezlik bonusi har savolga 10 soniyalik oyna bo‘yicha hisoblanadi (o‘yin 60 soniya).
- Yulduzlar: aniqlik ≥ 90% → 3, ≥ 70% → 2, ≥ 40% → 1.
- “3 ta xatoda pasayadi” — ketma-ket 3 xato deb oldim.
- Kombo har 5-chi ketma-ket to‘g‘ri javobda beriladi (10 tasida 2 marta).

## Hali qilinmagan yoki tekshirilmagan

- Ovozli o‘qish (TTS) — 2-bosqichga qoldirildi.
- Qolgan 11 avatar — 2-bosqichda (hozir barchada tulki).
- Tizim “orqaga” tugmasi o‘yin paytida tasdiq so‘ramasdan chiqaradi (ekrandagi ✕ tugmasi so‘raydi).
- “Kamroq harakat” sozlamasi yo‘q, animatsiyalar doim yoqiq.
- Release build (R8) sozlangan, lekin CI’da yig‘ilmaydi — 5-bosqichda.
- Ilovani real qurilma yoki emulatorda ishga tushirib ko‘rmadim (bu kompyuterda Android SDK va yetarli RAM yo‘q). UI faqat kompilyatsiya va unit testlar bilan tekshirilgan.
