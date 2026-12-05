package tj.shahrvand.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.ZoneId

@Composable
internal fun EverydayGuidesScreen(language: String) {
    val palette = LocalShahrvandPalette.current
    val month = LocalDate.now(ZoneId.of("Asia/Dushanbe")).monthValue
    val seasonTip = when (month) {
        12, 1, 2 -> lt(language,
            "Зимистон. Пеш аз сафар вазъи роҳи минтақаатонро санҷед. Агар шароит номусоид бошад, барои кору дарс дар хона нақшаи эҳтиётӣ гузоред.",
            "Зима. Перед поездкой проверьте состояние дорог в вашем районе. При плохих условиях запланируйте работу или учёбу дома.",
            "Winter. Check road conditions in your district before travelling. Plan a work or study activity at home if conditions are poor.")
        3, 4, 5 -> lt(language,
            "Баҳор. Агар барои кори берунӣ нақша доред, пешгӯии боришотро барои маҳалли худ бинед. Рӯзи эҳтиётӣ интихоб кунед.",
            "Весна. Для дел на улице проверьте прогноз осадков в своём районе. Выберите запасной день.",
            "Spring. Check local rain forecasts for outdoor plans and choose a backup day.")
        6, 7, 8 -> lt(language,
            "Тобистон. Пешгӯии маҳалли худро бинед. Вақти кори берунӣ ва кори дохили хонаро мувофиқи шароит интихоб кунед.",
            "Лето. Посмотрите прогноз для своего района. Выберите время для дел на улице и в помещении с учётом условий.",
            "Summer. Consult your local forecast and plan outdoor and indoor work around actual conditions.")
        else -> lt(language,
            "Тирамоҳ. Пеш аз кори берунӣ дарозии рӯз ва пешгӯии маҳалли худро ба назар гиред. Барои рӯзи номусоид кори дохили хонаро интихоб кунед.",
            "Осень. Перед делами на улице учтите световой день и местный прогноз. Подготовьте занятие в помещении на случай непогоды.",
            "Autumn. For outdoor plans, check daylight and the local forecast. Choose an indoor task for bad weather.")
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(lt(language, "Дониши рӯзгор", "Практические памятки", "Everyday guides"),
                style = MaterialTheme.typography.headlineSmall, color = palette.ink)
        }
        item {
            GuideCard(
                lt(language, "Буҷаи харид", "Бюджет покупок", "A shopping budget"),
                lt(language,
                    "Маблағи дастрасро нависед ва аввал хароҷоти заруриро ҷудо кунед. Мисол: аз 100 сомонӣ барои роҳ 15 ва барои маҳсулот 60 сомонӣ ҷудо кунед. Бақияи нақша 25 сомонӣ аст.",
                    "Запишите доступную сумму и сначала выделите обязательные расходы. Например, из 100 сомони отложите 15 на дорогу и 60 на продукты. В плане останется 25 сомони.",
                    "Write down how much you have and reserve money for essentials first. For example, set aside TJS 15 for transport and TJS 60 for groceries from TJS 100. Your planned remainder is TJS 25.")
            )
        }
        item {
            GuideCard(
                lt(language, "Хабари шубҳанок", "Подозрительное сообщение", "Suspicious messages"),
                lt(language,
                    "Агар касе парол, рамзи яккарата ё пардохт талаб кунад, ба пайванди паём нагузаред. Барнома ё сомонаи расмиро худатон кушоед ва аз роҳи тамоси нашршуда хабарро санҷед.",
                    "Если просят пароль, одноразовый код или платёж, не переходите по ссылке из сообщения. Самостоятельно откройте официальное приложение или сайт и проверьте запрос по опубликованным контактам.",
                    "If a message asks for a password, one-time code or payment, avoid its links. Open the official app or site yourself and verify the request using a published contact channel.")
            )
        }
        item {
            GuideCard(
                lt(language, "Маълумоти хизматрасонӣ", "Сведения об услугах", "Service information"),
                lt(language,
                    "Барои санадҳо ва хизматрасонӣ санаи навсозӣ, номи идораи масъул ва маълумоти тамосро дар саҳифаи расмӣ санҷед. Нусхаи ҳуҷҷатро танҳо бо роҳи расмии қабул фиристед.",
                    "Для документов и услуг сверяйте дату обновления, ответственное ведомство и контакты на официальной странице. Передавайте копии документов через официальный канал приёма.",
                    "Check the update date, responsible agency and contact details on the official page. Share document copies through its designated submission channel.")
            )
        }
        item {
            GuideCard(
                lt(language, "Нақшаи фасл", "Сезонный план", "Seasonal planning"),
                seasonTip + " " + lt(language, "Ин пешгӯии зинда нест.", "Это не текущий прогноз.", "This is general planning guidance."),
                lt(language, "Пешгӯии расмии Тоҷикистон", "Официальный прогноз Таджикистана", "Tajikistan official forecast"),
                lt(language, "Пайванд кушода нашуд.", "Не удалось открыть ссылку.", "Could not open the link.")
            )
        }
    }
}

@Composable
private fun GuideCard(title: String, body: String, forecastLabel: String? = null, openError: String = "") {
    val palette = LocalShahrvandPalette.current
    val uriHandler = LocalUriHandler.current
    var linkFailed by remember { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = palette.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, color = palette.ink, fontWeight = FontWeight.Bold)
            Text(body, color = palette.muted)
            if (forecastLabel != null) {
                TextButton(onClick = {
                    linkFailed = try {
                        uriHandler.openUri("https://www.meteo.tj/tj/")
                        false
                    } catch (_: IllegalArgumentException) {
                        true
                    }
                }) { Text(forecastLabel) }
                if (linkFailed) Text(openError, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
