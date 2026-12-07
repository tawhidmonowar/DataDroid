package org.onedroid.dataset.presentation.capture

import org.onedroid.dataset.core.platform.camera.CameraFacing
import org.onedroid.dataset.domain.model.ImageSource
import org.onedroid.dataset.domain.model.UnknownImage
import org.onedroid.dataset.domain.usecase.ClassMatch
import org.onedroid.dataset.domain.usecase.ClassMatcher
import org.onedroid.dataset.presentation.components.TransferUi
import org.onedroid.dataset.presentation.components.UiText
import org.onedroid.dataset.presentation.detail.ClassUi

sealed interface CaptureTarget {
    data object Auto : CaptureTarget
    data class Class(val classId: Int) : CaptureTarget
}

data class CaptureState(
    val datasetId: String,
    val loading: Boolean = true,
    val name: String = "",
    val classes: List<ClassUi> = emptyList(),
    val target: CaptureTarget = CaptureTarget.Auto,
    val facing: CameraFacing = CameraFacing.Back,
    val recording: Boolean = false,
    /** A tap on the shutter asked for one image, which the next frame provides. */
    val shotPending: Boolean = false,
    val shotCount: Int = 0,
    val autoSort: AutoSortStatus = AutoSortStatus(),
    /** How alike an image must be to a class for auto-sort to put it there; 0 never leaves it unknown. */
    val strictness: Int = ClassMatcher.DEFAULT_STRICTNESS,
    val saved: Map<Int, Int> = emptyMap(),
    val unknowns: List<UnknownImage> = emptyList(),
    /** Images added since the screen opened, newest first: saved to a class, or waiting under Unknown. */
    val recent: List<RecentCapture> = emptyList(),
    val transfer: TransferUi? = null,
    /** The dataset's images are being converted, so nothing is added meanwhile. */
    val converting: Boolean = false,
) {
    val targetClass: ClassUi? get() = (target as? CaptureTarget.Class)?.let { t -> classes.firstOrNull { it.id == t.classId } }

    val canEdit: Boolean get() = !loading && transfer == null && !converting

    /** Auto-sort must be ready to sort what the shutter captures. */
    val canCapture: Boolean get() = canEdit && (target is CaptureTarget.Class || autoSort.ready)

    val capturing: Boolean get() = recording || shotPending

    val savedCount: Int get() = saved.values.sum()

    /** Counts a tapped shot not yet taken. */
    val sessionShots: Int get() = shotCount + if (shotPending) 1 else 0
}

sealed interface RecentCapture {
    val key: String

    data class Saved(val imageId: Long, val classId: Int) : RecentCapture {
        override val key: String get() = "image-$imageId"
    }

    data class Unknown(val image: UnknownImage) : RecentCapture {
        override val key: String get() = "unknown-${image.id}"
    }
}

/** [prepared] and [toPrepare] are 0 until known; [prediction] is where the latest frame would go. */
data class AutoSortStatus(
    val preparing: Boolean = true,
    val prepared: Int = 0,
    val toPrepare: Int = 0,
    val unavailable: Boolean = false,
    val prediction: ClassMatch? = null,
) {
    val ready: Boolean get() = !preparing && !unavailable
}

sealed interface CaptureAction {
    data object OnBack : CaptureAction
    data class OnSelectTarget(val target: CaptureTarget) : CaptureAction

    data class OnAddClass(val name: String) : CaptureAction
    data object OnFlipCamera : CaptureAction
    data object OnStartRecording : CaptureAction
    data object OnStopRecording : CaptureAction

    /** May arrive on a background thread. */
    class OnCapture(val jpeg: ByteArray) : CaptureAction
    data class OnStrictnessChange(val strictness: Int) : CaptureAction

    data class OnPhotosPicked(val images: List<ImageSource>) : CaptureAction
    data class OnUnknownsToClass(val classId: Int) : CaptureAction
    data class OnUnknownsToNewClass(val name: String) : CaptureAction

    /** Null [imageIds] discards every unknown. */
    data class OnDiscardUnknowns(val imageIds: Set<Long>? = null) : CaptureAction
    data object OnCancelTransfer : CaptureAction
}

sealed interface CaptureEvent {
    data object NavigateBack : CaptureEvent
    data class ShowMessage(val message: UiText) : CaptureEvent
}
