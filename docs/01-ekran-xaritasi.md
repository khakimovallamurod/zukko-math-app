# Ekran xaritasi

## 1. Navigatsiya

```mermaid
flowchart TD
    Splash --> Onb{Birinchi marta?}
    Onb -- ha --> Lang[Til tanlash] --> Grade[Sinf tanlash] --> Avatar[Avatar va taxallus] --> Consent[Ota-ona roziligi<br/>onlayn uchun, o‘tkazib yuborsa bo‘ladi]
    Consent --> Home
    Onb -- yo‘q --> Home

    subgraph Tabs[Pastki menyu]
      Home[🏠 Bosh ekran]
      Rank[🏆 Reyting]
      Shop[🎁 Do‘kon]
      Profile[👤 Profil]
    end

    Home --> Daily[Kunlik topshiriq]
    Home --> Map[Sarguzasht xaritasi<br/>1–4-sinf]
    Home --> GameList[O‘yinlar ro‘yxati]
    Home --> Test[Test rejimi 10/20/30]
    Home --> DuelLobby[Duel]
    Home --> Tournament[Turnir]

    Map --> Game
    GameList --> Game[O‘yin ekrani]
    Daily --> Game
    Test --> Game
    Game --> Result[Natija]
    Result --> Review[Xatolarni ko‘rish<br/>bosqichma-bosqich]
    Result --> Game

    DuelLobby --> Matchmaking[Raqib kutish<br/>20 s, keyin bot]
    DuelLobby --> FriendCode[Do‘st kodi 6 belgi]
    Matchmaking --> DuelGame[Duel o‘yini] --> DuelResult[Duel natijasi]
    FriendCode --> DuelGame

    Rank --> League[Liga]
    Shop --> Badges[Nishonlar]
    Profile --> Badges
    Profile --> Settings[Sozlamalar]
    Settings --> ParentGate[Ota-ona darvozasi<br/>misol yechish] --> ParentPanel[Ota-ona paneli]
    Settings --> DeleteAcc[Akkauntni o‘chirish]
    Settings --> Privacy[Maxfiylik siyosati]

    TeacherLogin[O‘qituvchi kirishi] --> TeacherPanel[O‘qituvchi paneli]
    TeacherPanel --> ClassDetail[Sinf: o‘quvchilar, kod]
    TeacherPanel --> Assign[Topshiriq berish]
    TeacherPanel --> ClassBattle[Sinf jangi]
```

O‘qituvchi alohida rol: ilovada “Men o‘qituvchiman” tugmasi orqali kiradi (bola akkauntidan ajratilgan). Admin faqat veb-panelda.

## 2. Ekranlar ro‘yxati va holatlari

Har ekranda 4 umumiy holat bor: **Yuklanish** (skeleton), **Bo‘sh**, **Xato** (qayta urinish tugmasi + boyqush “o‘ylayapti”), **Internetsiz**. Jadvalda har ekran uchun bu holatlarning mazmuni.

