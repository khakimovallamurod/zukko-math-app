# 2b-bosqich hisoboti

Holat: **tasdiqlandi** (2026-12-27). CI: 73 test, debug APK.

| Qism | Tafsilot |
| --- | --- |
| Mini-sudoku | 4×4, 6×6, 9×9; har boshqotirmaning yechimi yagona (generator tekshiradi); ziddiyat qizil rang **va** tagiga chiziq bilan; taymer |
| Shakl ustasi (tangram) | 7 klassik bo‘lak, 5 bosqich: kvadrat, tog‘, qayiq, baliq, yurak. Bo‘lak tanlanadi, 90° ga buriladi (parallelogramm ag‘dariladi), shaklga tegib qo‘yiladi; qo‘yilgan bo‘lakka tegsa qaytib olinadi |
| Kasr pitsasi | 10 buyurtma (3–4-sinf). Oson: `1/d`; o‘rta: `n/d`; qiyin: teng kasr (3/4 → 8 bo‘lakli pitsada 6). Bola bo‘laklarga tegib tanlaydi va “Tayyor” bosadi |
| Sarguzasht xaritasi | Har sinf o‘z olamida: 1 — o‘rmon, 2 — tog‘, 3 — dengiz, 4 — kosmos. Har mavzu uchun oson → o‘rta → qiyin tugun, oxirida boss. Keyingi tugun kamida 1 yulduz bilan ochiladi. Tugun 8 savol, belgilangan qiyinlikda |
| Baza | `StageProgress` (tugun va tangram yulduzlari), 3 → 4 migratsiya |
| Rasmlar | 4 xarita foni, Sudoku, Tangram, Pitsa, Sarguzasht ikonkalari. Endi 8 o‘yin ikonkasining hammasi bor |

## Tangram qanday tekshirilgan

Maydon birlik kvadratlarga, har kvadrat 4 ta chorak-uchburchakka bo‘linadi. Bo‘laklar shu uchburchaklardan iborat, shuning uchun “sig‘adimi, ustma-ust tushadimi” aniq hisoblanadi. 5 ta shakl `tools/tangram/tangram_solver.py` yechuvchisi bilan topildi va CI’dagi Kotlin testi har bosqich uchun 7 bo‘lak shaklni ustma-ust tushmasdan to‘liq qoplashini tekshiradi.

Cheklov: bo‘laklar faqat 90° ga buriladi (45° yo‘q). Shuning uchun klassik tangramdagi ba’zi shakllar (masalan, uy) bu tizimda yig‘ilmaydi — yechuvchi buni tasdiqladi.

## Men qo‘ygan qiymatlar (tasdiqlang)

| O‘yin | XP | Tanga |
| --- | --- | --- |
| Sudoku 4×4 / 6×6 / 9×9 yechildi | 25 / 50 / 100 | 3 / 6 / 12 |
| Tangram bosqichi yechildi | 40 | 5 |
| Kasr pitsasi, sarguzasht tugunlari | Oddiy javob qoidalari (10/15/25 XP) | 1/2/3 |

Sudoku va Tangram “Mantiq ustasi” nishoni uchun mantiq masalasi sifatida hisoblanadi. Kunlik mavzu limiti (500 XP’dan keyin 20%) ularga ham qo‘llanadi.

## Hali qilinmagan yoki tekshirilmagan

- Ilova telefonda sinab ko‘rilmagan. Ayniqsa tangram va pitsada barmoq bilan tegish faqat kod va testlar bilan tekshirilgan.
- Tangramda bo‘lakni sudrab qo‘yish (drag) yo‘q, tegish orqali joylanadi.
- 5–11-sinf olamlari 5-bosqichda.
