package org.onedroid.dataset.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
data object DatasetListRoute

@Serializable
data class DatasetDetailRoute(val datasetId: String)

@Serializable
data object SettingsRoute

/** Null [classId] means auto-sort. */
@Serializable
data class CaptureRoute(val datasetId: String, val classId: Int? = null)
