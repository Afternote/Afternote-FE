package com.afternote.feature.afternote.presentation.editor.selection

import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.afternote.core.ui.testing.MinimumTouchTargetSize
import com.afternote.core.ui.testing.scanEnabledClickTargets
import com.afternote.core.ui.theme.AfternoteTheme
import com.afternote.feature.afternote.domain.AfternoteType
import com.afternote.feature.afternote.presentation.editor.AfternoteEditorBody
import com.afternote.feature.afternote.presentation.editor.state.AfternoteEditorState
import com.afternote.feature.afternote.presentation.editor.state.rememberAfternoteEditorState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 에디터 본문에서 종류 필드를 눌러 시트로 종류를 바꾸는 흐름. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EditorTypeSelectionTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `종류 필드를 누르면 시트가 다섯 종류를 48dp 이상 Button으로 보여 준다`() {
        setEditorBody()

        composeRule.onNodeWithText("소셜네트워크").performClick()

        composeRule.onNodeWithText("종류 선택").assertIsDisplayed()
        val rows = composeRule.scanEnabledClickTargets().filter { it.name in typeLabels }.takeLast(typeLabels.size)
        assertEquals(typeLabels, rows.map { it.name })
        rows.forEach { row ->
            assertEquals(Role.Button, row.role)
            assertFalse(row.isSmallerThan(MinimumTouchTargetSize))
        }
    }

    @Test
    fun `시트에서 고른 종류가 폼에 들어가고 시트가 닫힌다`() {
        val state = setEditorBody()
        composeRule.onNodeWithText("소셜네트워크").performClick()

        composeRule.onNodeWithText("비즈니스").performClick()

        composeRule.runOnIdle { assertEquals(AfternoteType.BUSINESS, state().currentForm().selectedType) }
        composeRule.onNodeWithText("종류 선택").assertDoesNotExist()
        composeRule.onNodeWithText("비즈니스").assertIsDisplayed()
    }

    @Test
    fun `수정 모드의 종류 필드는 값만 보여 주고 눌리지 않는다`() {
        setEditorBody(isTypeSelectionEnabled = false)

        composeRule.onNodeWithText("소셜네트워크").assertIsDisplayed()
        composeRule.onAllNodes(hasText("소셜네트워크") and hasClickAction()).assertCountEquals(0)
    }

    private fun setEditorBody(isTypeSelectionEnabled: Boolean = true): () -> AfternoteEditorState {
        lateinit var state: AfternoteEditorState
        composeRule.setContent {
            AfternoteTheme {
                state = rememberAfternoteEditorState()
                AfternoteEditorBody(
                    state = state,
                    form = state.currentForm(),
                    onNavigateToMemorialPlaylist = {},
                    onNavigateToSelectReceiver = {},
                    onThumbnailBytesReady = {},
                    onThumbnailExtractionFailed = {},
                    thumbnailRetryToken = 0,
                    onCaptureFailed = {},
                    snackbarHostState = SnackbarHostState(),
                    isTypeSelectionEnabled = isTypeSelectionEnabled,
                )
            }
        }
        return { state }
    }

    private val typeLabels = listOf("소셜네트워크", "비즈니스", "갤러리 및 파일", "재산 처리", "추억 노트")
}
