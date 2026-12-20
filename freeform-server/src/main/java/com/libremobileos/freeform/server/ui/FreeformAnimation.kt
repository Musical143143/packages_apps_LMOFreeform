package com.libremobileos.freeform.server.ui

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.view.animation.PathInterpolator
import kotlin.math.roundToInt

object FreeformAnimation {
    // Decelerating curve that settles smoothly, close to the HyperOS window motion feel.
    val SETTLE_INTERPOLATOR = PathInterpolator(0.2f, 0f, 0f, 1f)

    fun moveInScreenAnimator(window: FreeformWindow, x: Int, y: Int, durationMs: Long): ValueAnimator {
        val startX = window.windowParams.x
        val startY = window.windowParams.y
        return ValueAnimator.ofFloat(0f, 1f).apply {
            duration = durationMs
            interpolator = SETTLE_INTERPOLATOR
            addUpdateListener {
                val progress = it.animatedFraction
                window.setWindowPosition(
                    startX + ((x - startX) * progress).roundToInt(),
                    startY + ((y - startY) * progress).roundToInt(),
                )
            }
        }
    }

    fun toFullScreen(window: FreeformWindow, dur: Long, listener: Animator.AnimatorListener) {
        val layout = window.freeformWindowView ?: window.freeformLayout ?: return
        val content = window.freeformLayout ?: return
        
        AnimatorSet().apply {
            play(
                ValueAnimator.ofInt(window.windowParams.x, 0).apply {
                    addUpdateListener {
                        window.windowManager.updateViewLayout(
                            layout,
                            window.windowParams.apply {
                                x = it.animatedValue as Int
                            }
                        )
                    }
                }
            )
            duration = dur
            start()
        }
        AnimatorSet().apply {
            play(
                ValueAnimator.ofInt(window.windowParams.y, 0).apply {
                    addUpdateListener {
                        window.windowManager.updateViewLayout(
                            layout,
                            window.windowParams.apply {
                                y = it.animatedValue as Int
                            }
                        )
                    }
                }
            )
            duration = dur
            start()
        }
        AnimatorSet().apply {
            play(
                ValueAnimator.ofInt(window.freeformConfig.width, window.defaultDisplayWidth).apply {
                    addUpdateListener {
                        content.layoutParams = content.layoutParams.apply {
                            width = it.animatedValue as Int
                        }
                    }
                }
            )
            duration = dur
            start()
        }
        AnimatorSet().apply {
            play(
                ValueAnimator.ofInt(window.freeformConfig.height, window.defaultDisplayHeight).apply {
                    addUpdateListener {
                        content.layoutParams = content.layoutParams.apply {
                            height = it.animatedValue as Int
                        }
                    }
                }
            )
            duration = dur
            start()
        }.addListener(listener)
    }
}
