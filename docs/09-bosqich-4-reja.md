# 4-bosqich rejasi: Aql mashqlari (tasdiq kutilmoqda)

Buyurtmachi qarori (2026-12-27): do‘kon va boyqush do‘st **qilinmaydi**. Ilovaning maqsadi bolaning aqliy hisobi, xotirasi, diqqati va mantiqini kuchaytirish.

Hammasi telefonda, internetsiz ishlaydi. Har mashq bolaning darajasiga moslashadi: to‘g‘ri javoblardan keyin topshiriq qiyinlashadi, xatolardan keyin yengillashadi.

Ikki qismga bo‘linadi, har qismdan keyin CI va tasdiq.

## 4a: Aqliy hisob va xotira

### Aqliy hisob (Anzan)

- Ekranda sonlar birma-bir chiqib, o‘chib boradi, bola ularni xayolda qo‘shib boradi (keyinroq ayirish ham qo‘shiladi). Oxirida yig‘indini kiritadi.
- Qiyinlik uch narsa bilan o‘sadi: sonlar soni (3 → 15), xona soni (1 → 3 xonali) va tezlik (har son 1,5 soniyadan 0,4 soniyagacha ko‘rinadi).
- Xato qilinsa, sonlar qatori yechimi bilan qayta ko‘rsatiladi.

### Tez hisoblash usullari

Har usul “Bilib ol” kartochkalari va mashqdan iborat. Usullar:

- 11 ga ko‘paytirish;
- 5 ga ko‘paytirish (10 ga ko‘paytirib, 2 ga bo‘lish);
- 9 ga ko‘paytirish;
- yaxlitlab hisoblash (49 + 27 = 50 + 27 − 1);
- 5 bilan tugaydigan sonning kvadrati;
- 10 gacha to‘ldirish.

Ular sinf bo‘yicha ochiladi.

### Xotira

| Mashq | Nima qilinadi | Qiyinlashishi |
| --- | --- | --- |
| Sonlar zanjiri | Sonlar qatori ko‘rsatiladi, yashiriladi, bola qaytarib teradi. Yuqori bosqichda teskari tartibda teradi | Har to‘g‘ri javobda qator 1 taga uzayadi (3 dan boshlab) |
| Yonib o‘chgan kataklar | Jadvalda bir nechta katak bir zum yonadi, bola o‘shalarni bosadi | 3×3 jadvaldan 6×6 gacha, kataklar 3 dan 12 gacha |

## 4b: Diqqat, mantiq va kunlik miya mashqi

### Diqqat va tezlik

| Mashq | Nima qilinadi |
| --- | --- |
| Schulte jadvali | 3×3, 4×4 yoki 5×5 jadvalda aralash sonlarni 1 dan boshlab tartib bilan tez bosish. Vaqt va shaxsiy rekord ko‘rsatiladi |
| Rang va so‘z | So‘z boshqa rangda yozilgan (masalan, “QIZIL” ko‘k rangda). Bola so‘zning **rangini** tanlaydi. Bu diqqatni boshqarishni mashq qildiradi |

### Mantiq (IQ masalalari)

| Mashq | Nima qilinadi |
| --- | --- |
| Naqshni davom ettir | 3×3 rasmli jadvalda oxirgi katak bo‘sh. Shakllar soni, rangi yoki burilishi qatordan qatorga qoida bo‘yicha o‘zgaradi. Bola 4 variantdan to‘g‘risini tanlaydi |
| Ortiqchasini top | 4–5 ta shakl yoki son ichidan qoidaga to‘g‘ri kelmaydiganini topish |
| Xayolda aylantir | Shakl berilgan, variantlardan uning burilgan ko‘rinishini topish. Ko‘zgudagi aksi bo‘lgan variant tuzoq bo‘ladi |
| O‘xshatish | A B ga qanday bo‘lsa, C ... ga shunday (shakllar va sonlar bilan) |

Har masala generator bilan yasaladi va yagona to‘g‘ri javobi bor-yo‘qligi tekshiriladi.

### Kunlik miya mashqi

- Bosh ekranda “Bugungi miya mashqi” tugmasi bor: 5–7 daqiqa, 4 bo‘limdan bittadan mashq (hisob, xotira, diqqat, mantiq).
- Har bo‘lim uchun bolaning **o‘z ko‘rsatkichi** bor: anzan tezligi, eslab qolgan sonlar soni, Schulte vaqti, mantiq darajasi.
- “Mening o‘sishim” ekranida oxirgi 30 kun grafigi va shaxsiy rekordlar ko‘rsatiladi. Bola faqat o‘zi bilan solishtiriladi.
- Mashqlar “Erkin o‘yinlar”da ham bor. Yo‘l xaritasining mantiq bekatlariga xotira va mantiq mashqlari qo‘shiladi.

## Halol eslatma

Bunday mashqlar aynan mashq qilingan ko‘nikmani (aqliy hisob, ishchi xotira, diqqat) yaxshilaydi. “IQ oshiradi” degan va’dani ilmiy jihatdan isbotlab bo‘lmaydi, shuning uchun Play Market matnida bunday va’da yozilmaydi.

## Mayda tuzatishlar (3-bosqichdan qolgan)

- O‘yin vaqtida telefonning “orqaga” tugmasi bosilsa: “O‘yindan chiqasizmi?” deb so‘raladi.
- Sozlamalarda “Harakatni kamaytirish” bandi bo‘ladi.

## Testlar

- Har generator (anzan, sonlar zanjiri, kataklar, Schulte, naqsh, ortiqchasi, aylantirish, o‘xshatish) uchun 1000 ta topshiriq yasaladi. Javob alohida yechuvchi bilan tekshiriladi va javob yagonaligi tasdiqlanadi.
- Moslashuv tekshiriladi: ketma-ket to‘g‘ri javoblardan keyin qiyinlashadi, xatolardan keyin yengillashadi.
- Shaxsiy rekordlar va 30 kunlik grafik ma’lumotlari tekshiriladi.
- Bazaga yangi `SkillScore` jadvali qo‘shiladi (mashq, kun, natija). 4 → 5 migratsiya testi bilan.
