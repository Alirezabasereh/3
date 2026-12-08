package com.finora.app.ui.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.finora.app.core.AppController
import com.finora.app.finance.Finance
import com.finora.app.ui.common.FText
import com.finora.app.ui.common.FaGlyph
import com.finora.app.ui.common.FaIcon
import com.finora.app.ui.common.boxShadow
import com.finora.app.ui.theme.Finora
import com.finora.app.ui.theme.rgba

/**
 * The analytics page («تحلیل مالی»). Stage 4a: split pie, weekly bars and the monthly report.
 * The other cards of the web page (month pace, loan summary, calendar, trend / compare / peak months,
 * health score, weekday, heat-map, donut) follow in the next sub-stages.
 */
@Composable
fun AnalyticsScreen(controller: AppController, onProfile: () -> Unit) {
    val c = Finora.colors
    val data by controller.data.collectAsState()
    val exclude by controller.excludeLoans.collectAsState()
    val viewing by controller.viewingMonthKey.collectAsState()
    val tick by controller.tick.collectAsState()

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenWidth = maxWidth.value
        val fin = remember(data, exclude, viewing, tick) {
            Finance(data, controller.zone, System.currentTimeMillis(), exclude, viewing)
        }
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 14.dp, top = 18.dp, end = 14.dp, bottom = 106.dp)
        ) {
            // ── page head (.page-title-wrap.profile-page-head) ──
            Row(
                Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    FText("تحلیل مالی", 14.4f, Modifier.padding(bottom = 6.dp), FontWeight.Bold, c.text)
                    FText("بر اساس تراکنش‌های ثبت شده", 14.4f, color = c.muted, lineHeight = 25f)
                }
                val shape = RoundedCornerShape(18.dp)
                Box(
                    Modifier
                        .size(width = 52.dp, height = 54.dp)
                        .then(
                            if (c.isLight) Modifier.boxShadow(rgba(15, 23, 42, .18f), offsetY = 8.dp, blur = 22.dp, spread = (-8).dp, radius = 18.dp)
                            else Modifier.boxShadow(rgba(0, 0, 0, .28f), offsetY = 18.dp, blur = 50.dp, radius = 18.dp)
                        )
                        .clip(shape)
                        .background(if (c.isLight) Color.White else rgba(255, 255, 255, .07f))
                        .border(1.dp, if (c.isLight) rgba(15, 23, 42, .10f) else rgba(255, 255, 255, .10f), shape)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onProfile),
                    contentAlignment = Alignment.Center
                ) { FaIcon(FaGlyph.USER, 16f, color = c.text) }
            }

            // `.card` has margin-bottom:16px and the grid has gap:16px, so stacked cards sit 32dp apart;
            // the monthly report card overrides its margin to 12px (28dp).
            PieCard(fin, exclude, { controller.setExcludeLoans(it) }, screenWidth)
            Spacer(Modifier.height(32.dp))
            WeeklyCard(fin, screenWidth)
            Spacer(Modifier.height(32.dp))
            MonthlyReportCard(fin)
            Spacer(Modifier.height(12.dp)) // the report card's own margin-bottom
        }
    }
}
