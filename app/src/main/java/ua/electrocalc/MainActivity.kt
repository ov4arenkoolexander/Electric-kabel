package ua.electrocalc

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ElectroCalcApp() }
    }
}

private data class CalculatorItem(val title: String, val description: String)

private data class CableGroup(
    val title: String,
    val imageUrl: String,
    val types: String,
    val description: String,
    val material: String,
    val sourceUrl: String
)

private val cableGroups = listOf(
    CableGroup(
        "Силові кабелі",
        "https://kablex.ua/storage/app/media/3-Catalog-category/Kabeli_sylovi_b.jpg",
        "ВВГ, ВВГнг, ВВГнг-LS, ВВГ-П, ВВГнг-П, ВВГнг-LS-П, ВВГз, ВВГзнг, ВВГзнг-LS, ВВГЕ, ВВГЕнг, ВВГЕнг-LS, АВВГ-П, АВВГнг-П, АВВГнг-LS-П, ВБбШв, ВБбШвнг, ВБбШвнг-LS",
        "Для передавання та розподілу електроенергії. Є різні виконання для стаціонарних мереж.",
        "Жили можуть бути мідними або алюмінієвими. Ізоляція та оболонка залежать від конкретної марки й виконання.",
        "https://kablex.ua/katalog"
    ),
    CableGroup(
        "Контрольні кабелі",
        "https://kablex.ua/storage/app/media/3-Catalog-category/Kabeli_kontrolni_b.jpg",
        "КВВГ, КВВГнг, КВВГнг-LS, КВВГз, КВВГзнг, КВВГзнг-LS, КВВГЕ, КВВГЕнг, КВВГЕнг-LS, АКВВГ, КВБбШв, КВБбШвнг, КВБбШвнг-LS",
        "Застосовуються у колах керування, сигналізації та під'єднання стаціонарних електричних апаратів.",
        "Матеріал жил, кількість жил, ізоляція та наявність броні визначаються паспортом конкретного виробу.",
        "https://kablex.ua/katalog"
    ),
    CableGroup(
        "З'єднувальні проводи та шнури",
        "https://kablex.ua/storage/app/media/3-Catalog-category/Shnuri-zednuvalni_b.jpg",
        "ПВС, ПВСнг, ПВСнг-LS, ШВВП, ШВВПнг, ШВВПнг-LS",
        "Гнучкі з'єднувальні вироби для електроприладів та обладнання відповідно до призначення виробника.",
        "Конструкція жил і матеріал ізоляції залежать від типу та конкретної модифікації.",
        "https://kablex.ua/katalog"
    ),
    CableGroup(
        "Проводи для електроустановок",
        "https://kablex.ua/storage/app/media/3-Catalog-category/Droty_dlia_elektroustanovok_b.jpg",
        "ППВ, ППВнг, ППВнг-LS, АППВ, АППВнг, АППВнг-LS, АПВ, АПВнг, АПВнг-LS, ПВ1, ПВ1нг, ПВ1нг-LS, ПВ3, ПВ3нг, ПВ3нг-LS",
        "Проводи для електроустановок; точне призначення та умови використання визначаються паспортом виробу.",
        "Виконання можуть відрізнятися матеріалом жили, гнучкістю та видом ізоляції.",
        "https://kablex.ua/katalog"
    )
)

