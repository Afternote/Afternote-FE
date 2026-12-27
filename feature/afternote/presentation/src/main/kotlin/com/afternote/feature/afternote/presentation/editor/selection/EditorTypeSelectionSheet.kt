package com.afternote.feature.afternote.presentation.editor.selection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.afternote.core.ui.modifierextention.bottomBorder
import com.afternote.core.ui.theme.AfternoteDesign
import com.afternote.feature.afternote.domain.AfternoteType
import com.afternote.feature.afternote.presentation.R
import com.afternote.feature.afternote.presentation.editor.toEditScreenLabel

/** 애프터노트 종류를 고르는 시트. 항목이 고정이라 검색은 두지 않는다. */
@Composable
internal fun EditorTypeSelectionSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onTypeSelected: (AfternoteType) -> Unit,
) {
    if (!visible) return
    EditorSelectionSheet(
        title = stringResource(R.string.afternote_editor_type_sheet_title),
        onDismissRequest = onDismissRequest,
    ) {
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(AfternoteType.entries, key = { it.name }) { type ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable(role = Role.Button) { onTypeSelected(type) }
                            .bottomBorder(color = AfternoteDesign.colors.gray3, width = 1.dp)
                            .padding(horizontal = 4.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = type.toEditScreenLabel(),
                        style = AfternoteDesign.typography.bodyBase,
                        color = AfternoteDesign.colors.gray9,
                    )
                }
            }
        }
    }
}
