package com.example.hearing.screens.test.domain

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import com.example.hearing.ext.intToDigitIntArray
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

interface PlayAudioUseCase {
    suspend operator fun invoke(noise: String, triplet: Int): Result<Unit>
}

class PlayAudioUseCaseImpl(private val context: Context) : PlayAudioUseCase {
    override suspend operator fun invoke(noise: String, triplet: Int): Result<Unit> {
        val noiseResName = "noise_$noise"
        val pkg = context.packageName
        val noiseResId = context.resources.getIdentifier(noiseResName, "raw", pkg)
        var noisePlayer: MediaPlayer?

        return runCatching {
            noisePlayer = MediaPlayer.create(context, noiseResId)
            noisePlayer?.isLooping = true
            noisePlayer?.start()

            triplet.intToDigitIntArray().getOrNull()?.let {
                playTripletAudio(it).onFailure {
                    Log.w(this.javaClass.simpleName, "Error playing triplet audio: ${it.message}")
                }
                noisePlayer?.cleanUp()
                Result.success(Unit)
            } ?: noisePlayer?.cleanUp()
            Result.failure<Throwable>(Throwable("Unable to play triplet audio"))
        }
    }

    private fun MediaPlayer.cleanUp() {
        if (this.isPlaying) this.stop()
        this.release()
    }

    private suspend fun playTripletAudio(intArr: IntArray) : Result<Unit>{
        runCatching {
            intArr.forEach {
                val digitResName = "n${it}"
                val digitResId = context.resources.getIdentifier(digitResName, "raw", context.packageName)
                digitResId.takeIf { id ->
                    id != 0
                }.apply {
                    playRawAndAwaitCompletion(context, digitResId)
                    delay(250L)
                } ?: run {
                    // digit resource not found
                    return Result.failure(Throwable("Digit resource not found: $digitResName"))
                }
            }
        }
        return Result.success(Unit)
    }

    private suspend fun playRawAndAwaitCompletion(context: Context, resId: Int) = suspendCancellableCoroutine<Unit> { cont ->
        MediaPlayer.create(context, resId)?.let { mp ->
            runCatching {
                mp.setOnCompletionListener {
                    mp.release()
                    if (cont.isActive) cont.resume(Unit)
                }

                mp.start()

                cont.invokeOnCancellation {
                    if (mp.isPlaying) mp.stop()
                    mp.release()
                }
            }.onFailure {
                cont.resume(Unit)
                return@suspendCancellableCoroutine
            }

        } ?: run {
            cont.resume(Unit)
            return@suspendCancellableCoroutine
        }
    }
}