# Ma’lumotlar modeli

Server: PostgreSQL (asosiy), Redis (reyting). Klient: SQLDelight (offline kesh va sinxronlanmagan natijalar navbati).
Barcha vaqtlar UTC’da saqlanadi; haftalik chegaralar `Asia/Tashkent` bo‘yicha hisoblanadi.

## 1. ER diagramma

```mermaid
erDiagram
    Region ||--o{ District : ""
    District ||--o{ School : ""
    School ||--o{ User : "o‘quvchi"
    School ||--o{ Classroom : ""
    User ||--o{ Classroom : "o‘qituvchi"
    Classroom ||--o{ ClassroomMember : ""
    User ||--o{ ClassroomMember : ""
    Classroom ||--o{ Assignment : ""
    User ||--o| ParentConsent : ""
    Topic ||--o{ Question : ""
    User ||--o{ GameSession : ""
    GameSession ||--o{ Answer : ""
    Question |o--o{ Answer : "bazadan bo‘lsa"
    User ||--o{ XpLedger : ""
    User ||--o{ CoinLedger : ""
    User ||--o{ UserBadge : ""
    Badge ||--o{ UserBadge : ""
    User ||--o{ Purchase : ""
    ShopItem ||--o{ Purchase : ""
    Duel ||--|{ DuelParticipant : "2 ta"
    DuelParticipant }o--o| GameSession : ""
    Tournament ||--o{ TournamentEntry : ""
    TournamentEntry }o--|| GameSession : ""
    User ||--o{ LeaderboardEntry : ""
    League ||--o{ LeaderboardEntry : ""
```

Promptdagi 13 jadvalga quyidagilarni qo‘shdim (ularsiz talablar bajarilmaydi): `Region`, `District`, `School`, `ClassroomMember`, `Assignment`, `ParentConsent`, `UserBadge`, `ShopItem`, `DuelParticipant`, `TournamentEntry`, `League`.

## 2. Jadvallar

### User
| Ustun | Tur | Izoh |
| --- | --- | --- |
| id | UUID PK | |
| role | enum STUDENT, TEACHER, PARENT, ADMIN | |
| nickname | varchar(20) unique | Faqat taxallus. Taqiqlangan so‘zlar filtri |
| avatar_id | smallint | 12 hayvondan biri |
| equipped_items | jsonb | Kiyim, fon, uy hayvoni |
| grade | smallint 1..11, null | O‘quvchi uchun |
| school_id | FK School, null | Ro‘yxatdan tanlanadi |
| locale | enum uz, ru, en | |
| level | int | Kesh; haqiqiy manba `XpLedger` yig‘indisi |
| xp_total, coins_balance | int | Kesh, ledger bilan bir tranzaksiyada yangilanadi |
| streak_days, streak_last_day, streak_freeze_week | int, date, date | 7 kunda 1 kun o‘tkazish |
| login_email_hash | varchar null | Faqat o‘qituvchi/ota-ona. Bola uchun email yo‘q |
| created_at, deleted_at | timestamptz | O‘chirish: 30 kun ichida to‘liq tozalanadi |

### ParentConsent
child_id FK, parent_email_hash, consent_version, online_allowed bool, daily_limit_minutes int null, granted_at, revoked_at.

### Region / District / School
id, name_uz, name_ru, name_en, parent FK. Admin panel orqali to‘ldiriladi.

### Classroom / ClassroomMember / Assignment
- Classroom: id, teacher_id, school_id, grade, name, join_code char(6) unique, created_at.
- ClassroomMember: classroom_id, student_id, joined_at (PK ikkalasi).
- Assignment: id, classroom_id, topic_id, game_id, question_count, due_at.

### Topic
id, grade, code (`g7.linear_eq`), title_uz/ru/en, order, generator_key null (generator bo‘lsa), map_world (forest/mountain/sea/space).

