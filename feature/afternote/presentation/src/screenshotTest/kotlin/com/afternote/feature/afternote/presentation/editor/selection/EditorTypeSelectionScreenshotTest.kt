package com.afternote.feature.afternote.presentation.editor.selection

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.afternote.core.ui.theme.AfternoteTheme
import com.afternote.feature.afternote.presentation.R
import com.android.tools.screenshot.PreviewTest

@PreviewTest
@Preview(showBackground = true)
@Composable
internal fun editorTypeSelectionSheetScreenshot() {
    AfternoteTheme {
        EditorTypeSelectionSheet(
            visible = true,
            onDismissRequest = {},
            onTypeSelected = {},
        )
    }
}

@PreviewTest
@Preview(showBackground = true)
@Composable
internal fun editorTypeSelectionFieldScreenshot() {
    AfternoteTheme {
        Box(modifier = Modifier.padding(20.dp)) {
            EditorSelectionField(
                label = stringResource(R.string.afternote_editor_label_category),
                value = stringResource(R.string.afternote_editor_category_social),
                onClick = {},
            )
        }
    }
}

// 수정 모드의 종류 필드 — 값과 하단선은 유지하고 셰브론과 선택 동작은 없앤다 (#951).
@PreviewTest
@Preview(showBackground = true)
@Composable
internal fun editorTypeSelectionDisabledFieldScreenshot() {
    AfternoteTheme {
        Box(modifier = Modifier.padding(20.dp)) {
            EditorSelectionField(
                label = stringResource(R.string.afternote_editor_label_category),
                value = stringResource(R.string.afternote_editor_category_social),
                onClick = {},
                enabled = false,
            )
        }
    }
}