@Composable
private fun ElectroCalcApp() {
    var selectedScreen by remember { mutableStateOf("home") }
    BackHandler(enabled = selectedScreen != "home") { selectedScreen = "home" }
    val items = listOf(
        CalculatorItem("Навчання", "Основи електрики, позначення та схеми"),
        CalculatorItem("Формули", "Основні електротехнічні формули з поясненнями"),
        CalculatorItem("Каталог кабелів і проводів", "Марки, будова, матеріали та призначення"),
        CalculatorItem("Струм і потужність", "Навчальні поняття та одиниці вимірювання"),
        CalculatorItem("Переріз кабелю", "Що означає переріз і від чого залежать характеристики"),
        CalculatorItem("Падіння напруги", "Пояснення явища та його чинників"),
        CalculatorItem("Автоматичний вимикач", "Призначення та маркування апаратів"),
        CalculatorItem("Збережені розрахунки", "Історія навчальних нотаток"),
        CalculatorItem("Налаштування", "Оновлення та інформація")
    )
    val premiumColors = darkColorScheme(
        primary = Color(0xFF55E6D0),
        onPrimary = Color(0xFF062A28),
        secondary = Color(0xFF8FAEFF),
        background = Color(0xFF090F17),
        surface = Color(0xFF121C28),
        surfaceVariant = Color(0xFF1B2938),
        onBackground = Color(0xFFF2F6FA),
        onSurface = Color(0xFFF2F6FA),
        onSurfaceVariant = Color(0xFFAFBECC)
    )
    MaterialTheme(colorScheme = premiumColors) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF090F17)) {
            AnimatedContent(targetState = selectedScreen, transitionSpec = {
                androidx.compose.animation.fadeIn(tween(220)) togetherWith
                    androidx.compose.animation.fadeOut(tween(160))
            }, label = "screen_transition") { catalogVisible ->
            if (catalogVisible == "catalog") {
                CableCatalogScreen(onBack = { selectedScreen = "home" })
            } else if (catalogVisible == "formulas") {
                FormulaReferenceScreen(onBack = { selectedScreen = "home" })
            } else if (catalogVisible == "learning") {
                LearningScreen(section = "Навчання", onBack = { selectedScreen = "home" })
            } else if (catalogVisible != "home") {
                LearningScreen(section = catalogVisible, onBack = { selectedScreen = "home" })
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color(0xFF101D2B), Color(0xFF090F17)))
                    ).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().background(
                                Brush.linearGradient(listOf(Color(0xFF173C49), Color(0xFF17263B), Color(0xFF20213A)))
                            ).padding(22.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text("ELECTROCALC", color = Color(0xFF55E6D0), style = MaterialTheme.typography.labelLarge)
                                Text("Розумні електророзрахунки", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                                Text("Інструменти та довідник в одному місці", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD0DCE8))
                            }
                        }
                    }
                    Text("Інструменти", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        "Довідкові матеріали та розрахунки. Технічні параметри потрібно звіряти з паспортом конкретного виробу.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFAFBECC)
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 150.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(items) { item ->
                            val symbol = when (item.title) {
                                "Струм і потужність" -> "ϟ"
                                "Переріз кабелю" -> "⌁"
                                "Падіння напруги" -> "↘"
                                "Автоматичний вимикач" -> "⏚"
                                "Збережені розрахунки" -> "▤"
                                "Каталог кабелів і проводів" -> "▥"
                                "Навчання" -> "▰"
                                "Формули" -> "ƒ"
                                else -> "⚙"
                            }
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(tween(420)) + slideInVertically(
                                    animationSpec = tween(420),
                                    initialOffsetY = { it / 5 }
                                )
                            ) {
                                Card(
                                    modifier = Modifier.fillMaxWidth().animateContentSize()
                                        .clickable {
                                            selectedScreen = when (item.title) {
                                                "Каталог кабелів і проводів" -> "catalog"
                                                "Формули" -> "formulas"
                                                "Навчання" -> "learning"
                                                else -> item.title
                                            }
                                        },
                                    shape = RoundedCornerShape(22.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF26394A)),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF142130)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                                ) {
                                    Column(modifier = Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                                        Box(
                                            modifier = Modifier.background(
                                                Brush.linearGradient(listOf(Color(0xFF24515A), Color(0xFF263B59))),
                                                RoundedCornerShape(14.dp)
                                            ).padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Text(symbol, color = Color(0xFF65F0D9), fontSize = 23.sp)
                                        }
                                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = Color(0xFFAFBECC))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
private fun CableCatalogScreen(onBack: () -> Unit) {
    var searchText by remember { mutableStateOf("") }
    var expandedGroups by remember { mutableStateOf(setOf<String>()) }
    val filteredGroups = cableGroups.filter { group ->
        val query = searchText.trim()
        query.isEmpty() || group.title.contains(query, ignoreCase = true) ||
            group.types.contains(query, ignoreCase = true) ||
            group.description.contains(query, ignoreCase = true) ||
            group.material.contains(query, ignoreCase = true) ||
            groupDetails(group.title).contains(query, ignoreCase = true)
    }
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF090F17)).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Каталог кабелів і проводів", style = MaterialTheme.typography.headlineSmall, color = Color.White)
            TextButton(onClick = onBack) { Text("Назад") }
        }
        Text(
            "Огляд основних груп продукції за каталогом Kablex. Зображення є ілюстраціями груп, а не фото кожної окремої модифікації.",
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Пошук кабелю або марки") },
            singleLine = true
        )
        if (filteredGroups.isEmpty()) {
            Text("За цим запитом нічого не знайдено.", style = MaterialTheme.typography.bodyMedium)
        }
        filteredGroups.forEach { group ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF142130)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AsyncImage(
                        model = group.imageUrl,
                        contentDescription = group.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(170.dp)
                            .clip(RoundedCornerShape(17.dp))
                    )
                    Text(group.title, style = MaterialTheme.typography.titleLarge)
                    Text("Марки: ${group.types}", style = MaterialTheme.typography.bodyMedium)
                    Text(group.description, style = MaterialTheme.typography.bodyMedium)
                    Text("Матеріали та будова: ${group.material}", style = MaterialTheme.typography.bodySmall)
                    val autoExpanded = searchText.trim().length >= 2 &&
                        (group.types.contains(searchText.trim(), ignoreCase = true) ||
                            groupDetails(group.title).contains(searchText.trim(), ignoreCase = true))
                    val detailsExpanded = group.title in expandedGroups || autoExpanded
                    TextButton(onClick = {
                        expandedGroups = if (group.title in expandedGroups) expandedGroups - group.title else expandedGroups + group.title
                    }) {
                        Text(if (detailsExpanded) "Згорнути описи марок" else "Показати описи марок")
                    }
                    if (detailsExpanded) {
                        Text(groupDetails(group.title), style = MaterialTheme.typography.bodyMedium, color = Color(0xFFE0E8F0))
                    }
                }
            }
        }
        Text("Номінальні перерізи жил — довідкові значення", style = MaterialTheme.typography.titleMedium)
        Text(
            "Поширені номінальні значення за метричною системою: 0,5 · 0,75 · 1 · 1,5 · 2,5 · 4 · 6 · 10 · 16 · 25 · 35 · 50 · 70 · 95 · 120 · 150 · 185 · 240 · 300 · 400 · 500 · 630 мм². Це приклади типорозмірів, а не повний перелік для кожної марки кабелю.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            "IEC 60228:2023 визначає номінальні площі перерізу провідників у широкому діапазоні. Наявність конкретного перерізу залежить від стандарту та каталогу виробника для відповідного типу виробу.",
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            "Перерізи та допустимі параметри відрізняються залежно від марки, кількості жил і конструкції. У застосунку не показується універсальне навантаження для марки: його не існує без урахування умов та паспорта виробу. Підбір для реальної електроустановки має перевіряти кваліфікований фахівець.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}


private fun groupDetails(title: String): String = when (title) {
    "Силові кабелі" -> """
        РОЗШИФРУВАННЯ ОСНОВНИХ ЛІТЕР
        Для традиційного маркування цього сімейства: А на початку означає алюмінієву жилу; якщо А немає — зазвичай мідну. Перша В — ізоляція жил із ПВХ-пластикату, друга В — зовнішня оболонка з ПВХ. Г означає відсутність броні/захисного покриву. Це умовна система позначень старих типів; остаточне значення завжди звіряють зі стандартом і паспортом конкретного виробу.
        
        ВВГ
        Матеріали й будова: мідні струмопровідні жили, ПВХ-ізоляція кожної жили, спільна зовнішня ПВХ-оболонка; без броні. Форма, кількість жил, переріз і номінальна напруга залежать від виконання.
        Літери: В — ПВХ-ізоляція жил; В — ПВХ-оболонка; Г — без броньованого захисного покриву.
        Де застосовують: у стаціонарних силових мережах будівель і споруд, у приміщеннях та кабельних спорудах, коли умови прокладання відповідають паспорту і немає ризику механічного пошкодження.
        
        ВВГнг
        Основа та матеріали такі самі, як у ВВГ; додатковий індекс «нг» означає, що конкретне виконання пройшло нормовані випробування на нерозповсюдження горіння за визначених умов, зокрема під час групового прокладання, якщо це зазначено в документації.
        Де застосовують: у мережах та кабельних трасах, де проєктом передбачені відповідні показники пожежної безпеки. Індекс не означає, що кабель є негорючим.
        
        ВВГнг-LS
        Мідні жили, ПВХ-ізоляція та оболонка зі спеціальною композицією з нормованими характеристиками. «нг» — нерозповсюдження горіння; LS — Low Smoke, знижене димоутворення та корозійна активність газів у межах стандарту виробу.
        Де застосовують: у будівлях і спорудах, де проєктом передбачені кабелі з відповідними показниками пожежної безпеки та димоутворення.
        
        ВВГ-П
        «П» означає плоске конструктивне виконання. Усередині — мідні жили з ПВХ-ізоляцією, зовні — спільна ПВХ-оболонка. Геометрія жил і оболонки визначається виробником.
        Де застосовують: у стаціонарних силових мережах у дозволених виробником умовах, коли потрібна саме плоска форма кабелю.
        
        ВВГнг-П
        Плоский ВВГ із мідними жилами та ПВХ-ізоляцією/оболонкою; «нг» вказує на нормоване нерозповсюдження горіння, «П» — на плоску форму.
        Де застосовують: там, де проєктом передбачене плоске виконання з відповідними показниками нерозповсюдження горіння.
        
        ВВГнг-LS-П
        Плоске виконання ВВГ із характеристиками «нг» та LS. Матеріал провідників — мідь; ізоляція жил і зовнішня оболонка — спеціальні ПВХ-композиції згідно з паспортом.
        Де застосовують: у стаціонарних мережах об'єктів, де специфікація вимагає плоский кабель із нормованими пожежними та димовими характеристиками.
        
        ВВГз
        Літера «з» означає заповнення проміжків між ізольованими жилами. Основні матеріали — мідь і ПВХ-композиції; склад заповнювача зазначається виробником.
        Де застосовують: у стаціонарних мережах за умовами, визначеними паспортом; заповнення формує конструкцію кабелю та може впливати на його форму.
        
        ВВГзнг
        ВВГз із заповненням між жилами та нормованою характеристикою нерозповсюдження горіння. «з» — заповнення, «нг» — властивість щодо поширення горіння.
        Де застосовують: у кабельних трасах, де проєктом передбачене таке виконання та відповідна група прокладання.
        
        ВВГзнг-LS
        Заповнений ВВГ із мідними жилами, ПВХ-ізоляцією та оболонкою зі спеціальної композиції; «нг» — нерозповсюдження горіння, LS — знижене димоутворення.
        Де застосовують: у стаціонарних мережах об'єктів із вимогами до пожежних характеристик кабелю.
        
        ВВГЕ
        «Е» позначає екрановане виконання. До складу додається екран (його матеріал і конструкція — за паспортом); основні жили — мідні, ізоляція та оболонка — ПВХ-композиції.
        Де застосовують: у колах, де конструкцією проєкту передбачено екранування для зменшення впливу електромагнітних завад. Екран не замінює захисний провідник PE.
        
        ВВГЕнг
        Екранований ВВГ із мідними жилами та нормованою характеристикою нерозповсюдження горіння. Точний тип екрана визначається паспортом.
        Де застосовують: у стаціонарних мережах із вимогами до екранування та пожежних властивостей.
        
        ВВГЕнг-LS
        Екрановане виконання ВВГ з індексами «нг» і LS. Матеріал екрана, покриття та характеристики диму перевіряють у технічній документації.
        Де застосовують: там, де одночасно потрібні екранування та нормовані пожежні/димові характеристики.
        
        АВВГ-П
        Початкова А означає алюмінієві струмопровідні жили; В — ПВХ-ізоляція жил; друга В — ПВХ-оболонка; Г — без броні; П — плоске виконання.
        Де застосовують: у стаціонарних силових мережах, якщо алюмінієві жили та параметри виробу дозволені проєктом і паспортом.
        
        АВВГнг-П
        Плоский силовий кабель з алюмінієвими жилами, ПВХ-ізоляцією та ПВХ-оболонкою; «нг» — нормована властивість нерозповсюдження горіння.
        Де застосовують: у стаціонарних мережах, де проєктом обрано алюмінієвий провідник і потрібне відповідне плоске виконання з пожежними характеристиками.
        
        АВВГнг-LS-П
        Алюмінієві жили, ПВХ-ізоляція, ПВХ-оболонка спеціальної композиції; «нг» — нерозповсюдження горіння, LS — знижене димоутворення, П — плоска форма.
        Де застосовують: у стаціонарних силових мережах об'єктів із відповідними вимогами проєкту до матеріалу жил, форми та пожежних характеристик.
        
        ВБбШв
        Силовий кабель із мідними жилами, ізоляцією жил, внутрішніми конструктивними шарами, бронею зі сталевих стрічок та зовнішнім захисним шлангом/оболонкою. Точні матеріали кожного шару залежать від виробника.
        У традиційному позначенні БбШв описує броньовану конструкцію зі сталевими стрічками та зовнішнім шлангом із ПВХ; точне трактування елементів маркування звіряють із нормативним документом.
        Де застосовують: у стаціонарних кабельних лініях, де проєктом потрібен механічний захист від визначених зовнішніх впливів. Броня не робить кабель придатним для будь-якого ґрунту чи способу прокладання.
        
        ВБбШвнг
        Броньоване виконання ВБбШв із мідними жилами та нормованою характеристикою нерозповсюдження горіння. Броня — сталеві стрічки; зовнішній захисний шланг — матеріал за паспортом.
        Де застосовують: у стаціонарних мережах, де одночасно передбачені механічний захист і відповідні показники горіння.
        
        ВБбШвнг-LS
        Броньований силовий кабель із мідними жилами, сталевою стрічковою бронею та оболонкою зі спеціальної композиції; «нг» — нерозповсюдження горіння, LS — знижене димоутворення.
        Де застосовують: на об'єктах, де проєктом визначені вимоги до механічного захисту та пожежних/димових властивостей.
    """.trimIndent()
    "Контрольні кабелі" -> """
        ЯК ЧИТАТИ ПОЗНАЧЕННЯ
        К — контрольний кабель; А на початку — алюмінієві жили (без А у традиційній системі — мідні); В — ПВХ-ізоляція; друга В — ПВХ-оболонка; Г — без броні. Е — екран; з — заповнення; БбШв — броньоване виконання зі сталевими стрічками та зовнішнім шлангом. Позначення конкретної серії підтверджуйте паспортом.
        
        КВВГ
        Мідні струмопровідні жили, ПВХ-ізоляція кожної жили, спільна ПВХ-оболонка, без броні. Кількість жил і переріз можуть бути різними залежно від моделі.
        К — контрольний; В — ізоляція жил із ПВХ; В — зовнішня ПВХ-оболонка; Г — без броньованого покриву.
        Де застосовують: для кіл контролю, сигналізації, вимірювання та керування, для приєднання стаціонарних апаратів і збірок відповідно до паспорта.
        
        КВВГнг
        Конструкція КВВГ з додатковою нормованою характеристикою нерозповсюдження горіння. «нг» не означає негорючість.
        Де застосовують: у колах контролю та керування на об'єктах, де документація вимагає відповідних властивостей під час прокладання кабельних ліній.
        
        КВВГнг-LS
        Контрольний кабель із мідними жилами, ПВХ-ізоляцією та оболонкою зі спеціальної композиції; «нг» — нерозповсюдження горіння, LS — знижене димоутворення.
        Де застосовують: у системах контролю, сигналізації та керування на об'єктах із підвищеними вимогами до пожежних характеристик.
        
        КВВГз
        КВВГ із заповненням проміжків між жилами. Заповнювач, його склад і роль у конструкції визначаються документацією виробника.
        Де застосовують: у контрольних колах, якщо потрібна саме така конструкція кабелю та умови відповідають паспорту.
        
        КВВГзнг
        Заповнений контрольний кабель із нормованою характеристикою нерозповсюдження горіння.
        Де застосовують: у контрольних і керувальних мережах, де проєктом передбачене заповнене виконання з відповідними пожежними властивостями.
        
        КВВГзнг-LS
        Заповнений КВВГ із властивостями «нг» та LS. Матеріали заповнення й оболонки перевіряють за паспортом.
        Де застосовують: у контрольних мережах об'єктів із відповідними вимогами до конструкції, горіння та димоутворення.
        
        КВВГЕ
        Екранований контрольний кабель: мідні жили, ПВХ-ізоляція, екран (матеріал/тип за паспортом) і зовнішня оболонка. Літера Е позначає екрановане виконання.
        Де застосовують: у сигнальних, вимірювальних і контрольних колах, де проєктом передбачено зменшення впливу електромагнітних завад. Екран не є автоматично PE.
        
        КВВГЕнг
        Екранований КВВГ із нормованою характеристикою нерозповсюдження горіння.
        Де застосовують: у контрольних колах із вимогами до екранування та пожежних властивостей.
        
        КВВГЕнг-LS
        Екранований контрольний кабель із властивостями «нг» і LS. Точне виконання екрана та матеріалів — за паспортом.
        Де застосовують: у контрольних і сигнальних системах, де необхідні екранування та нормовані характеристики димоутворення.
        
        АКВВГ
        Контрольний кабель з алюмінієвими жилами, ПВХ-ізоляцією та ПВХ-оболонкою; А — алюміній, К — контрольний, ВВ — ізоляція та оболонка з ПВХ, Г — без броні.
        Де застосовують: у стаціонарних контрольних колах, коли алюмінієві жили прямо передбачені документацією та сумісні з апаратурою/з'єднаннями.
        
        КВБбШв
        Контрольний кабель із мідними жилами та броньованою конструкцією. Броня зазвичай виконана сталевими стрічками; зовнішній захисний шланг — матеріал за паспортом.
        Де застосовують: у стаціонарних контрольних лініях, де потрібен механічний захист, визначений проєктом.
        
        КВБбШвнг
        Броньований контрольний кабель із нормованою характеристикою нерозповсюдження горіння.
        Де застосовують: у контрольних мережах, де одночасно передбачені броня та відповідні показники горіння.
        
        КВБбШвнг-LS
        Броньоване контрольне виконання з властивостями «нг» і LS; матеріали жил, ізоляції, броні та зовнішнього шланга — за паспортом.
        Де застосовують: у стаціонарних контрольних мережах із вимогами до механічного захисту та пожежних/димових характеристик.
        
        Контрольний кабель не слід автоматично вважати силовим: призначення, робочі параметри, допустиме середовище та спосіб використання визначає документація конкретного виробу.
    """.trimIndent()
    "З'єднувальні проводи та шнури" -> """
        ПВС
        Назва традиційно розшифровується як «провід з'єднувальний»; В — ізоляція жил із ПВХ, С — сполучний/з'єднувальний. Типова конструкція: гнучкі багатодротові мідні жили, індивідуальна ПВХ-ізоляція, зовнішня ПВХ-оболонка. Фактичний клас гнучкості та склад матеріалів — за паспортом.
        Де застосовують: для приєднання електроприладів, електроінструменту й іншого обладнання, якщо це дозволено маркуванням і паспортом; часто зустрічається у з'єднувальних шнурах.
        
        ПВСнг
        ПВС із нормованою характеристикою нерозповсюдження горіння за визначених умов випробування. Основна конструкція залишається гнучкою, з мідними багатодротовими жилами та ПВХ-композиціями.
        Де застосовують: для з'єднувальних шнурів та обладнання в умовах, де документація вимагає відповідних показників горіння.
        
        ПВСнг-LS
        Гнучкий ПВС із властивостями «нг» та LS: нерозповсюдження горіння і знижене димоутворення/корозійна активність газів у межах стандарту виробу.
        Де застосовують: у з'єднувальних шнурах для об'єктів із додатковими вимогами до пожежної безпеки. Не робить провід придатним до будь-яких умов чи постійного зовнішнього використання.
        
        ШВВП
        Традиційне позначення: Ш — шнур; В — ПВХ-ізоляція жил; В — ПВХ-оболонка; П — плоска форма. Типова конструкція — гнучкі багатодротові мідні жили з ізоляцією та спільною оболонкою з ПВХ-композиції.
        Де застосовують: для приєднання побутових електроприладів та легкої електротехніки в межах параметрів, зазначених виробником.
        
        ШВВПнг
        Плоский з'єднувальний шнур із ПВХ-ізоляцією та оболонкою, з нормованою характеристикою нерозповсюдження горіння.
        Де застосовують: у з'єднувальних шнурах там, де потрібне відповідне виконання за пожежними характеристиками.
        
        ШВВПнг-LS
        Плоский ШВВП із властивостями «нг» і LS; конкретна рецептура ПВХ-композицій та параметри підтверджуються паспортом.
        Де застосовують: для приєднання електроприладів у межах паспортного призначення на об'єктах із вимогами до горіння та димоутворення.
        
        ВАЖЛИВО: ПВС і ШВВП — гнучкі з'єднувальні вироби, але не тотожні за формою, конструкцією та паспортним призначенням. Не визначай допустиме застосування лише за зовнішнім виглядом або назвою.
    """.trimIndent()
    "Проводи для електроустановок" -> """
        ППВ
        Традиційне позначення плоского проводу з ПВХ-ізоляцією струмопровідних жил. Типова конструкція — паралельно розташовані ізольовані жили в плоскій формі; матеріал жил і точна конструкція залежать від конкретного виконання виробника.
        Де застосовують: у стаціонарних електроустановках лише в тих умовах, які прямо зазначені в паспорті та проєктній документації.
        
        ППВнг
        Плоский провід ППВ із нормованою характеристикою нерозповсюдження горіння. Склад ізоляції та підтверджені умови застосування — за паспортом.
        Де застосовують: у стаціонарних мережах, де проєктом передбачений такий тип проводу з відповідними пожежними показниками.
        
        ППВнг-LS
        ППВ із властивостями «нг» і LS — нерозповсюдження горіння та знижене димоутворення за визначеним стандартом.
        Де застосовують: у стаціонарних електроустановках об'єктів із відповідними вимогами до пожежної безпеки.
        
        АППВ
        А — алюмінієві струмопровідні жили; ППВ — плоске виконання проводу з ПВХ-ізоляцією. Точна кількість жил, форма та матеріал ізоляції — за паспортом.
        Де застосовують: у стаціонарних електроустановках, якщо алюмінієвий провідник і саме це виконання дозволені проєктом та технічною документацією.
        
        АППВнг
        Плоский провід з алюмінієвими жилами та нормованою характеристикою нерозповсюдження горіння.
        Де застосовують: у стаціонарних мережах, де документація вимагає такого матеріалу жил і відповідних пожежних властивостей.
        
        АППВнг-LS
        АППВ із властивостями «нг» і LS; склад ізоляційної композиції та результати випробувань зазначаються виробником.
        Де застосовують: у стаціонарних електроустановках з відповідними вимогами до горіння та димоутворення.
        
        АПВ
        А — алюмінієва струмопровідна жила; ПВ — провід з ПВХ-ізоляцією. Типова конструкція — одна ізольована жила; форма та клас провідника залежать від виробу.
        Де застосовують: у стаціонарних електроустановках у межах стандарту, проєкту та паспорта. Не є універсальним проводом для будь-яких з'єднань.
        
        АПВнг
        АПВ із нормованою характеристикою нерозповсюдження горіння.
        Де застосовують: у стаціонарних мережах, де проєктом передбачено це виконання та його пожежні властивості.
        
        АПВнг-LS
        Алюмінієвий установчий провід із ПВХ-ізоляцією спеціальної композиції; «нг» — нерозповсюдження горіння, LS — знижене димоутворення.
        Де застосовують: у стаціонарних установках із відповідними вимогами, зазначеними в документації.
        
        ПВ1
        ПВ — провід із ПВХ-ізоляцією; цифра 1 у традиційній системі позначає клас/конструкцію однодротової жили. Типово це мідна однодротова жила з ПВХ-ізоляцією.
        Де застосовують: для стаціонарного монтажу всередині електроустановок, шаф і апаратури, якщо спосіб монтажу та параметри відповідають паспорту.
        
        ПВ1нг
        ПВ1 із нормованою характеристикою нерозповсюдження горіння.
        Де застосовують: у стаціонарних електроустановках, де потрібне відповідне виконання за пожежними показниками.
        
        ПВ1нг-LS
        Однодротовий установчий провід із властивостями «нг» і LS. Матеріали ізоляції та клас провідника підтверджуються документацією.
        Де застосовують: у стаціонарному монтажі на об'єктах із відповідними вимогами до горіння та димоутворення.
        
        ПВ3
        ПВ — провід із ПВХ-ізоляцією; цифра 3 у традиційній системі позначає гнучкішу багатодротову конструкцію жили порівняно з ПВ1. Типово — мідна багатодротова жила з ПВХ-ізоляцією.
        Де застосовують: для внутрішніх з'єднань електроустановок, шаф і апаратури, коли потрібна гнучкіша жила та паспорт дозволяє такий спосіб використання.
        
        ПВ3нг
        Гнучкий ПВ3 із нормованою характеристикою нерозповсюдження горіння.
        Де застосовують: у стаціонарних електроустановках та внутрішніх з'єднаннях, якщо це відповідає документації.
        
        ПВ3нг-LS
        Багатодротовий ПВ3 із властивостями «нг» і LS — нерозповсюдження горіння та знижене димоутворення.
        Де застосовують: у внутрішніх з'єднаннях і стаціонарному монтажі на об'єктах із відповідними вимогами до пожежних характеристик.
        
        ПАМ'ЯТАЙ: цифра в маркуванні ПВ описує конструктивний клас провідника у відповідній системі стандартів, а не допустиме навантаження. Перевіряй стандарт, клас жили, номінальну напругу, температурні та монтажні умови в паспорті конкретного виробу.
    """.trimIndent()
    else -> "Для цієї групи немає опису."
}
@Composable
private fun FormulaReferenceScreen(onBack: () -> Unit) {
    var voltage by remember { mutableStateOf("") }
    var current by remember { mutableStateOf("") }
    var resistance by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("Введи будь-які два значення для навчального прикладу та натисни «Обчислити».") }

    val formulas = listOf(
        "Закон Ома" to "U = I × R\nU — напруга у вольтах (В); I — струм в амперах (А); R — опір в омах (Ом).",
        "Струм" to "I = U / R\nСтрум — відношення напруги до опору в простій моделі кола.",
        "Опір" to "R = U / I\nОпір — відношення напруги до струму в простій моделі кола.",
        "Потужність" to "P = U × I\nP — потужність у ватах (Вт). Формула наведена для базової моделі кола постійного струму.",
        "Електрична енергія" to "E = P × t\nE — енергія; P — потужність; t — час. Узгоджуй одиниці вимірювання.",
        "Електричний заряд" to "Q = I × t\nQ — заряд у кулонах (Кл), I — струм (А), t — час (с).",
        "Частота" to "f = 1 / T\nf — частота у герцах (Гц), T — період у секундах (с).",
        "Кутова частота" to "ω = 2πf\nω — кутова частота; f — частота; π — математична стала."
    )

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF090F17))
            .verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Формули", style = MaterialTheme.typography.headlineSmall, color = Color.White)
            TextButton(onClick = onBack) { Text("Назад") }
        }
        Text(
            "Навчальний калькулятор простої моделі кола постійного струму. Введи будь-які два значення U, I та R — застосунок обчислить третє й покаже потужність, якщо даних достатньо.",
            color = Color(0xFFAFBECC), style = MaterialTheme.typography.bodyMedium
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF315466)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF142130))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Калькулятор закону Ома", color = Color(0xFF65F0D9), style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = voltage, onValueChange = { voltage = it; result = "Натисни «Обчислити», щоб отримати результат." },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Напруга U (В)") }, singleLine = true
                )
                OutlinedTextField(
                    value = current, onValueChange = { current = it; result = "Натисни «Обчислити», щоб отримати результат." },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Струм I (А)") }, singleLine = true
                )
                OutlinedTextField(
                    value = resistance, onValueChange = { resistance = it; result = "Натисни «Обчислити», щоб отримати результат." },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Опір R (Ом)") }, singleLine = true
                )
                TextButton(onClick = {
                    fun parse(value: String): Double? = value.trim().replace(',', '.').toDoubleOrNull()
                    val u = parse(voltage)
                    val i = parse(current)
                    val r = parse(resistance)
                    val count = listOf(u, i, r).count { it != null }
                    result = when {
                        count != 2 -> "Потрібно ввести рівно два числові значення. Використовуй додатні числа."
                        listOf(u, i, r).filterNotNull().any { !it.isFinite() || it <= 0.0 } ->
                            "Перевір введені значення: для цього навчального прикладу потрібні додатні скінченні числа."
                        u == null && i != null && r != null -> {
                            val calculated = i * r
                            voltage = String.format("%.3f", calculated)
                            "Напруга: U = I × R = " + String.format("%.3f", calculated) + " В"
                        }
                        i == null && u != null && r != null -> {
                            val calculated = u / r
                            current = String.format("%.3f", calculated)
                            "Струм: I = U / R = " + String.format("%.3f", calculated) + " А"
                        }
                        r == null && u != null && i != null -> {
                            val calculated = u / i
                            resistance = String.format("%.3f", calculated)
                            "Опір: R = U / I = " + String.format("%.3f", calculated) + " Ом"
                        }
                        else -> "Не вдалося виконати обчислення. Перевір значення."
                    }
                    val finalU = parse(voltage)
                    val finalI = parse(current)
                    if (finalU != null && finalI != null && finalU > 0 && finalI > 0) {
                        result += "\nНавчальна потужність: P = U × I = " + String.format("%.3f", finalU * finalI) + " Вт"
                    }
                }) {
                    Text("Обчислити")
                }
                Text(result, color = Color.White, style = MaterialTheme.typography.bodyLarge)
            }
        }
        Text("Довідник формул", color = Color(0xFF65F0D9), style = MaterialTheme.typography.titleLarge)
        formulas.forEach { (name, description) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF26394A)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF142130))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(name, color = Color(0xFF65F0D9), style = MaterialTheme.typography.titleMedium)
                    Text(description, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        Text(
            "Це лише навчальна модель, а не інструмент для проєктування, монтажу чи перевірки електроустановок. Для змінного струму, реальних навантажень і захисних апаратів потрібні додаткові параметри, стандарти та перевірка кваліфікованого фахівця.",
            color = Color(0xFFAFBECC), style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun LearningScreen(section: String, onBack: () -> Unit) {
    val details = when (section) {
        "Навчання" -> listOf(
            "Електричні величини" to "Струм (А) — упорядкований рух електричних зарядів; напруга (В) — різниця потенціалів; опір (Ом) — властивість ділянки кола протидіяти струму; потужність (Вт) — швидкість передавання або перетворення енергії.",
            "Позначення на схемах" to "L — лінійний провідник; N — нейтральний провідник; PE — захисний провідник; ⏚ — заземлення; ~ — змінний струм; ⎓ — постійний струм. Значення символів потрібно звіряти з легендою конкретного креслення.",
            "Елементи креслень" to "На електричних схемах умовними графічними позначеннями показують джерела живлення, вимикачі, запобіжники, з'єднання, навантаження та вимірювальні прилади. Лінії показують електричні зв'язки, а перетини та вузли читають за правилами стандарту й легендою схеми.",
            "Як читати креслення" to "Спочатку знайомляться з назвою та призначенням схеми, умовними позначеннями, легендою, нумерацією елементів і примітками. Навчальні схеми в застосунку призначені для розуміння символів, а не для монтажу.",
            "Електробезпека" to "Не торкайся відкритих провідників та обладнання. Реальні електромонтажні роботи, вимірювання і перевірку схем виконують лише під наглядом кваліфікованого фахівця та за чинними правилами."
        )
        "Струм і потужність" -> listOf(
            "Електричний струм" to "Упорядкований рух електричних зарядів. Одиниця вимірювання — ампер (А).",
            "Напруга" to "Різниця електричних потенціалів між двома точками. Одиниця вимірювання — вольт (В).",
            "Потужність" to "Швидкість передавання або перетворення електричної енергії. Одиниця вимірювання — ват (Вт).",
            "Навчальний зв'язок величин" to "Для простого кола постійного струму використовують співвідношення P = U × I. У змінному струмі та реальних навантаженнях важливі також коефіцієнт потужності й характер навантаження."
        )
        "Переріз кабелю" -> listOf(
            "Що означає переріз" to "Площа поперечного перерізу металевої жили. Її зазвичай зазначають у квадратних міліметрах (мм²).",
            "Матеріал провідника" to "Мідь та алюміній мають різні електричні й механічні властивості. Їх не можна вважати взаємозамінними без перевірки вимог виробу та системи.",
            "Конструкція жили" to "Жила може бути однодротовою або багатодротовою. Гнучкість залежить від конструкції та класу провідника.",
            "Важливо" to "Саме значення перерізу не визначає безпечну допустиму потужність. Вона залежить від стандарту, ізоляції, температури, способу прокладання, групування та інших умов. Цей розділ не є інструкцією з підбору кабелю."
        )
        "Падіння напруги" -> listOf(
            "Що це таке" to "Зменшення напруги між початком і кінцем провідника під час проходження струму.",
            "Чому виникає" to "Провідник має електричний опір та імпеданс. Частина електричної енергії перетворюється на тепло.",
            "Що впливає" to "На величину впливають матеріал і довжина провідника, його геометрія, температура, струм та характер кола.",
            "Для навчання" to "Поняття падіння напруги допомагає зрозуміти роботу електричних кіл. Перевірку реальної установки виконують за чинними нормами та документацією."
        )
        "Автоматичний вимикач" -> listOf(
            "Призначення" to "Автоматичний вимикач призначений для захисту електричного кола від надструмів у межах характеристик конкретного апарата.",
            "Основні параметри" to "На маркуванні можуть зазначатися номінальний струм, характеристика спрацювання, вимикальна здатність, кількість полюсів та стандарт.",
            "Не плутати" to "Автоматичний вимикач не замінює всі інші засоби електрозахисту й не гарантує безпеку сам по собі.",
            "Важливо" to "Вибір і координація захисту для реальної електроустановки потребують перевірки проєкту, умов мережі, провідників і чинних норм кваліфікованим фахівцем."
        )
        "Збережені розрахунки" -> listOf(
            "Розділ у розробці" to "Тут згодом можна буде зберігати навчальні нотатки та довідкові записи.",
            "Безпека" to "Не використовуйте неперевірені записи або приблизні значення для монтажу чи зміни електроустановок."
        )
        else -> listOf(
            "Про ElectroCalc" to "Довідковий застосунок для вивчення електротехнічних понять і перегляду каталогу кабелів.",
            "Дані виробників" to "Характеристики конкретного виробу потрібно звіряти з його актуальним паспортом і технічною документацією.",
            "Безпека" to "Застосунок не замінює проєкт, чинні норми або перевірку кваліфікованого фахівця."
        )
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF101D2B), Color(0xFF090F17))))
            .verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(section, style = MaterialTheme.typography.headlineSmall, color = Color.White)
            TextButton(onClick = onBack) { Text("Назад") }
        }
        Text(
            "Навчальний довідник. Інформація нижче пояснює поняття, але не виконує проєктний підбір і не призначена для монтажних рішень.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFAFBECC)
        )
        details.forEach { (title, body) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF26394A)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF142130))
            ) {
                Column(modifier = Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(title, color = Color(0xFF65F0D9), style = MaterialTheme.typography.titleMedium)
                    Text(body, color = Color(0xFFE0E8F0), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
