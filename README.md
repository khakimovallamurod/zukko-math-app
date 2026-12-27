# Zukko Matematika

1–11-sinf o‘quvchilari uchun matematik o‘yin ilovasi (Kotlin Multiplatform, Compose Multiplatform, Android).

Reja va qarorlar: [docs/00-reja.md](docs/00-reja.md) · Ekranlar: [docs/01-ekran-xaritasi.md](docs/01-ekran-xaritasi.md) · Ma’lumotlar modeli: [docs/02-malumotlar-modeli.md](docs/02-malumotlar-modeli.md)

## Modullar

| Modul | Vazifasi |
| --- | --- |
| `core` | Umumiy turlar, MVI bazasi, vaqt, repozitoriy interfeyslari |
| `core:database` | SQLDelight: offline profil va natijalar |
| `design-system` | Ranglar, Nunito, komponentlar, rasmlar, 3 tildagi matnlar |
| `game-engine` | `Game` interfeysi, savol generatorlari, ball qoidalari, moslashuvchan qiyinlik |
| `games` | O‘yinlar (hozircha Tezkor hisob) |
| `app` | Navigatsiya, onboarding, bosh ekran, sozlamalar, Koin |
| `androidApp` | Android ilova |

## Build

JDK 17+ va Android SDK kerak.

```bash
./gradlew jvmTest                       # barcha unit testlar
./gradlew :androidApp:assembleDebug     # APK
```

GitHub Actions har push’da testlarni ishga tushiradi va debug APK’ni artefakt sifatida saqlaydi.

## Rasmlar

Manba SVG’lar `design/svg/` da. Compose uchun vector XML’ga aylantirish:

```bash
python3 tools/svg2vector.py design/svg design-system/src/commonMain/composeResources/drawable
python3 tools/svg2vector.py design/launcher androidApp/src/main/res/drawable
```

Ikkinchi buyruqdan keyin `ic_launcher_foreground.xml` dagi o‘lchamni 108dp ga qo‘ying (adaptive icon).

Shrift: Nunito, SIL Open Font License 1.1 (`design-system/src/commonMain/composeResources/font/OFL-nunito.txt`).

## Muallif va mualliflik huquqi

© 2026 Khakimov Allamurod. Barcha huquqlar himoyalangan.

Ilovadagi ovozlar va fon musiqasi `tools/audio/make_sounds.py` bilan noldan sintez qilingan, rasmlar `design/svg` da loyiha uchun chizilgan. Tashqi ovoz yoki rasm namunalari ishlatilmagan.
