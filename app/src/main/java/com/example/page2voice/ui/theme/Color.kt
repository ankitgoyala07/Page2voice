package com.example.page2voice.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

enum class AppReadingTheme {
    LIGHT,
    DARK,
    SEPIA
}

var activeReadingTheme by mutableStateOf(AppReadingTheme.LIGHT)

private fun themed(light: Color, dark: Color, sepia: Color): Color = when (activeReadingTheme) {
    AppReadingTheme.LIGHT -> light
    AppReadingTheme.DARK -> dark
    AppReadingTheme.SEPIA -> sepia
}

// Brand Colors
val Primary: Color
    get() = themed(Color(0xFF4F46E5), Color(0xFF818CF8), Color(0xFF4F46E5))
val PrimaryDark: Color
    get() = themed(Color(0xFF3730A3), Color(0xFFA5B4FC), Color(0xFF3730A3))
val Accent: Color
    get() = themed(Color(0xFF14B8A6), Color(0xFF2DD4BF), Color(0xFF0D9488))

// Backgrounds
val Background: Color
    get() = themed(Color(0xFFF1F5F9), Color(0xFF0F172A), Color(0xFFF5EFE0))
val Surface: Color
    get() = themed(Color(0xFFFFFFFF), Color(0xFF1E293B), Color(0xFFFBF7EC))

// Text Colors
val MainText: Color
    get() = themed(Color(0xFF1E293B), Color(0xFFF8FAFC), Color(0xFF2C2217))
val SecondaryText: Color
    get() = themed(Color(0xFF64748B), Color(0xFFCBD5E1), Color(0xFF6B5B47))

// Borders & Dividers
val Border: Color
    get() = themed(Color(0xFFE2E8F0), Color(0xFF334155), Color(0xFFE0D3B8))

// Status Colors
val Success = Color(0xFF16A34A)
val Warning = Color(0xFFF59E0B)
val Error: Color
    get() = themed(Color(0xFFDC2626), Color(0xFFF87171), Color(0xFFDC2626))

// Helpful extras
val Disabled: Color
    get() = themed(Color(0xFFCBD5E1), Color(0xFF475569), Color(0xFFD6C7AE))
val ProgressTrack: Color
    get() = themed(Color(0xFFE2E8F0), Color(0xFF334155), Color(0xFFE5D8BF))
val CardBackground: Color
    get() = Surface
val ChipBackground: Color
    get() = themed(Color(0xFFEEF2FF), Color(0xFF283558), Color(0xFFEBE1CC))

// Camera Permission Screen Colors
val CameraPermissionBackground: Color get() = Background
val CameraPermissionWhite: Color get() = Surface
val CameraPermissionPurple: Color get() = Primary
val CameraPermissionTitle: Color get() = MainText
val CameraPermissionBody: Color get() = SecondaryText
val CameraPermissionCardBorder: Color get() = Border
val CameraPermissionHalo: Color get() = Primary.copy(alpha = 0.14f)
val CameraPermissionFlash: Color get() = SecondaryText.copy(alpha = 0.5f)

// Library Colors
val LibraryPrimary: Color get() = Primary
val LibraryPrimarySoft: Color get() = ChipBackground
val LibraryTeal: Color get() = Accent
val LibraryBackground: Color get() = Background
val LibraryText: Color get() = MainText
val LibrarySecondaryText: Color get() = SecondaryText
val LibraryMutedText: Color
    get() = themed(Color(0xFF94A3B8), Color(0xFF94A3B8), Color(0xFF8C7B65))
val LibraryBorder: Color get() = Border
val LibraryCover: Color
    get() = themed(Color(0xFFEAEFF8), Color(0xFF283558), Color(0xFFE8DEC8))

// OCR Screen Colors
val OcrBackground: Color
    get() = themed(Color(0xFFF8F9FF), Color(0xFF0F172A), Color(0xFFF5EFE0))
val OcrSoftPurple: Color
    get() = themed(Color(0xFFEEEDFF), Color(0xFF2E2A5C), Color(0xFFE8DEC8))
val OcrSoftBlue: Color
    get() = themed(Color(0xFFE8EEFF), Color(0xFF223052), Color(0xFFEDE3CE))
val OcrSuccessDark: Color
    get() = themed(Color(0xFF005B4F), Color(0xFF5EEAD4), Color(0xFF0F5E52))
val OcrErrorSoft: Color
    get() = themed(Color(0xFFFFE0DE), Color(0xFF4C1D24), Color(0xFFF5D8D2))

// Select Language Screen Colors
val SelectLanguageBackground: Color get() = Background
val SelectLanguageMutedCardBackground: Color
    get() = themed(Color(0xFFF1F0FB), Color(0xFF1E293B), Color(0xFFEFE7D4))
val SelectLanguageMutedCardBorder: Color get() = Border
val SelectLanguageCheckmark: Color
    get() = themed(Color(0xFF00645D), Color(0xFF2DD4BF), Color(0xFF0F6B60))
val SelectLanguageCardSelected: Color
    get() = themed(Color(0xFFF5F6FF), Color(0xFF263354), Color(0xFFF0E6D0))
val SelectLanguageBadgeBackground: Color get() = ChipBackground
val SelectLanguageWhite: Color get() = Surface

// Listening History Screen Colors
val ListeningHistoryBackground: Color get() = Background
val ListeningHistoryPrimary: Color get() = Primary
val ListeningHistoryPrimaryDark: Color get() = PrimaryDark
val ListeningHistoryOverview: Color
    get() = themed(Color(0xFFF0F2FE), Color(0xFF1B2542), Color(0xFFEEE5D1))