### Question (faqat matnli masalalar va inson tekshirgan savollar)
| Ustun | Tur | Izoh |
| --- | --- | --- |
| id | UUID | |
| topic_id | FK | |
| difficulty | enum EASY, MEDIUM, HARD | |
| kind | enum CHOICE, NUMBER, FRACTION, MULTI_NUMBER, EXPRESSION | |
| body_uz/ru/en | text | |
| answer | jsonb | Masalan `{"type":"fraction","n":5,"d":8}` |
| solution_steps | jsonb | Bosqichma-bosqich tushuntirish (3 tilda) |
| status | enum DRAFT, REVIEWED, PUBLISHED, ARCHIVED | Faqat PUBLISHED ilovaga chiqadi |
| reviewed_by, reviewed_at | | Inson tekshiruvi |

Hisob savollari bazada saqlanmaydi: generator `(topic, difficulty, seed)` dan yaratadi; `Answer` ichida seed va savol matni saqlanadi.

### GameSession
id, user_id, game_id, mode (PRACTICE, TEST, DAILY, ADVENTURE, DUEL, TOURNAMENT, BOSS), topic_id, difficulty_start, seed, started_at, finished_at, duration_ms, correct_count, total_count, source (ONLINE, OFFLINE_SYNCED), is_ranked bool (offline → false), client_session_id (takroriy sinxronni oldini olish uchun unique).

### Answer
id, session_id, idx, question_id null, generated_payload jsonb null, user_answer jsonb, is_correct, time_left_ms, time_total_ms, difficulty, answered_at (server vaqti, duel/turnirda).

### XpLedger / CoinLedger (faqat qo‘shiladi, o‘zgartirilmaydi)
id, user_id, amount (int, tangada xarid uchun manfiy), reason (ANSWER, SPEED, COMBO5, DAILY, DUEL_WIN, DUEL_DRAW, STREAK7, PURCHASE, ADMIN_ADJUST), ref_id (session/duel/purchase), topic_id null, created_at.

### Badge / UserBadge
- Badge: id, code (`first_step`, `lightning`, `patient`, `logic_master`…), condition jsonb, icon.
- UserBadge: user_id, badge_id, earned_at.

### ShopItem / Purchase
- ShopItem: id, kind (CLOTHING, BACKGROUND, PET), price_coins, asset_key, active.
- Purchase: id, user_id, item_id, price_paid, created_at. Unique (user_id, item_id). Haqiqiy pul yo‘q.

### Duel / DuelParticipant
- Duel: id, kind (RANDOM, FRIEND_CODE, CLASS_BATTLE), friend_code char(6) null, seed, grade, status (WAITING, ACTIVE, FINISHED, CANCELLED), started_at, finished_at.
- DuelParticipant: duel_id, user_id null, is_bot bool, session_id, score, result (WIN, LOSE, DRAW).

Sinf jangi: ikkita `Classroom` o‘rtasida, natija = har sinf o‘quvchilari o‘rtacha balli (ishtirokchi soni ta’sir qilmaydi). Alohida `ClassBattle` jadvali 4-bosqichda qo‘shiladi.

### Tournament / TournamentEntry
- Tournament: id, kind (WEEKLY, OLYMPIAD_QUALIFIER, OLYMPIAD_FINAL), grade, starts_at, ends_at, question_count (20), duration_sec (900), seed.
- TournamentEntry: tournament_id, user_id, session_id, score, time_ms, rank, certificate_url null.

### League / LeaderboardEntry
- League: id, tier (BRONZE, SILVER, GOLD, DIAMOND), grade, week_start, size ≤ 30.
- LeaderboardEntry: user_id, week_start, league_id, grade, school_id, district_id, region_id, weekly_xp, time_spent_ms, final_rank, outcome (PROMOTED, STAYED, DEMOTED).

Redis: har kesim uchun ZSET, kalit `lb:{week}:{scope}:{scopeId}:g{grade}`. Teng ballda kam vaqt yuqorida turishi uchun ball = `weekly_xp * 10^9 + (10^9 − 1 − min(time_spent_s, 10^9 − 1))`. Dushanba 00:00 (Toshkent) da yangi hafta kalitlari boshlanadi, natijalar PostgreSQL’ga yoziladi.

