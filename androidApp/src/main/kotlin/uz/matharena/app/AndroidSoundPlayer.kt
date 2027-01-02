package uz.matharena.app

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import uz.matharena.core.audio.SoundEffect
import uz.matharena.core.audio.SoundPlayer

/**
 * Qisqa ovozlar — [SoundPool] (oldindan yuklanadi, kechikishsiz), fon musiqasi — halqadagi [MediaPlayer].
 * Fayllar `res/raw` da (`tools/audio/make_sounds.py` bilan yaratilgan).
 */
class AndroidSoundPlayer(context: Context) : SoundPlayer {
    private val appContext = context.applicationContext
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    private val pool = SoundPool.Builder().setMaxStreams(MAX_STREAMS).setAudioAttributes(attributes).build()
    private val loaded = mutableSetOf<Int>()
    private val ids: Map<SoundEffect, Int>
    private var music: MediaPlayer? = null

    init {
        pool.setOnLoadCompleteListener { _, sampleId, status -> if (status == 0) loaded += sampleId }
        ids = mapOf(
            SoundEffect.CORRECT to pool.load(appContext, R.raw.sfx_correct, 1),
            SoundEffect.WRONG to pool.load(appContext, R.raw.sfx_wrong, 1),
            SoundEffect.SUCCESS to pool.load(appContext, R.raw.sfx_success, 1),
            SoundEffect.CELEBRATE to pool.load(appContext, R.raw.sfx_celebrate, 1),
        )
    }

    override fun play(effect: SoundEffect) = play(effect, pitch = 1f)

    override fun play(effect: SoundEffect, pitch: Float) {
        val id = ids[effect] ?: return
        // Hali yuklanmagan ovoz o'tkazib yuboriladi (ilova endi ochilgan bo'lsa).
        val rate = pitch.coerceIn(0.8f, 1.5f)
        if (id in loaded) pool.play(id, EFFECT_VOLUME, EFFECT_VOLUME, 1, 0, rate)
    }

    override fun startMusic() {
        val player = music ?: MediaPlayer.create(appContext, R.raw.music_calm)?.apply {
            isLooping = true
            setVolume(MUSIC_VOLUME, MUSIC_VOLUME)
        }?.also { music = it } ?: return
        if (!player.isPlaying) player.start()
    }

    override fun stopMusic() {
        music?.let { if (it.isPlaying) it.pause() }
    }

    private companion object {
        const val MAX_STREAMS = 4
        const val EFFECT_VOLUME = 0.8f
        const val MUSIC_VOLUME = 0.35f
    }
}
