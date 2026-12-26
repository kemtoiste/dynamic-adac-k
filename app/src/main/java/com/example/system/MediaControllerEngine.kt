package com.example.system

import android.content.Context
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.os.SystemClock
import android.view.KeyEvent
import com.example.data.ColorExtractor
import com.example.data.DefaultWaveformPeaks
import com.example.data.TrackInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Dual-mode lightweight media engine (no NotificationListenerService or storage permissions needed):
 * 1) Plays real user-picked local audio files via OpenDocument + MediaPlayer with ID3 metadata,
 *    album art dominant-color extraction, and a lightweight MediaExtractor waveform envelope.
 * 2) Sends real hardware media key events (Play/Pause/Next/Prev) and volume adjustments via
 *    AudioManager to external players such as Spotify, YouTube Music, or Samsung Music.
 */
class MediaControllerEngine(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var mediaPlayer: MediaPlayer? = null
    private var lastNonZeroVolume = 60

    private val _track = MutableStateFlow(TrackInfo())
    val track: StateFlow<TrackInfo> = _track.asStateFlow()

    private val _volumePercent = MutableStateFlow(readVolumePercent().also { if (it > 0) lastNonZeroVolume = it })
    val volumePercent: StateFlow<Int> = _volumePercent.asStateFlow()

    fun refreshExternalStatus() {
        val currentVol = readVolumePercent()
        if (_volumePercent.value != currentVol) {
            _volumePercent.value = currentVol
            if (currentVol > 0) lastNonZeroVolume = currentVol
        }

        val current = _track.value
        val activeLocal = mediaPlayer?.let {
            runCatching { it.isPlaying }.getOrDefault(false)
        } ?: false

        if (current.isLocalFile) {
            val pos = mediaPlayer?.let { runCatching { it.currentPosition.toLong() }.getOrDefault(current.positionMs) }
                ?: current.positionMs
            val dur = mediaPlayer?.let { runCatching { it.duration.toLong() }.getOrDefault(current.durationMs) }
                ?: current.durationMs
            _track.value = current.copy(
                isPlaying = activeLocal,
                positionMs = pos.coerceAtLeast(0L),
                durationMs = dur.coerceAtLeast(0L),
                isExternalActive = false,
            )
        } else {
            val extPlaying = runCatching { audioManager.isMusicActive }.getOrDefault(false)
            if (current.isExternalActive != extPlaying || current.isPlaying != extPlaying) {
                _track.value = current.copy(
                    title = if (extPlaying) "Medya Oynatılıyor" else "Müzik Bekleniyor",
                    artist = if (extPlaying) "Dış oynatıcı aktif" else "Dosya seç veya oynatıcıyı yönet",
                    isPlaying = extPlaying,
                    isExternalActive = extPlaying,
                )
            }
        }
    }

    fun loadLocalAudio(uri: Uri): Boolean {
        releasePlayer()
        val retriever = MediaMetadataRetriever()
        var title = "Seçilen Ses"
        var artist = "Yerel Dosya"
        var artBitmap: android.graphics.Bitmap? = null
        var dominantColor: androidx.compose.ui.graphics.Color? = null
        var duration = 0L

        try {
            retriever.setDataSource(context, uri)
            title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.takeIf { it.isNotBlank() } ?: title
            artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?.takeIf { it.isNotBlank() } ?: artist
            duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            val artBytes = retriever.embeddedPicture
            if (artBytes != null && artBytes.isNotEmpty()) {
                val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                artBitmap = BitmapFactory.decodeByteArray(artBytes, 0, artBytes.size, opts)
                if (artBitmap != null) {
                    dominantColor = ColorExtractor.extractDominantColor(artBitmap)
                }
            }
        } catch (_: Throwable) {
        } finally {
            runCatching { retriever.release() }
        }

        val peaks = extractWaveformPeaks(uri, bucketCount = 36)

        return try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(context, uri)
                prepare()
                start()
                setOnCompletionListener {
                    _track.value = _track.value.copy(isPlaying = false, positionMs = 0L)
                }
            }
            mediaPlayer = player
            _track.value = TrackInfo(
                title = title,
                artist = artist,
                durationMs = player.duration.toLong().coerceAtLeast(duration),
                positionMs = 0L,
                isPlaying = true,
                isLocalFile = true,
                isExternalActive = false,
                albumArt = artBitmap,
                dominantColor = dominantColor,
                waveformPeaks = peaks,
            )
            true
        } catch (_: Throwable) {
            releasePlayer()
            false
        }
    }

    /**
     * Ultra-lightweight pure-Kotlin audio energy envelope extractor using MediaExtractor.
     * Samples frame sizes across the track duration (zero RECORD_AUDIO permission needed).
     */
    private fun extractWaveformPeaks(uri: Uri, bucketCount: Int): List<Float> {
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(context, uri, null)
            var audioTrack = -1
            var durationUs = 0L
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    audioTrack = i
                    durationUs = if (fmt.containsKey(MediaFormat.KEY_DURATION)) {
                        fmt.getLong(MediaFormat.KEY_DURATION)
                    } else 0L
                    break
                }
            }
            if (audioTrack < 0 || durationUs <= 0L) return DefaultWaveformPeaks
            extractor.selectTrack(audioTrack)

            val peaks = FloatArray(bucketCount)
            val counts = IntArray(bucketCount)
            val stepUs = (durationUs / bucketCount).coerceAtLeast(1L)

            // Fast seek-sampling at 3 points per bucket keeps extraction near-instant even for long songs
            for (b in 0 until bucketCount) {
                val baseTime = b * stepUs
                var sum = 0f
                var samples = 0
                for (sub in 0..2) {
                    val targetUs = baseTime + (sub * stepUs / 3L)
                    extractor.seekTo(targetUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
                    val sz = extractor.sampleSize
                    if (sz > 0) {
                        sum += sz.toFloat()
                        samples++
                    }
                }
                if (samples > 0) {
                    peaks[b] = sum / samples
                    counts[b] = samples
                }
            }

            val maxVal = peaks.maxOrNull() ?: 0f
            val minVal = peaks.filter { it > 0f }.minOrNull() ?: 0f
            if (maxVal <= minVal) return DefaultWaveformPeaks

            val span = (maxVal - minVal).coerceAtLeast(1f)
            peaks.map { raw ->
                if (raw <= 0f) 0.14f
                else (0.12f + ((raw - minVal) / span) * 0.88f).coerceIn(0.08f, 1f)
            }
        } catch (_: Throwable) {
            DefaultWaveformPeaks
        } finally {
            runCatching { extractor.release() }
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer
        if (player != null && _track.value.isLocalFile) {
            runCatching {
                if (player.isPlaying) {
                    player.pause()
                    _track.value = _track.value.copy(isPlaying = false)
                } else {
                    player.start()
                    _track.value = _track.value.copy(isPlaying = true)
                }
            }
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            val nextPlaying = !_track.value.isPlaying
            _track.value = _track.value.copy(
                isPlaying = nextPlaying,
                title = if (nextPlaying) "Medya Oynatılıyor" else "Duraklatıldı",
                artist = "Dış oynatıcı kontrolü",
            )
        }
    }

    fun skipNext() {
        if (_track.value.isLocalFile) {
            val dur = _track.value.durationMs
            if (dur > 0) {
                val target = ((_track.value.positionMs + 10_000L).coerceAtMost(dur)).toFloat() / dur.toFloat()
                seekToFraction(target)
            }
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        }
    }

    fun skipPrevious() {
        if (_track.value.isLocalFile) {
            val dur = _track.value.durationMs
            if (dur > 0) {
                val target = ((_track.value.positionMs - 10_000L).coerceAtLeast(0L)).toFloat() / dur.toFloat()
                seekToFraction(target)
            }
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
    }

    fun seekToFraction(fraction: Float) {
        val player = mediaPlayer ?: return
        val dur = runCatching { player.duration }.getOrDefault(0)
        if (dur > 0) {
            val target = (dur * fraction.coerceIn(0f, 1f)).toInt()
            runCatching { player.seekTo(target) }
            _track.value = _track.value.copy(positionMs = target.toLong())
        }
    }

    fun setVolumePercent(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        if (clamped > 0) lastNonZeroVolume = clamped
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = ((clamped / 100f) * max).toInt().coerceIn(0, max)
        runCatching {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
        _volumePercent.value = clamped
    }

    fun toggleMute() {
        if (_volumePercent.value > 0) {
            lastNonZeroVolume = _volumePercent.value
            setVolumePercent(0)
        } else {
            setVolumePercent(lastNonZeroVolume.coerceAtLeast(35))
        }
    }

    fun clearLocalTrack() {
        releasePlayer()
        _track.value = TrackInfo()
        refreshExternalStatus()
    }

    fun releasePlayer() {
        mediaPlayer?.let {
            runCatching { it.stop() }
            runCatching { it.release() }
        }
        mediaPlayer = null
    }

    private fun readVolumePercent(): Int {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return ((cur * 100f) / max).toInt().coerceIn(0, 100)
    }

    private fun dispatchMediaKey(keyCode: Int) {
        val time = SystemClock.uptimeMillis()
        runCatching {
            audioManager.dispatchMediaKeyEvent(KeyEvent(time, time, KeyEvent.ACTION_DOWN, keyCode, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(time, time + 10, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }
}