| # | Ekran | Asosiy mazmun | Bo‘sh holat | Internetsiz |
| --- | --- | --- | --- | --- |
| 1 | Splash | Ikonka, boyqush, versiya | — | ishlaydi |
| 2 | Til tanlash | uz / ru / en | — | ishlaydi |
| 3 | Sinf tanlash | 1–11 katta kartalar | — | ishlaydi |
| 4 | Avatar va taxallus | 12 hayvon, taxallus generatori (Lochin7) | — | ishlaydi, taxallus keyin tasdiqlanadi |
| 5 | Ota-ona roziligi | Email, kod, rozilik matni | — | “Internet kerak” + offline davom etish |
| 6 | Bosh ekran | Avatar, streak 🔥, daraja, XP chizig‘i, tanga, kunlik topshiriq, 4 o‘yin kartasi | — | Mashqlar ochiq; Duel/Turnir kulrang, “internet kerak” belgisi |
| 7 | Sarguzasht xaritasi | 4 fon (o‘rmon, tog‘, dengiz, kosmos), bosqich tugunlari, boss | — | ishlaydi |
| 8 | O‘yinlar ro‘yxati | 8 o‘yin ikonkasi | — | ishlaydi |
| 9 | O‘yin | Yuqorida ✕, taymer, ball; savol; 4 javob yoki klaviatura; ketma-ket 🔥 | — | ishlaydi (mashq) |
| 10 | Natija | Yulduzlar, to‘g‘ri soni, +XP, +tanga, xatolar, yana o‘ynash | — | “Natija internet bo‘lganda sinxronlanadi” |
| 11 | Xatolarni ko‘rish | Har xato: savol, sizning javob, to‘g‘ri javob, qadamlar | “Xato yo‘q! 🎉” | ishlaydi |
| 12 | Test rejimi sozlash | Mavzu, 10/20/30 | — | ishlaydi |
| 13 | Duel lobbi | Tasodifiy raqib, do‘st kodi, stikerlar | — | Bloklangan |
| 14 | Raqib kutish | Animatsiya, sanoq, bekor qilish | — | Bloklangan |
| 15 | Duel o‘yini | Ikki avatar, ballar, 10 savol × 20 s, “🤖 Bot” belgisi | — | Uzilsa: 10 s qayta ulanish, keyin mag‘lubiyat emas, “o‘yin bekor” |
| 16 | Duel natijasi | G‘olib, XP/tanga, revansh | — | — |
| 17 | Turnir | Keyingi shanba sanog‘i, ro‘yxatdan o‘tish, natijalar | “Hozir turnir yo‘q” | Bloklangan |
| 18 | Reyting | Kesim tablari (sinf/maktab/tuman/viloyat/respublika), haftalik/umumiy, top 100 + o‘z o‘rni ±2 | “Bu hafta hali hech kim o‘ynamadi” | Oxirgi kesh + “yangilanmagan” belgisi |
| 19 | Liga | Bronza…Olmos, 30 kishi, ko‘tarilish/tushish chiziqlari | “Ligaga birinchi o‘yindan keyin qo‘shilasiz” | Kesh |
| 20 | Do‘kon | Kiyim, fon, uy hayvoni; narx; sotib olingan belgisi | — | Faqat ko‘rish, xarid server orqali |
| 21 | Nishonlar | 16 nishon, ochilgan/yopiq, shart | Hammasi yopiq ko‘rinishda | ishlaydi |
| 22 | Profil | Avatar, daraja, statistika, nishonlar | — | Kesh |
| 23 | Sozlamalar | Til, ovoz, tebranish, qorong‘i rejim, rang belgilar, ota-ona bo‘limi | — | ishlaydi |
| 24 | Ota-ona darvozasi | Kattalar uchun misol (masalan 14 × 6) | — | ishlaydi |
| 25 | Ota-ona paneli | Haftalik hisobot, vaqt limiti, onlayn ruxsatlar, ma’lumotni o‘chirish | “Hali hisobot yo‘q” | Kesh |
| 26 | O‘qituvchi kirishi | Email + kod | — | “Internet kerak” |
| 27 | O‘qituvchi paneli | Sinflar, yangi sinf, kod | “Birinchi sinfingizni yarating” | Kesh |
| 28 | Sinf tafsiloti | O‘quvchilar (taxallus), natijalar, mavzu bo‘yicha zaif joylar | “Kodni o‘quvchilarga bering” | Kesh |
| 29 | Topshiriq berish | Mavzu, o‘yin, muddat | — | Bloklangan |
| 30 | Maxfiylik / o‘chirish | Siyosat matni, o‘chirishni tasdiqlash | — | Matn lokal |

## 3. Bosh ekran va o‘yin ekrani o‘lchamlari

- Tugma balandligi ≥ 56 dp, 1–4-sinf rejimida 72 dp va shrift 1,25×.
- Javob tugmalari 2×2 to‘r, orasida 16 dp.
- Rang ko‘rmaydiganlar uchun: to‘g‘ri javob ✓ belgisi + “To‘g‘ri” matni, xato ✕ + “Yana urinib ko‘ring”; faqat rangga tayanilmaydi.
- To‘g‘ri javobda yulduz sachrash animatsiyasi (≈600 ms), xatoda boyqush “rag‘batlantiryapti” holatida pastdan chiqadi.
- Kamroq harakat sozlamasi yoqilsa animatsiyalar o‘chadi.
