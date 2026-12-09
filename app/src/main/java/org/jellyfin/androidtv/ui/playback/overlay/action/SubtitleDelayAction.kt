package org.jellyfin.androidtv.ui.playback.overlay.action

import android.app.AlertDialog
import android.content.Context
import android.view.View
import android.widget.Toast
import org.jellyfin.androidtv.R
import org.jellyfin.androidtv.ui.playback.PlaybackController
import org.jellyfin.androidtv.ui.playback.SubtitleDelay
import org.jellyfin.androidtv.ui.playback.overlay.CustomPlaybackTransportControlGlue
import org.jellyfin.androidtv.ui.playback.overlay.VideoPlayerAdapter
import java.util.Locale

/** Player action to shift subtitles earlier/later, from -5 s to +5 s in 0.25 s steps. */
class SubtitleDelayAction(
	context: Context,
	customPlaybackTransportControlGlue: CustomPlaybackTransportControlGlue,
) : CustomAction(context, customPlaybackTransportControlGlue) {
	private val steps: List<Long> = (-20..20).map { it * 250L }
	private var dialog: AlertDialog? = null

	init {
		initializeWithIcon(R.drawable.ic_time)
	}

	override fun handleClickAction(
		playbackController: PlaybackController,
		videoPlayerAdapter: VideoPlayerAdapter,
		context: Context,
		view: View,
	) {
		dismissPopup()
		videoPlayerAdapter.leanbackOverlayFragment.setFading(false)

		val labels = steps.map { formatDelay(context, it) }.toTypedArray()
		val current = steps.indexOf(SubtitleDelay.delayMs).takeIf { it >= 0 } ?: steps.indexOf(0L)

		dialog = AlertDialog.Builder(context)
			.setTitle(R.string.lbl_subtitle_delay)
			.setSingleChoiceItems(labels, current) { d, which ->
				SubtitleDelay.delayMs = steps[which]
				Toast.makeText(context, "${context.getString(R.string.lbl_subtitle_delay)}: ${labels[which]}", Toast.LENGTH_SHORT).show()
				d.dismiss()
			}
			.setNegativeButton(R.string.lbl_cancel, null)
			.setOnDismissListener {
				videoPlayerAdapter.leanbackOverlayFragment.setFading(true)
				dialog = null
			}
			.show()
	}

	private fun formatDelay(context: Context, ms: Long): String {
		if (ms == 0L) return "0 s"
		val seconds = String.format(Locale.getDefault(), "%+.2f s", ms / 1000.0)
		val hint = if (ms > 0) context.getString(R.string.lbl_subtitle_delay_later) else context.getString(R.string.lbl_subtitle_delay_earlier)
		return "$seconds ($hint)"
	}

	fun dismissPopup() {
		dialog?.dismiss()
	}
}