## 3. Ball formulalari (serverda)

| Qoida | Formula |
| --- | --- |
| To‘g‘ri javob | XP: 10 / 15 / 25, tanga: 1 / 2 / 3 (oson/o‘rta/qiyin) |
| Xato javob | 0 (ayirilmaydi) |
| Tezlik bonusi | `floor(5 × time_left_ms / time_total_ms)`, faqat to‘g‘ri javobda, 0..5 |
| 5 ta ketma-ket | +20 XP, +5 tanga, har 5-chi ketma-ket to‘g‘rida |
| Kunlik topshiriq | +50 XP, +20 tanga, kuniga 1 marta |
| Duel | G‘alaba +40 XP +10 tanga, durang +20 XP +5 tanga |
| 7 kunlik streak | +150 XP +50 tanga, har 7-kunda |
| Daraja | n → n+1 uchun `100 × n` XP. n-darajaga yetish uchun jami `50 × n × (n−1)` XP |
| Mavzu limiti | Bir mavzudan kunlik XP 500 dan oshgach, keyingi XP `floor(xp × 0.2)` |
| Streak | Kun o‘ynalgan bo‘lsa +1. Bir kun o‘tkazilsa va shu ISO-haftada muzlatish ishlatilmagan bo‘lsa, streak saqlanadi |
| Moslashuvchan qiyinlik | Ketma-ket 5 to‘g‘ri → daraja +1 (maks. qiyin), ketma-ket 3 xato → −1 (min. oson), hisoblagichlar nolga |

Misol (darajalar): 1→2: 100 XP, 2→3: 200 XP; 8-darajaga yetish uchun jami 2800 XP.

## 4. Savol generatori

- Har mavzu uchun `QuestionGenerator` (`generate(difficulty, random): GeneratedQuestion`), javob va bosqichli yechim bilan birga.
- Har generatorga test: 1000 ta savol × 3 qiyinlik; tekshiriladi: javob to‘g‘riligi (mustaqil yechuvchi bilan), javob butun/qisqargan kasr, chalg‘ituvchi variantlar takrorlanmasligi va to‘g‘ri javobga teng emasligi, sinf chegarasi (1-sinf: natija ≤ 20 va manfiy emas va h.k.).
- Namunalar promptdagi jadvaldan olinadi (7 + 5 = 12, 3/8 + 1/4 = 5/8, 3x − 7 = 20 → x = 9 va h.k.) va unit test sifatida yoziladi.

## 5. Klient (SQLDelight)

`LocalProfile`, `CachedTopic`, `CachedQuestion` (PUBLISHED, offline uchun), `PendingSession` + `PendingAnswer` (sinxron navbati), `CachedLeaderboard`, `OwnedItem`, `LocalBadgeProgress`. Sinxronda server `client_session_id` bo‘yicha takrorni rad etadi va hisoblangan XP/tangani qaytaradi.

## 6. Noaniq joylar (tasdiqlang)

1. ~~**“XP 20 foizga tushadi”**~~: hal qilindi, 500 XP’dan keyin 20% beriladi.
2. ~~**Kombo bonusi**~~: hal qilindi — har 5-chi ketma-ket to‘g‘ri javobda (10 tasida 2 marta). Avval: 10 ta ketma-ket to‘g‘rida bonus ikkinchi marta beriladimi (har 5-chida) yoki faqat bir marta sessiyada?
3. **Duel tezlik bonusi**: duelda ham tezlik bonusi XP’ga qo‘shiladimi yoki faqat g‘olibni aniqlashda ishlatiladimi?
4. **Haftalik reyting nimaga asoslanadi**: shu haftadagi reytingli XP (offline va mashqdan tashqari)? Men “onlayn o‘ynalgan barcha rejimlardagi XP”ni taklif qilaman.
