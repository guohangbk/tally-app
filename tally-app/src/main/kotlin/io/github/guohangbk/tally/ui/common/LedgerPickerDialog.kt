package io.github.guohangbk.tally.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.guohangbk.tally.ui.design.ButtonVariant
import io.github.guohangbk.tally.ui.design.Hairline
import io.github.guohangbk.tally.ui.design.InlineIcon
import io.github.guohangbk.tally.ui.design.TallyButton
import io.github.guohangbk.tally.ui.design.TallyType
import io.github.guohangbk.tally.ui.design.tallyColors

data class LedgerPickerChoice(
    val id: String?,
    val label: String,
    val note: String? = null,
)

/** 全站统一的账本选择弹窗：账本多时内部滚动，比一排横向胶囊更容易找。 */
@Composable
fun LedgerPickerDialog(
    title: String,
    subtitle: String?,
    choices: List<LedgerPickerChoice>,
    selectedId: String?,
    onPick: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = tallyColors
    val shape = RoundedCornerShape(20.dp)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(shape)
                .background(colors.card)
                .border(1.dp, colors.line, shape)
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Text(title, style = TallyType.screenTitle, color = colors.ink)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = TallyType.helper, color = colors.ink3)
            }
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                choices.forEachIndexed { index, choice ->
                    if (index > 0) Hairline(Modifier.padding(horizontal = 8.dp))
                    LedgerPickerOption(
                        choice = choice,
                        selected = selectedId == choice.id,
                        onClick = { onPick(choice.id) },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            TallyButton(
                label = "取消",
                onClick = onDismiss,
                variant = ButtonVariant.GHOST,
                height = 34,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LedgerPickerOption(
    choice: LedgerPickerChoice,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = tallyColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(choice.label, style = TallyType.listTitle, color = colors.ink)
            if (!choice.note.isNullOrBlank()) {
                Text(choice.note, style = TallyType.helper, color = colors.ink3)
            }
        }
        if (selected) {
            InlineIcon(
                iconKey = "check",
                contentDescription = "已选择",
                size = 16.dp,
                tint = colors.brand,
            )
        }
    }
}
