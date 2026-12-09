package org.jellyfin.androidtv.ui.playback

import org.jellyfin.sdk.model.api.BaseItemDto
import java.util.UUID

/**
 * Tracks picked on the details screen before playback starts.
 * A null index means "not chosen, use the normal automatic selection".
 * A subtitle index of -1 means "subtitles off".
 */
data class PendingTrackSelection(
	val itemId: UUID,
	val subtitleIndex: Int? = null,
	val audioIndex: Int? = null,
)

class VideoQueueManager {
	private var _currentVideoQueue: List<BaseItemDto> = emptyList()
	private var _currentMediaPosition = -1
	private var _lastPlayedAudioLanguageIsoCode: String? = null
	private var _lastPlayedSubtitleLanguageIsoCode: String? = null
	private var _pendingTrackSelection: PendingTrackSelection? = null

	fun setCurrentVideoQueue(items: List<BaseItemDto>?) {
		if (items.isNullOrEmpty()) return clearVideoQueue()

		_currentVideoQueue = items.toMutableList()
		_currentMediaPosition = 0
	}

	fun getCurrentVideoQueue(): List<BaseItemDto> = _currentVideoQueue

	fun setCurrentMediaPosition(currentMediaPosition: Int) {
		if (currentMediaPosition !in 0.._currentVideoQueue.size) return

		_currentMediaPosition = currentMediaPosition
	}

	fun getCurrentMediaPosition() = _currentMediaPosition

	fun getLastPlayedAudioLanguageIsoCode(): String? {
		return _lastPlayedAudioLanguageIsoCode
	}

	fun setLastPlayedAudioLanguageIsoCode(isoCode: String) {
		_lastPlayedAudioLanguageIsoCode = isoCode
	}

	fun getLastPlayedSubtitleLanguageIsoCode(): String? {
		return _lastPlayedSubtitleLanguageIsoCode
	}

	fun setLastPlayedSubtitleLanguageIsoCode(isoCode: String?) {
		_lastPlayedSubtitleLanguageIsoCode = isoCode
	}

	fun getPendingTrackSelection(itemId: UUID?): PendingTrackSelection? =
		_pendingTrackSelection?.takeIf { itemId != null && it.itemId == itemId }

	fun setPendingSubtitleIndex(itemId: UUID, index: Int?) {
		val current = getPendingTrackSelection(itemId) ?: PendingTrackSelection(itemId)
		_pendingTrackSelection = current.copy(subtitleIndex = index)
	}

	fun setPendingAudioIndex(itemId: UUID, index: Int?) {
		val current = getPendingTrackSelection(itemId) ?: PendingTrackSelection(itemId)
		_pendingTrackSelection = current.copy(audioIndex = index)
	}

	fun clearPendingTrackSelection() {
		_pendingTrackSelection = null
	}

	fun clearVideoQueue() {
		_currentVideoQueue = emptyList()
		_currentMediaPosition = -1
		_lastPlayedAudioLanguageIsoCode = null
		_lastPlayedSubtitleLanguageIsoCode = null
	}
}
