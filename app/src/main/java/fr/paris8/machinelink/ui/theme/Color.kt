package fr.paris8.machinelink.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Industrial Palette
val PrimaryLight = Color(0xFF0057D9)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFC9DCFF)
val OnPrimaryContainerLight = Color(0xFF001A41)

val SecondaryLight = Color(0xFF0097A7)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFCBEBF0)
val OnSecondaryContainerLight = Color(0xFF002025)

val TertiaryLight = Color(0xFF00A896)
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFC5F5EE)
val OnTertiaryContainerLight = Color(0xFF00201B)

val BackgroundLight = Color(0xFFE6EDF8)
val OnBackgroundLight = Color(0xFF0B1B2E)
val SurfaceLight = Color(0xFFFFFFFF)
val OnSurfaceLight = Color(0xFF0B1B2E)
val SurfaceVariantLight = Color(0xFFD3DFF3)
val OnSurfaceVariantLight = Color(0xFF3A4A5E)
val OutlineLight = Color(0xFF5E7189)

val ErrorLight = Color(0xFFD32F2F)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFFDAD6)
val OnErrorContainerLight = Color(0xFF410002)

// Dark Industrial Palette
val PrimaryDark = Color(0xFF4D9BFF)
val OnPrimaryDark = Color(0xFF00214D)
val PrimaryContainerDark = Color(0xFF0B3D91)
val OnPrimaryContainerDark = Color(0xFFD6E6FF)

val SecondaryDark = Color(0xFF3DD5E8)
val OnSecondaryDark = Color(0xFF00363D)
val SecondaryContainerDark = Color(0xFF004F58)
val OnSecondaryContainerDark = Color(0xFFB2F4FD)

val TertiaryDark = Color(0xFF2DE2C8)
val OnTertiaryDark = Color(0xFF00201B)
val TertiaryContainerDark = Color(0xFF005147)
val OnTertiaryContainerDark = Color(0xFF75FADF)

val BackgroundDark = Color(0xFF0A1220)
val OnBackgroundDark = Color(0xFFEAF1FF)
val SurfaceDark = Color(0xFF121F33)
val OnSurfaceDark = Color(0xFFEAF1FF)
val SurfaceVariantDark = Color(0xFF1C2E4A)
val OnSurfaceVariantDark = Color(0xFFB4C4DC)
val OutlineDark = Color(0xFF7F93B0)

val ErrorDark = Color(0xFFFF6B6B)
val OnErrorDark = Color(0xFF690005)
val ErrorContainerDark = Color(0xFF93000A)
val OnErrorContainerDark = Color(0xFFFFDAD6)

// Status colors - Light
val StatusNormalLight = Color(0xFF12A150)
val OnStatusNormalLight = Color(0xFFFFFFFF)
val StatusNormalContainerLight = Color(0xFFBDF0D0)
val OnStatusNormalContainerLight = Color(0xFF04301A)

val StatusWarningLight = Color(0xFFF57C00)
val OnStatusWarningLight = Color(0xFFFFFFFF)
val StatusWarningContainerLight = Color(0xFFFFE0B2)
val OnStatusWarningContainerLight = Color(0xFF3D2000)

val StatusAlertLight = Color(0xFFE53935)
val OnStatusAlertLight = Color(0xFFFFFFFF)
val StatusAlertContainerLight = Color(0xFFFFCDD2)
val OnStatusAlertContainerLight = Color(0xFF410002)

// Status colors - Dark
val StatusNormalDark = Color(0xFF3DDC84)
val OnStatusNormalDark = Color(0xFF003919)
val StatusNormalContainerDark = Color(0xFF0E3D22)
val OnStatusNormalContainerDark = Color(0xFFBDF0D0)

val StatusWarningDark = Color(0xFFFFB020)
val OnStatusWarningDark = Color(0xFF452200)
val StatusWarningContainerDark = Color(0xFF4D2E00)
val OnStatusWarningContainerDark = Color(0xFFFFE0B2)

val StatusAlertDark = Color(0xFFFF5252)
val OnStatusAlertDark = Color(0xFF5F0004)
val StatusAlertContainerDark = Color(0xFF5A1212)
val OnStatusAlertContainerDark = Color(0xFFFFCDD2)

@Immutable
data class StatusColors(
    val normal: Color,
    val onNormal: Color,
    val normalContainer: Color,
    val onNormalContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val alert: Color,
    val onAlert: Color,
    val alertContainer: Color,
    val onAlertContainer: Color,
)

val LightStatusColors = StatusColors(
    normal = StatusNormalLight,
    onNormal = OnStatusNormalLight,
    normalContainer = StatusNormalContainerLight,
    onNormalContainer = OnStatusNormalContainerLight,
    warning = StatusWarningLight,
    onWarning = OnStatusWarningLight,
    warningContainer = StatusWarningContainerLight,
    onWarningContainer = OnStatusWarningContainerLight,
    alert = StatusAlertLight,
    onAlert = OnStatusAlertLight,
    alertContainer = StatusAlertContainerLight,
    onAlertContainer = OnStatusAlertContainerLight,
)

val DarkStatusColors = StatusColors(
    normal = StatusNormalDark,
    onNormal = OnStatusNormalDark,
    normalContainer = StatusNormalContainerDark,
    onNormalContainer = OnStatusNormalContainerDark,
    warning = StatusWarningDark,
    onWarning = OnStatusWarningDark,
    warningContainer = StatusWarningContainerDark,
    onWarningContainer = OnStatusWarningContainerDark,
    alert = StatusAlertDark,
    onAlert = OnStatusAlertDark,
    alertContainer = StatusAlertContainerDark,
    onAlertContainer = OnStatusAlertContainerDark,
)

val LocalStatusColors = staticCompositionLocalOf { LightStatusColors }

val MaterialTheme.statusColors: StatusColors
    @Composable
    @ReadOnlyComposable
    get() = LocalStatusColors.current
