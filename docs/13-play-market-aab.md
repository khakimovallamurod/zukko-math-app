# Play Market uchun AAB: yuklash kalitini yaratish

| Narsa | Qiymat |
| --- | --- |
| Paket nomi (Play Console’da “Package name”) | `uz.zukko.app` |
| Ilova nomi | Zukko Matematika |
| Versiya | `versionName` 0.1.0, `versionCode` = GitHub Actions run raqami (har yuklashda o‘sib boradi) |

AAB faylini Play Market faqat **yuklash kaliti** (upload key) bilan imzolangan holda qabul qiladi.

- Kalit maxfiy: u repoga yozilmaydi, parollar ham kodda yo‘q.
- CI kalitni GitHub Secrets’dan oladi, ish tugagach vaqtinchalik faylni o‘chirib tashlaydi.

## 1. Kalitni yaratish (bir marta)

Kompyuterda Java yo‘q, shuning uchun avval `keytool` dasturini o‘rnatish kerak:

```bash
sudo apt install openjdk-21-jdk-headless
```

Kalitni yarating. Fayl repodan **tashqarida**, uy papkangizda saqlanadi:

```bash
keytool -genkeypair -v -keystore ~/zukko-upload.jks -alias zukko -keyalg RSA -keysize 4096 -validity 10000
```

- Dastur parol so‘raydi. Kamida 8 belgili kuchli parol kiriting va uni yozib qo‘ying.
- Ism, tashkilot va shahar haqidagi savollarga istalgancha javob bering (masalan, “Khakimov Allamurod”, “Tashkent”, “UZ”).

Kalitni GitHub’ga qo‘yish uchun matnga aylantiring:

```bash
base64 -w0 ~/zukko-upload.jks > ~/zukko-upload.b64
```

## 2. GitHub Secrets’ga qo‘shish

1. github.com/khakimovallamurod/zukko-math-app sahifasini oching.
2. **Settings → Secrets and variables → Actions → New repository secret** ga kiring.
3. Quyidagi 4 ta secret’ni qo‘shing:

| Nomi | Qiymati |
| --- | --- |
| `ZUKKO_KEYSTORE_BASE64` | `~/zukko-upload.b64` faylining butun matni |
| `ZUKKO_KEYSTORE_PASSWORD` | Kalit yaratishda kiritgan parol |
| `ZUKKO_KEY_ALIAS` | `zukko` |
| `ZUKKO_KEY_PASSWORD` | Yana o‘sha parol (keytool alohida so‘ramagan bo‘lsa, bir xil bo‘ladi) |

Secret’larni qo‘shgach, `~/zukko-upload.b64` faylini o‘chirib tashlang:

```bash
rm ~/zukko-upload.b64
```

## 3. AAB’ni olish

Keyingi push’dan keyin yoki Actions sahifasida “Re-run all jobs” bosilganda CI qo‘shimcha ikkita fayl yig‘adi:

- `zukko-release-aab`: Play Console’ga yuklanadigan fayl;
- `zukko-release-apk`: xuddi shu release versiya, Play’ga yuklashdan oldin telefonda sinab ko‘rish uchun.

Release versiya kichraytirilgan (R8) holda yig‘iladi. Shuning uchun yuklashdan oldin release APK’ni telefonda bir marta to‘liq sinab ko‘ring.

## 4. Play Console

1. Play Console’da yangi ilova yarating, paket nomi `uz.zukko.app` bo‘ladi.
2. **Play App Signing**ni yoqing. Bunda ilovani imzolaydigan asosiy kalitni Google saqlaydi. Sizning kalitingiz faqat yuklash uchun ishlatiladi va yo‘qolsa, Google orqali tiklash mumkin.
3. `zukko-release-aab` ichidagi `.aab` faylni yuklang.

## Muhim

- `~/zukko-upload.jks` faylini va parolni xavfsiz joyda zaxiralang (fleshka yoki parol menejeri). Ularni hech kimga yubormang.
- Kalit faylini repoga qo‘shmang. `.gitignore` `*.keystore` fayllarni allaqachon chiqarib tashlaydi; `*.jks` ham qo‘shildi.
