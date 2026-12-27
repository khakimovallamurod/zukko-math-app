# 4a-bosqich hisoboti: Aqliy hisob va xotira

Holat: **tasdiq kutilmoqda**. CI: 93 test (hammasi o‘tdi), debug APK yig‘ildi (run 52143665594).

## Nima qo‘shildi

Bosh ekranda, “Bugungi yo‘l”dan keyin **“Aql mashqlari”** kartasi bor. Bo‘limda 4 ta mashq bor, har birida bolaning shaxsiy rekordi ko‘rsatiladi.

| Mashq | Qanday ishlaydi |
| --- | --- |
| Aqliy hisob (Anzan) | Sonlar katta kartochkada birma-bir chiqadi. Bola ularni xayolda qo‘shib boradi, minusli sonni ayiradi va oxirida natijani klaviaturada teradi. 8 raund: to‘g‘ri javobda daraja oshadi, xatoda bittaga tushadi. Xatodan keyin har sondan keyingi oraliq natija ko‘rsatiladi (`+7 → 12`) |
| Tez hisoblash usullari | 6 ta usul. Har birida 3 ta “Bilib ol” kartochkasi (3 tilda, ovoz bilan) va 8 savollik mashq bor. Xatoda usul bo‘yicha yechim ko‘rsatiladi |
| Sonlar zanjiri | Raqamlar birma-bir ko‘rsatiladi, bola ularni teradi. Ikki xil: xuddi shu tartibda va teskari tartibda. Zanjir 3 raqamdan boshlanadi va har to‘g‘ri javobda 1 taga uzayadi (12 tagacha). Ketma-ket 2 xatodan keyin mashq tugaydi |
| Yonib o‘chgan kataklar | Jadvalda kataklar bir zum yonadi, bola o‘shalarni bosadi. Noto‘g‘ri katak bosilsa, to‘g‘ri kataklar ko‘rsatiladi. 13 daraja: 3×3 jadvalda 3 ta katakdan 6×6 jadvalda 12 ta katakkacha. Ketma-ket 2 xatodan keyin tugaydi |

### Anzan darajalari

18 daraja bor. Ular 3 tadan 15 tagacha son, 1–3 xonali sonlar va har son ekranda 1,5 soniyadan 0,4 soniyagacha turishi bilan farq qiladi. 4-darajadan boshlab ayirish ham qo‘shiladi. Mashq bolaning rekordidan 2 daraja pastdan boshlanadi.

### Usullar va ular ochiladigan sinf

| Usul | Namuna | Sinf |
| --- | --- | --- |
| 10 gacha to‘ldirish | 8 + 5 = 8 + 2 + 3 | 1 |
| Yaxlitlab hisoblash | 49 + 27 = 50 + 27 − 1 | 2 |
| 5 ga ko‘paytirish | 46 × 5 = 460 ÷ 2 | 3 |
| 9 ga ko‘paytirish | 34 × 9 = 340 − 34 | 3 |
| 11 ga ko‘paytirish | 36 × 11 = 3 \| 3+6 \| 6 | 3 |
| 5 bilan tugagan son kvadrati | 35 × 35 = 3×4 \| 25 | 4 |

Yuqori sinflarda barcha usullar ochiq. Usullar sinf mavzulariga qo‘shilmagan, shuning uchun yo‘l xaritasi va aralash o‘yinlar o‘zgarmadi.

## Mukofot

- Mashq tugaganda: `10 + 5 × daraja` XP va `1 + daraja ÷ 3` tanga. Kunlik mavzu limiti amal qiladi.
- Hech bir daraja o‘tilmasa, mukofot berilmaydi.
- Bu mashqlar “Mantiq ustasi” nishoniga hisoblanmaydi.
- Kunlik eng yaxshi natija `SkillScore` jadvalida saqlanadi. 4b qismidagi o‘sish grafigi shu jadvaldan chiziladi.

## Boshqa o‘zgarishlar

- O‘yin vaqtida telefonning “orqaga” tugmasi bosilsa, ilova “O‘yindan chiqasanmi?” deb so‘raydi. Bu Tezkor hisob, Ko‘prik, Ketma-ketlik, Tarozi, Boss, Test, Pitsa, Mashq va 3 ta yangi mashqda ishlaydi.
- Baza 4 → 5 migratsiya bilan yangilandi va migratsiya testi bor.

## Testlar

- 6 ta usulning har biri uchun har qiyinlikda 1000 tadan savol yaratiladi. Har birida javob mustaqil yechuvchi bilan tekshiriladi va usul qoidasi (masalan, 10 orqali o‘tish yoki raqamlar yig‘indisi) ham tekshiriladi.
- Anzan generatori har daraja uchun 1000 tadan topshiriq bilan tekshiriladi: xona soni, oraliq yig‘indi hech qachon manfiy emas, ketma-ket bir xil son yo‘q.
- Sonlar zanjiri har uzunlik uchun 1000 tadan qator bilan tekshiriladi: qo‘shni raqamlar teng emas, “1 2 3” kabi ketma-ketlik yo‘q.
- Kataklar har daraja uchun 1000 tadan tekshiriladi.
- Daraja zinasi, 3 ta mashq ViewModel’i, rekord saqlash va Koin grafi testlangan.

## Hali qilinmagan yoki tekshirilmagan

- Ilova telefonda sinab ko‘rilmagan. Ayniqsa Anzan tezligi (0,4 soniya) haqiqiy telefonda ko‘rib chiqilishi kerak.
- Usullar darslarini metodist ko‘rib chiqishi kerak.
- 4b qismi: diqqat (Schulte, rang va so‘z), mantiq (IQ masalalari), kunlik miya mashqi va o‘sish grafigi.
