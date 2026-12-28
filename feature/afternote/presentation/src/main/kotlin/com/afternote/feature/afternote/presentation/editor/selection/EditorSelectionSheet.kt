package com.afternote.feature.afternote.presentation.editor.selection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import com.afternote.core.ui.theme.AfternoteDesign

/** 에디터 선택 시트의 공통 틀. 손잡이와 제목 아래에 [content]를 놓는다. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditorSelectionSheet(
    title: String,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Layoutlib Preview는 ModalBottomSheet의 별도 창을 캡처하지 못하므로 같은 본문을 직접 렌더한다.
    if (LocalInspectionMode.current) {
        EditorSelectionSheetBody(title = title, content = content)
        return
    }
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AfternoteDesign.colors.white,
        dragHandle = null,
    ) {
        EditorSelectionSheetBody(title = title, content = content)
    }
}

@Composable
private fun EditorSelectionSheetBody(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(8.dp))
        Box(
            modifier =
                Modifier
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AfternoteDesign.colors.gray3),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = AfternoteDesign.typography.bodyLargeB,
            color = AfternoteDesign.colors.gray9,
        )
        Spacer(Modifier.height(20.dp))
        content()
        Spacer(Modifier.height(24.dp))
    }
}
