# 2a-bosqich hisoboti

Holat: **tasdiqlandi** (2026-12-27).

CI: 54 test o‘tdi, debug APK yig‘ildi.

## Nima qilindi

| Qism | Tafsilot |
| --- | --- |
| Sonlar ko‘prigi | 10 savol, sinfning aralash mavzulari; to‘g‘ri javob — taxta, xato — bo‘sh joy |
| Ketma-ketlik | 8 savol. Oson: `+k`; o‘rta: `−k`, katta qadam, `×2`; qiyin: o‘suvchi farq (2, 6, 12, 20, 30 → 42), `+a −b`, kvadratlar |
| Tarozi | 8 savol. `L × x = R × w` (3 olma = 2 nok, nok 150 g → 100 g); javoblar 10 ga karrali, ≤ 400 g |
| Boss jangi | 15 savol, 3 jon, kamida o‘rta qiyinlikdan; boss kuchi chizig‘i |
| Test | Mavzu (yoki aralash) va 10/20/30 savol; javobdan keyin belgi yo‘q, oxirida xatolar bosqichma-bosqich |
| Nishonlar | 16 ta ([04-nishonlar.md](04-nishonlar.md)), ekran: ochilgan rangli, yopiq kulrang |
| Streak | Har kuni +1; ISO-haftada bitta o‘tkazilgan kun kechiriladi; har 7-kunda +150 XP, +50 tanga |
| Kunlik topshiriq | Navbat bilan: 3 ta o‘yin / 25 ta to‘g‘ri javob / ma’lum o‘yin; +50 XP, +20 tanga, kuniga bir marta |
| Avatarlar | 12 ta (11 ta yangi), onboarding va sozlamalarda tanlanadi |
| Ovozli o‘qish | Android TextToSpeech; 1–4-sinfda savollar o‘zi o‘qiladi (Tezkor hisobdan tashqari), har savolda 🔊 tugmasi; sozlamada o‘chiriladi. Qurilmada shu til ovozi bo‘lmasa tugma ko‘rinmaydi va sozlamada ogohlantirish chiqadi |
| Bosh ekran | Streak, tanga, daraja, kunlik topshiriq, 6 o‘yin kartasi, nishonlar soni |
| Baza | `PlayerProgressRow` jadvali, 1 → 2 migratsiya (1-bosqich APK o‘rnatilgan qurilmada ma’lumot saqlanadi) |
| Rasmlar | 11 avatar, 16 nishon, 5 o‘yin ikonkasi, boss, kubok, sovg‘a, karnay va yurak belgilari |

## Testlar (54)

game-engine 14, games 16, rewards 10, core:database 6, core 5, app 3. Yangilari:

- Ketma-ketlik: mustaqil yechuvchi mos keladigan barcha qoidalarni sinaydi va savol ikki ma’noli emasligini tekshiradi (har qiyinlikda 1000 savol).
- Tarozi: javob butun, 10 ga karrali, mevalar har xil.
- Streak: haftalik kechirim, uzilish, 7-kun bonusi; kunlik topshiriq bir marta; har bir nishon sharti.
- Migratsiya: 1-versiya bazasi ma’lumot yo‘qotmasdan 2-versiyaga o‘tadi.
- Ko‘prik 10/10 → nishon, Boss g‘alaba/mag‘lubiyat, Testda darhol javob ko‘rsatilmasligi.

## Hali qilinmagan yoki tekshirilmagan

- Ilova telefonda ishga tushirib ko‘rilmagan; UI faqat kompilyatsiya va unit testlar bilan tekshirilgan.
- Ovozli o‘qish real qurilmada eshitib ko‘rilmagan. O‘zbek TTS ko‘p telefonlarda yo‘q, shunda ovoz ishlamaydi (kelishilganidek).
- Sarguzasht xaritasi (1–4-sinf) va 4 ta xarita foni hech qaysi bosqichga yozilmagan edi — 2b ga qo‘shishni taklif qilaman.
- O‘yin paytida tizim “orqaga” tugmasi hali ham tasdiq so‘ramaydi.
