package com.example.page2voice.ui.theme

import androidx.compose.ui.graphics.Color

// Brand Colors
val Primary = Color(0xFF4F46E5)
val PrimaryDark = Color(0xFF3730A3)
val Accent = Color(0xFF14B8A6)

// Backgrounds
val Background = Color(0xFFF1F5F9)
val Surface = Color(0xFFFFFFFF)

// Text Colors
val MainText = Color(0xFF1E293B)
val SecondaryText = Color(0xFF64748B)

// Borders & Dividers
val Border = Color(0xFFE2E8F0)

// Status Colors
val Success = Color(0xFF16A34A)
val Warning = Color(0xFFF59E0B)
val Error = Color(0xFFDC2626)

// Helpful extras
val Disabled = Color(0xFFCBD5E1)
val ProgressTrack = Color(0xFFE2E8F0)
val CardBackground = Color(0xFFFFFFFF)
val ChipBackground = Color(0xFFEEF2FF)

// Camera Permission Screen Colors
val CameraPermissionBackground = Background
val CameraPermissionWhite = Surface
val CameraPermissionPurple = Primary
val CameraPermissionTitle = MainText
val CameraPermissionBody = SecondaryText
val CameraPermissionCardBorder = Border
val CameraPermissionHalo = Primary.copy(alpha = 0.1f)
val CameraPermissionFlash = SecondaryText.copy(alpha = 0.5f)

// Library Colors
val LibraryPrimary = Primary
val LibraryPrimarySoft = ChipBackground
val LibraryTeal = Accent
val LibraryBackground = Background
val LibraryText = MainText
val LibrarySecondaryText = SecondaryText
val LibraryMutedText = Color(0xFF94A3B8)
val LibraryBorder = Border
val LibraryCover = Color(0xFFEAEFF8)

// OCR Screen Colors
val OcrBackground = Color(0xFFF8F9FF)
val OcrSoftPurple = Color(0xFFEEEDFF)
val OcrSoftBlue = Color(0xFFE8EEFF)
val OcrSuccessDark = Color(0xFF005B4F)
val OcrErrorSoft = Color(0xFFFFE0DE)

// Select Language Screen Colors
val SelectLanguageBackground = Color(0xFFF8F8FF)
val SelectLanguageMutedCardBackground = Color(0xFFF1F0FB)
val SelectLanguageMutedCardBorder = Color(0xFFE7E5F4)
val SelectLanguageCheckmark = Color(0xFF00645D)
val SelectLanguageCardSelected = Color(0xFFF5F6FF)
val SelectLanguageBadgeBackground = Color(0xFFE3EAFE)
val SelectLanguageWhite = Color(0xFFFFFFFF)

// Listening History Screen Colors
val ListeningHistoryBackground = Color(0xFFF8F8FF)
val ListeningHistoryPrimary = Color(0xFF392BA8)
val ListeningHistoryPrimaryDark = Color(0xFF1A0F8C)
val ListeningHistoryOverview = Color(0xFFF0F2FE)
val ListeningHistorySurface = Color(0xFFFFFFFF)
val ListeningHistoryText = Color(0xFF111B30)
val ListeningHistorySecondaryText = Color(0xFF5D6070)
val ListeningHistoryBorder = Color(0xFFE8E9F2)
val ListeningHistoryTeal = Color(0xFF2CC3B2)
val ListeningHistoryProgressTrack = Color(0xFFE5EBFF)
val ListeningHistorySoftPurple = Color(0xFFE3E0FF)
val ListeningHistoryCoverBackground = Color(0xFFE9EEF3)

// Practice Questions Screen Colors
val PaperQuestionsBackground = Color(0xFFF8F8FF)
val PaperQuestionsPrimary = Color(0xFF392BA8)
val PaperQuestionsSuggestedBackground = Color(0xFFF0F2FF)
val PaperQuestionsChip = Color(0xFFE6EBFF)
val PaperQuestionsText = Color(0xFF172235)
val PaperQuestionsSecondaryText = Color(0xFF77798A)
val PaperQuestionsBorder = Color(0xFFD7D4E3)
val PaperQuestionsCardAccent = Color(0xFFC8C3D8)
val PaperQuestionsHighConfidence = Color(0xFF858596)
val PaperQuestionsWhite = Color(0xFFFFFFFF)

