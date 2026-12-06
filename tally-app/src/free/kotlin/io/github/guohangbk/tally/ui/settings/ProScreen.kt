package io.github.guohangbk.tally.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.guohangbk.tally.ui.design.ButtonVariant
import io.github.guohangbk.tally.ui.design.TallyButton
import io.github.guohangbk.tally.ui.design.TallyCard
import io.github.guohangbk.tally.ui.design.TallySectionLabel
import io.github.guohangbk.tally.ui.design.TallyTag
import io.github.guohangbk.tally.ui.design.TallyToast
import io.github.guohangbk.tally.ui.design.TagTone
import io.github.guohangbk.tally.ui.design.ToastTone
import io.github.guohangbk.tally.ui.design.tallyColors
import io.github.guohangbk.tally.ui.shell.TallyTopBar

/** 免费版没有激活体系：权益页与 Pro 版一致，购买入口跳官网。 */
private const val PRO_PAGE_URL = "https://tally.guohang.asia/#pro"

@Composable
fun ProScreen(onBack: () -> Unit) {
    val colors = tallyColors
    val context = LocalContext.current

    fun openPurchase() {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRO_PAGE_URL)))
        }.onFailure {
            TallyToast.show("打不开浏览器：${it.message ?: "未知原因"}", ToastTone.ERROR)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(colors.paper)) {
        TallyTopBar(
            title = "塔莉 Pro",
            onBack = onBack,
            trailing = { TallyTag(text = "免费版", tone = TagTone.NEUTRAL) },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 15.dp),
        ) {
            Spacer(Modifier.height(4.dp))
            ProHero(pro = false)

            TallySectionLabel("购买")
            TallyCard(corner = 17, contentPadding = 12.dp, borderColor = colors.line) {
                TallyButton(
                    label = "去官网购买 Pro",
                    onClick = { openPurchase() },
                    variant = ButtonVariant.GOLD,
                    height = 42,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            TallySectionLabel("权益对比")
            ProBenefitTable()

            Spacer(Modifier.height(24.dp))
        }
    }
}
