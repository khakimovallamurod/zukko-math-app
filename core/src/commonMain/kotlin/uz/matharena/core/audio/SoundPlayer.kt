package uz.matharena.core.audio

/** Qisqa ovozlar. Fayllar `tools/audio/make_sounds.py` bilan noldan sintez qilingan. */
enum class SoundEffect {
    /** To'g'ri javob: ikki yaltiroq nota. */
    CORRECT,

    /** Xato javob: yumshoq, qo'rqitmaydigan past nota. */
    WRONG,

    /** Natija ekrani: quvnoq arpejio. */
    SUCCESS,

    /** Zo'r natija yoki rekord: paqildoq va fanfara (konfetti bilan birga). */
    CELEBRATE,
}

/** Ovoz va fon musiqasi (Android'da SoundPool va MediaPlayer). */
interface SoundPlayer {
    fun play(effect: SoundEffect)

    /** Comboda balandroq ohangda chalish uchun (0.8..1.5 oralig'ida). */
    fun play(effect: SoundEffect, pitch: Float) = play(effect)

    /** Sokin fon musiqasi halqada chaladi; allaqachon chalinayotgan bo'lsa hech narsa qilmaydi. */
    fun startMusic()

    /** Musiqani to'xtatadi (pauza): keyingi [startMusic] davom ettiradi. */
    fun stopMusic()
}