val ListeningHistorySurface: Color get() = Surface
val ListeningHistoryText: Color get() = MainText
val ListeningHistorySecondaryText: Color get() = SecondaryText
val ListeningHistoryBorder: Color get() = Border
val ListeningHistoryTeal: Color get() = Accent
val ListeningHistoryProgressTrack: Color get() = ProgressTrack
val ListeningHistorySoftPurple: Color get() = ChipBackground
val ListeningHistoryCoverBackground: Color get() = LibraryCover

// Practice Questions Screen Colors
val PaperQuestionsBackground: Color get() = Background
val PaperQuestionsPrimary: Color get() = Primary
val PaperQuestionsSuggestedBackground: Color
    get() = themed(Color(0xFFF0F2FF), Color(0xFF253252), Color(0xFFF1E8D5))
val PaperQuestionsChip: Color get() = ChipBackground
val PaperQuestionsText: Color get() = MainText
val PaperQuestionsSecondaryText: Color get() = SecondaryText
val PaperQuestionsBorder: Color get() = Border
val PaperQuestionsCardAccent: Color
    get() = themed(Color(0xFFC8C3D8), Color(0xFF6366F1), Color(0xFFC5B494))
val PaperQuestionsHighConfidence: Color get() = SecondaryText
val PaperQuestionsWhite: Color get() = Surface

// Document Reader Screen Colors
val DocumentReaderBackground: Color get() = Background
val DocumentReaderPrimary: Color get() = Primary
val DocumentReaderText: Color get() = MainText
val DocumentReaderSecondaryText: Color get() = SecondaryText
val DocumentReaderWhite: Color get() = Surface
val DocumentReaderBorder: Color get() = Border
val DocumentReaderChip: Color get() = ChipBackground
val DocumentReaderHint: Color
    get() = themed(Color(0xFFF0F2FF), Color(0xFF253252), Color(0xFFF1E8D5))
val DocumentReaderHighlight: Color
    get() = themed(Color(0xFFECEAFF), Color(0xFF2E2A5C), Color(0xFFEBDDC1))
val DocumentReaderProgressTrack: Color get() = ProgressTrack

// Scan Document Screen Colors
val ScanPageBackground: Color get() = Background
val ScanIndigoDark: Color get() = PrimaryDark
val ScanIndigoPrimary: Color
    get() = themed(Color(0xFF3730A3), Color(0xFF6366F1), Color(0xFF3730A3))
val ScanSubtitleText: Color get() = SecondaryText
val ScanFlashPillBg: Color get() = ChipBackground
val ScanFlashPillBorder: Color get() = Border
val ScanViewportBg = Color(0xFF1B2335)
val ScanViewportSurface = Color(0xFF263143)
val ScanHintPillBg = Color(0xFF3F4555)
val ScanHintPillBorder = Color(0xFF858D99)
val ScanHintIconMint = Color(0xFF71F8E4)
val ScanHintText = Color(0xFFE2E8F0)
val ScanFrameOutline = Color(0xFFAFACDA)
val ScanGalleryButtonBg = Color(0xFF4B5462)
val ScanGalleryButtonBorder = Color(0xFF5C6777)
val ScanThumbBg: Color get() = ChipBackground
val ScanThumbBorder: Color get() = Border
val ScanDeleteRed: Color get() = Error
val ScanAddCardBorder: Color get() = Border
val ScanDividerLight: Color get() = Border

// Review Scanned Pages Screen Colors
val ReviewHeaderTitle: Color get() = MainText
val ReviewHeaderSubtitle: Color get() = SecondaryText
val ReviewHeaderBorder: Color get() = Border
val ReviewToolBorder: Color get() = Border
val ReviewPaperBg: Color
    get() = themed(Color(0xFFFBF9F4), Color(0xFF1E293B), Color(0xFFFBF7EC))
val ReviewPaperBorder: Color get() = Border
val ReviewPaperDivider: Color get() = Border
val ReviewReadyActiveBg: Color
    get() = themed(Color(0xFFD1FAE5), Color(0xFF14532D), Color(0xFFD6ECD9))
val ReviewReadyActiveText: Color
    get() = themed(Color(0xFF064E3B), Color(0xFF86EFAC), Color(0xFF064E3B))
val ReviewReadyInactiveBg: Color get() = Background
val ReviewReadyInactiveText: Color get() = MainText
val ReviewAddPageBorder: Color get() = Primary
val ReviewAddPageIconBg: Color get() = ChipBackground
val ReviewFooterBorder: Color get() = Border
val ReviewImportBorder: Color get() = Border

// Settings Screen Colors
val SettingsBackground: Color get() = Background
val SettingsTitleText: Color get() = MainText
val SettingsSecondaryText: Color get() = SecondaryText
val SettingsChevronTint: Color get() = SecondaryText
val SettingsCardBorder: Color get() = Border
val SettingsRowDivider: Color get() = Border
val SettingsAvatarBg: Color get() = ChipBackground
val SettingsProBadgeBg = Color(0xFF71F8E4)
val SettingsProBadgeText = Color(0xFF00201C)
val SettingsIconTileBg: Color get() = ChipBackground
val SettingsDangerTileBg: Color
    get() = themed(Color(0xFFFFF0EF), Color(0xFF4C1D24), Color(0xFFF5D8D2))
val SettingsDangerText: Color get() = Error
val SettingsDangerBadgeBg: Color
    get() = themed(Color(0xFFFFDAD6), Color(0xFF6B222C), Color(0xFFF2CBC4))
val SettingsDangerBadgeText: Color
    get() = themed(Color(0xFF93000A), Color(0xFFFECACA), Color(0xFF8B1A1A))
