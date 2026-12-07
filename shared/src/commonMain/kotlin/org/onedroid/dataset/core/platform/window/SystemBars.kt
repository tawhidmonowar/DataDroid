package org.onedroid.dataset.core.platform.window

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.DialogProperties

/** While this is in the composition. */
@Composable
expect fun LightSystemBarIcons()

/** Covers the system bars too. */
expect fun fullScreenDialogProperties(): DialogProperties
