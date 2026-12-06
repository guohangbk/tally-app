package io.github.guohangbk.tally.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.guohangbk.tally.ui.design.Hairline
import io.github.guohangbk.tally.ui.design.InlineIcon
import io.github.guohangbk.tally.ui.design.TallyCard
import io.github.guohangbk.tally.ui.design.TallyTag
import io.github.guohangbk.tally.ui.design.TallyType
import io.github.guohangbk.tally.ui.design.TagTone
import io.github.guohangbk.tally.ui.design.tallyColors

internal data class ProBenefitRow(
    val label: String,
    val free: String,
    val pro: String,
)

internal val proBenefitRows = listOf(
    ProBenefitRow("账本", "3 个", "无限"),
    ProBenefitRow("主题皮肤", "3 套", "全部"),
    ProBenefitRow("周期记账", "3 个", "无限"),
    ProBenefitRow("分期管理", "3 个", "无限"),
    ProBenefitRow("通知自动记账", "—", "支持"),
    ProBenefitRow("AI 提取", "—", "支持"),
    ProBenefitRow("新功能抢先体验", "—", "抢先"),
)

@Composable
internal fun ProHero(pro: Boolean) {
    val colors = tallyColors
    TallyCard(
        corner = 20,
        contentPadding = 18.dp,
        borderColor = colors.gold.copy(alpha = 0.28f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "塔莉 Pro",
                        style = TallyType.screenTitle.copy(fontSize = 23.sp, lineHeight = 27.sp),
                        color = colors.ink,
                    )
                    if (pro) {
                        TallyTag(text = "已激活", tone = TagTone.GOLD)
                    }
                }
                Spacer(Modifier.height(7.dp))
                TallyTag(text = "一次买断 · 永久可用", tone = TagTone.GOLD)
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(colors.glow),
                contentAlignment = Alignment.Center,
            ) {
                InlineIcon(
                    iconKey = "spark",
                    contentDescription = null,
                    size = 24.dp,
                    tint = colors.onGlow,
                )
            }
        }
    }
}

@Composable
internal fun ProBenefitTable() {
    val colors = tallyColors
    TallyCard(
        corner = 18,
        contentPadding = 0.dp,
        borderColor = colors.line,
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth().height(43.dp)) {
                HeaderCell(
                    text = "权益",
                    modifier = Modifier.weight(1.35f),
                    align = TextAlign.Start,
                )
                HeaderCell(
                    text = "免费版",
                    modifier = Modifier.weight(0.85f),
                    align = TextAlign.Center,
                )
                HeaderCell(
                    text = "Pro",
                    modifier = Modifier.weight(0.85f),
                    align = TextAlign.Center,
                    highlight = true,
                )
            }
            proBenefitRows.forEach { row ->
                Hairline()
                Row(modifier = Modifier.fillMaxWidth().height(46.dp)) {
                    ComparisonCell(
                        text = row.label,
                        modifier = Modifier.weight(1.35f),
                        align = TextAlign.Start,
                        color = colors.ink,
                        fontWeight = FontWeight.Medium,
                    )
                    ComparisonCell(
                        text = row.free,
                        modifier = Modifier.weight(0.85f),
                        align = TextAlign.Center,
                        color = colors.ink2,
                    )
                    ComparisonCell(
                        text = row.pro,
                        modifier = Modifier.weight(0.85f),
                        align = TextAlign.Center,
                        color = colors.onGlow,
                        fontWeight = FontWeight.SemiBold,
                        highlight = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderCell(
    text: String,
    modifier: Modifier,
    align: TextAlign,
    highlight: Boolean = false,
) {
    val colors = tallyColors
    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(if (highlight) colors.glow else colors.paper.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp),
        contentAlignment = if (align == TextAlign.Start) Alignment.CenterStart else Alignment.Center,
    ) {
        Text(
            text = text,
            fontSize = 11.5.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = align,
            color = if (highlight) colors.onGlow else colors.ink3,
            maxLines = 1,
        )
    }
}

@Composable
private fun ComparisonCell(
    text: String,
    modifier: Modifier,
    align: TextAlign,
    color: Color,
    fontWeight: FontWeight = FontWeight.Normal,
    highlight: Boolean = false,
) {
    val colors = tallyColors
    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(if (highlight) colors.glow.copy(alpha = 0.55f) else Color.Transparent)
            .padding(horizontal = 10.dp),
        contentAlignment = if (align == TextAlign.Start) Alignment.CenterStart else Alignment.Center,
    ) {
        Text(
            text = text,
            fontSize = 12.5.sp,
            lineHeight = 16.sp,
            fontWeight = fontWeight,
            textAlign = align,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
