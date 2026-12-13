package com.tripprofit.app.presentation.theme

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/** Multi-preview annotation that renders a composable in both light and dark mode. */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
annotation class ThemePreviews
