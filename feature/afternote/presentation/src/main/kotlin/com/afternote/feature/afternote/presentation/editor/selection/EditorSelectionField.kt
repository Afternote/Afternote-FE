package com.afternote.feature.afternote.presentation.editor.selection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.afternote.core.ui.modifierextention.bottomBorder
import com.afternote.core.ui.theme.AfternoteDesign
import com.afternote.feature.afternote.presentation.R
import com.afternote.feature.afternote.presentation.editor.EditorSectionLabel

/**
 * 선택 시트를 여는 접힌 필드.
 *
 * @param placeholder [value]가 비어 있을 때 흐리게 보여 줄 안내 문구
 * @param isRequired 라벨에 필수 점을 붙일지 여부
 * @param enabled false이면 값은 그대로 보여 주고 클릭 동작과 셰브론을 없앤다
 */
@Composable
internal fun EditorSelectionField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    isRequired: Boolean = false,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        EditorSectionLabel(
            text = label,
            isRequired = isRequired,
            style = AfternoteDesign.typography.captionLargeR,
            color = AfternoteDesign.colors.gray7,
        )
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .then(
                        if (enabled) {
                            Modifier.clickable(role = Role.Button, onClick = onClick)
                        } else {
                            Modifier
                        },
                    ).bottomBorder(color = AfternoteDesign.colors.gray3, width = 0.58.dp)
                    .padding(top = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val showPlaceholder = value.isBlank()
            Text(
                text = if (showPlaceholder) placeholder else value,
                modifier = Modifier.weight(1f),
                style = AfternoteDesign.typography.bodyBase,
                color = if (showPlaceholder) AfternoteDesign.colors.gray5 else AfternoteDesign.colors.gray8,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (enabled) {
                Icon(
                    painter = painterResource(R.drawable.afternote_ic_dropdown_vector),
                    contentDescription = null,
                    tint = AfternoteDesign.colors.gray8,
                )
            }
        }
    }
}
