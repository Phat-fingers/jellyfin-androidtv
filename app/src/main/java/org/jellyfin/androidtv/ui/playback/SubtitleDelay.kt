package org.jellyfin.androidtv.ui.playback

import android.content.Context
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ForwardingRenderer
import androidx.media3.exoplayer.Renderer
import androidx.media3.exoplayer.text.TextOutput
import java.util.UUID

/**
 * User-chosen subtitle delay. Positive = subtitles shown later, negative = earlier.
 * Kept for the same movie/series (so the next episode keeps it) and reset for new content.
 */
object SubtitleDelay {
	@Volatile
	@JvmStatic
	var delayMs: Long = 0

	private var contentKey: UUID? = null

	@JvmStatic
	fun resetIfNewContent(key: UUID?) {
		if (key != contentKey) {
			contentKey = key
			delayMs = 0
		}
	}
}

/** Wraps a text renderer and shifts the time it renders at by [SubtitleDelay.delayMs]. */
@OptIn(UnstableApi::class)
class SubtitleDelayRenderer(renderer: Renderer) : ForwardingRenderer(renderer) {
	override fun render(positionUs: Long, elapsedRealtimeUs: Long) {
		super.render(positionUs - SubtitleDelay.delayMs * 1000, elapsedRealtimeUs)
	}
}

/** DefaultRenderersFactory whose text renderers honor [SubtitleDelay]. */
@OptIn(UnstableApi::class)
class SubtitleDelayRenderersFactory(context: Context) : DefaultRenderersFactory(context) {
	override fun buildTextRenderers(
		context: Context,
		output: TextOutput,
		outputLooper: Looper,
		extensionRendererMode: Int,
		out: ArrayList<Renderer>,
	) {
		val textRenderers = ArrayList<Renderer>()
		super.buildTextRenderers(context, output, outputLooper, extensionRendererMode, textRenderers)
		textRenderers.mapTo(out) { SubtitleDelayRenderer(it) }
	}
}