// Document Reader Screen Colors
val DocumentReaderBackground = Color(0xFFF8F8FF)
val DocumentReaderPrimary = Color(0xFF33249A)
val DocumentReaderText = Color(0xFF172235)
val DocumentReaderSecondaryText = Color(0xFF555B6D)
val DocumentReaderWhite = Color(0xFFFFFFFF)
val DocumentReaderBorder = Color(0xFFE8E7F1)
val DocumentReaderChip = Color(0xFFE5EBFF)
val DocumentReaderHint = Color(0xFFF0F2FF)
val DocumentReaderHighlight = Color(0xFFECEAFF)
val DocumentReaderProgressTrack = Color(0xFFDCE5F8)

// Scan Document Screen Colors
val ScanPageBackground = Color(0xFFF9F9FF)
val ScanIndigoDark = Color(0xFF1F108E)
val ScanIndigoPrimary = Color(0xFF3730A3)
val ScanSubtitleText = Color(0xFF464553)
val ScanFlashPillBg = Color(0xFFEBEAF6)
val ScanFlashPillBorder = Color(0xFFC3C1E3)
val ScanViewportBg = Color(0xFF1B2335)
val ScanViewportSurface = Color(0xFF263143)
val ScanHintPillBg = Color(0xFF3F4555)
val ScanHintPillBorder = Color(0xFF858D99)
val ScanHintIconMint = Color(0xFF71F8E4)
val ScanHintText = Color(0xFFE2E8F0)
val ScanFrameOutline = Color(0xFFAFACDA)
val ScanGalleryButtonBg = Color(0xFF4B5462)
val ScanGalleryButtonBorder = Color(0xFF5C6777)
val ScanThumbBg = Color(0xFFF0F3FF)
val ScanThumbBorder = Color(0xFFCBD5E1)
val ScanDeleteRed = Color(0xFFBA1A1A)
val ScanAddCardBorder = Color(0xFFC8C4D5)
val ScanDividerLight = Color(0xFFE8EDF3)

// Review Scanned Pages Screen Colors
val ReviewHeaderTitle = Color(0xFF111C2D)
val ReviewHeaderSubtitle = Color(0xFF334155)
val ReviewHeaderBorder = Color(0xFFF1F5FF)
val ReviewToolBorder = Color(0xFFD8D6E2)
val ReviewPaperBg = Color(0xFFFBF9F4)
val ReviewPaperBorder = Color(0xFFE4DED0)
val ReviewPaperDivider = Color(0xFFE2DCD0)
val ReviewReadyActiveBg = Color(0xFFD1FAE5)
val ReviewReadyActiveText = Color(0xFF064E3B)
val ReviewReadyInactiveBg = Color(0xFFF1F5F9)
val ReviewReadyInactiveText = Color(0xFF1E293B)
val ReviewAddPageBorder = Color(0xFF8F87C6)
val ReviewAddPageIconBg = Color(0xFFE7EEFF)
val ReviewFooterBorder = Color(0xFFE5EDFF)
val ReviewImportBorder = Color(0xFFD3D0DD)

// Settings Screen Colors
val SettingsBackground = Color(0xFFF9F9FF)
val SettingsTitleText = Color(0xFF111C2D)
val SettingsSecondaryText = Color(0xFF464553)
val SettingsChevronTint = Color(0xFF777584)
val SettingsCardBorder = Color(0xFFE9E7EE)
val SettingsRowDivider = Color(0xFFF1F0F4)
val SettingsAvatarBg = Color(0xFFE2DFFF)
val SettingsProBadgeBg = Color(0xFF71F8E4)
val SettingsProBadgeText = Color(0xFF00201C)
val SettingsIconTileBg = Color(0xFFDEE8FF)
val SettingsDangerTileBg = Color(0xFFFFF0EF)
val SettingsDangerText = Color(0xFFBA1A1A)
val SettingsDangerBadgeBg = Color(0xFFFFDAD6)
val SettingsDangerBadgeText = Color(0xFF93000A)
