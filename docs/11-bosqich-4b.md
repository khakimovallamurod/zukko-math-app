# 4b-bosqich hisoboti: Diqqat, mantiq, kunlik miya mashqi

Holat: **tasdiq kutilmoqda**. CI: 103 test (hammasi o‘tdi), debug APK yig‘ildi (run 52145460565).

## Nima qo‘shildi

“Aql mashqlari” bo‘limining tepasida endi **“Bugungi miya mashqi”** va **“Mening o‘sishim”** turadi, pastida 7 ta mashq.

| Mashq | Qanday ishlaydi | Natija |
| --- | --- | --- |
| Schulte jadvali | 3×3, 4×4 yoki 5×5 jadvalda aralash sonlarni 1 dan boshlab tartib bilan bosish. Sinfga mos o‘lcham taklif qilinadi: 1–2-sinf 3×3, 3–6-sinf 4×4, 7-sinfdan 5×5. Noto‘g‘ri bosilgan katak qizil bo‘ladi, jarima yo‘q, faqat vaqt ketadi | Vaqt; har o‘lcham uchun alohida rekord, kamroq yaxshiroq |
| Rang va so‘z | So‘z boshqa rangda yozilgan, bola so‘zning **rangini** tanlaydi. Davomiyligi 45 soniya, taxminan har 4 so‘zdan biri o‘z rangida yozilgan | To‘g‘ri javoblar minus xatolar |
| Mantiq masalalari | 8 ta masala, 4 turi aralash: naqshdagi bo‘sh katak, ortiqchasini topish, shaklni xayolda aylantirish (ko‘zgudagi aksi tuzoq bo‘ladi), o‘xshatish (A → B, C → ?). 9 daraja bor: 1–3 oson, 4–6 o‘rta, 7–9 qiyin. To‘g‘ri javobda daraja oshadi, xatoda tushadi | O‘tilgan eng yuqori daraja |

### Kunlik miya mashqi

Har kuni 4 ta qisqa mashq ketma-ket o‘ynaladi: Anzan (4 raund) → Sonlar zanjiri → Schulte → Mantiq (4 masala). Har mashq oxirida “Keyingi mashq” tugmasi bor. Oxirida boyqush tabriklaydi, bugungi kun “bajarildi” deb belgilanadi va mashq qilingan kunlar soni ko‘rsatiladi. Bir kunda bir necha marta o‘ynasa ham bitta kun hisoblanadi.

### Mening o‘sishim

Har mashq uchun rekord, oxirgi natija va **oxirgi 30 kunlik grafik** (har kunning eng yaxshi natijasi) ko‘rsatiladi. Vaqt o‘lchanadigan mashqlarda grafik teskari chiziladi, shuning uchun har doim “yuqoriga = yaxshiroq”. Bola faqat o‘zi bilan solishtiriladi. Faqat o‘ynalgan mashqlar ko‘rinadi.

### Yo‘l xaritasi va erkin o‘yinlar

- Har olamda bossdan oldin 2 ta yangi bekat bor:
  - **Yonib o‘chgan kataklar:** 1-darajadan 1 yulduz, 2-darajadan 2 yulduz, 4-darajadan 3 yulduz.
  - **Mantiq masalalari** (6 ta): to‘g‘ri javoblar 35% dan oshsa 1 yulduz, 60% dan oshsa 2, 85% dan oshsa 3.
- “Erkin o‘yinlar”ga 6 ta aql mashqi qo‘shildi.

### Harakatni kamaytirish

Sozlamalarda yangi band. Yoqilganda yulduz portlashi va ekranlar orasidagi o‘tish animatsiyasi o‘chadi.

## Mukofot

- Schulte: 3×3 — 15 XP, 4×4 — 20 XP, 5×5 — 25 XP.
- Rang va so‘z: har 4 ball uchun 1 daraja (eng ko‘pi 10), XP `10 + 5 × daraja`.
- Mantiq: `10 + 5 × daraja` XP. Mantiq masalalari “Mantiq ustasi” nishoniga hisoblanadi.

## Testlar

- 4 turdagi mantiq masalasi uchun har qiyinlikda 1000 tadan, jami 12 000 ta masala yaratiladi. Har birida generatordan **mustaqil yechuvchi** aynan bitta variant to‘g‘ri ekanini tasdiqlaydi.
- Qiyinlik ham tekshiriladi:
  - naqshda 1, 2 yoki 3 ta belgi o‘zgaradi;
  - aylantirishda shakl 4, 5 yoki 6 katakdan iborat, javob burilmagan shaklning o‘zi emas.
- Schulte jadvali har o‘lcham uchun 1000 ta: har biri 1..n² ning almashtirishi.
- Rang va so‘z 1000 ta: ketma-ket bir xil rang yo‘q, mos keladiganlar 10–40%.
- ViewModel’lar testlangan:
  - Schulte vaqti va “kamroq yaxshi” rekord;
  - Rang va so‘z bali va taymer;
  - Mantiqda daraja oshishi va bekat yulduzlari;
  - kunlik mashq kuniga bir marta belgilanishi;
  - o‘sish grafigi (30 kundan eskisi chiqmaydi).
- Baza 5 → 6 migratsiya testi va vaqt rekordlari testi bor.

## Hali qilinmagan yoki tekshirilmagan

- Ilova telefonda sinab ko‘rilmagan. Mantiq rasmlari, Schulte jadvali va grafik kichik ekranda ko‘rib chiqilishi kerak.
- “Rang va so‘z” rangni farqlay olmaydigan bolalar uchun qiyin. Bu mashqning tabiati, unga muqobil berilmagan.
- “Bugungi yo‘l” (yo‘l xaritasi) va “Bugungi miya mashqi” alohida-alohida. Bosh ekranga kunlik mashqning o‘zini chiqarish kerakmi, buni siz hal qilasiz.
