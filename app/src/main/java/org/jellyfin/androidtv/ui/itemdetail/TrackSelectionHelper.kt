package org.jellyfin.androidtv.ui.itemdetail

import android.view.Gravity
import android.view.Menu
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import timber.log.Timber
import org.jellyfin.androidtv.R
import org.jellyfin.androidtv.ui.playback.VideoQueueManager
import org.jellyfin.sdk.model.api.BaseItemKind
import org.jellyfin.sdk.model.api.MediaSourceInfo
import org.jellyfin.sdk.model.api.MediaStream
import org.jellyfin.sdk.model.api.MediaStreamType
import org.jellyfin.sdk.model.serializer.toUUID
import org.koin.java.KoinJavaComponent

/**
 * Pick subtitle and audio tracks on the details screen, before pressing play.
 * The choice is stored in [VideoQueueManager] and applied by the player when playback starts.
 */

private const val SUBTITLES_OFF = -1

private val videoQueueManager: VideoQueueManager
	get() = KoinJavaComponent.get(VideoQueueManager::class.java)

private val trackSelectableTypes = setOf(
	BaseItemKind.MOVIE,
	BaseItemKind.EPISODE,
	BaseItemKind.VIDEO,
	BaseItemKind.MUSIC_VIDEO,
)

/** The media source (version) that will be played for the current item. */
private fun FullDetailsFragment.currentMediaSource(): MediaSourceInfo? {
	val sources = mBaseItem?.mediaSources.orEmpty()
	return sources.firstOrNull { source ->
		runCatching { source.id?.toUUID() }.getOrNull() == mBaseItem.id
	} ?: sources.firstOrNull()
}

private fun FullDetailsFragment.streamsOfType(type: MediaStreamType): List<MediaStream> =
	currentMediaSource()?.mediaStreams.orEmpty().filter { it.type == type }

private fun MediaStream.label(): String =
	displayTitle ?: title ?: language ?: "#$index"

private fun FullDetailsFragment.isTrackSelectableItem(): Boolean =
	mBaseItem?.type?.let { it in trackSelectableTypes } == true

fun FullDetailsFragment.canSelectSubtitleTrack(): Boolean =
	isTrackSelectableItem() && streamsOfType(MediaStreamType.SUBTITLE).isNotEmpty()

fun FullDetailsFragment.canSelectAudioTrack(): Boolean =
	isTrackSelectableItem() && streamsOfType(MediaStreamType.AUDIO).size > 1

/** Forget picked tracks, e.g. when another version is selected (track numbers differ per version). */
fun FullDetailsFragment.resetTrackSelection() {
	videoQueueManager.clearPendingTrackSelection()
}

fun FullDetailsFragment.showSubtitleTrackMenu(anchor: View) = safeShowMenu("subtitle") {
	val item = mBaseItem ?: return@safeShowMenu
	if (!anchor.isAttachedToWindow) return@safeShowMenu
	val streams = streamsOfType(MediaStreamType.SUBTITLE)
	val source = currentMediaSource()
	val selected = videoQueueManager.getPendingTrackSelection(item.id)?.subtitleIndex
		?: source?.defaultSubtitleStreamIndex
		?: SUBTITLES_OFF

	PopupMenu(requireContext(), anchor, Gravity.END).apply {
		menu.add(0, SUBTITLES_OFF, 0, getString(R.string.lbl_none))
		streams.forEachIndexed { order, stream ->
			menu.add(0, stream.index, order + 1, stream.label())
		}
		menu.checkOnly(selected)
		setOnMenuItemClickListener { menuItem ->
			videoQueueManager.setPendingSubtitleIndex(item.id, menuItem.itemId)
			true
		}
	}.show()
}

fun FullDetailsFragment.showAudioTrackMenu(anchor: View) = safeShowMenu("audio") {
	val item = mBaseItem ?: return@safeShowMenu
	if (!anchor.isAttachedToWindow) return@safeShowMenu
	val streams = streamsOfType(MediaStreamType.AUDIO)
	val source = currentMediaSource()
	val selected = videoQueueManager.getPendingTrackSelection(item.id)?.audioIndex
		?: source?.defaultAudioStreamIndex
		?: streams.firstOrNull()?.index

	PopupMenu(requireContext(), anchor, Gravity.END).apply {
		streams.forEachIndexed { order, stream ->
			menu.add(0, stream.index, order, stream.label())
		}
		if (selected != null) menu.checkOnly(selected)
		setOnMenuItemClickListener { menuItem ->
			videoQueueManager.setPendingAudioIndex(item.id, menuItem.itemId)
			true
		}
	}.show()
}

/** Never let the track menus crash the app; show the error instead so it can be reported. */
private inline fun FullDetailsFragment.safeShowMenu(kind: String, block: () -> Unit) {
	try {
		block()
	} catch (err: Exception) {
		Timber.e(err, "Unable to show %s track menu", kind)
		context?.let { Toast.makeText(it, "Jellyfin mod ($kind): ${err.javaClass.simpleName}: ${err.message}", Toast.LENGTH_LONG).show() }
	}
}

private fun Menu.checkOnly(itemId: Int) {
	setGroupCheckable(0, true, true)
	findItem(itemId)?.isChecked = true
}
