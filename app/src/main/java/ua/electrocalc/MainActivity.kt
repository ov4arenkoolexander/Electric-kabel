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
        ВВГ — силовий кабель із мідними струмопровідними жилами, ПВХ-ізоляцією та зовнішньою ПВХ-оболонкою. Точна конструкція залежить від кількості й перерізу жил та паспорта виробу.
        ВВГнг — варіант із нормованою виробником характеристикою нерозповсюдження горіння за визначених умов випробування.
        ВВГнг-LS — виконання з додатково нормованими характеристиками димо- та газовиділення.
        ВВГ-П — плоске конструктивне виконання кабелю.
        ВВГнг-П та ВВГнг-LS-П — плоскі виконання з відповідними характеристиками щодо горіння та димоутворення.
        ВВГз — кабель із заповненням проміжків між жилами; матеріал заповнення зазначається виробником.
        ВВГзнг та ВВГзнг-LS — виконання сімейства ВВГз із відповідними заявленими властивостями.
        ВВГЕ — екрановане виконання; конструкція й матеріал екрана визначаються паспортом.
        ВВГЕнг та ВВГЕнг-LS — екрановані виконання з додатковими характеристиками щодо горіння та димоутворення.
        АВВГ-П — силовий кабель з алюмінієвими жилами у плоскому виконанні.
        АВВГнг-П та АВВГнг-LS-П — варіанти АВВГ-П з відповідними заявленими характеристиками.
        ВБбШв — броньоване виконання силового кабелю із захисною зовнішньою оболонкою.
        ВБбШвнг та ВБбШвнг-LS — броньовані виконання з відповідними нормованими характеристиками.
        Позначення ng, LS, П, Е, з та БбШв описують окремі конструктивні або пожежні властивості. Їх значення слід звіряти з технічною документацією саме цього виробника.
    """.trimIndent()
    "Контрольні кабелі" -> """
        КВВГ — контрольний кабель із мідними жилами, призначений виробником для кіл керування, контролю та приєднання стаціонарних електричних приладів і апаратів.
        КВВГнг — виконання з нормованими характеристиками нерозповсюдження горіння.
        КВВГнг-LS — виконання з нормованими характеристиками щодо горіння та зниженого димо- і газовиділення.
        КВВГз — варіант із заповненням внутрішнього простору кабелю.
        КВВГзнг та КВВГзнг-LS — варіанти КВВГз з відповідними характеристиками щодо горіння та димоутворення.
        КВВГЕ — екрановане виконання; екран призначений для зменшення впливу електромагнітних завад у межах характеристик виробу.
        КВВГЕнг та КВВГЕнг-LS — екрановані виконання з додатковими нормованими характеристиками.
        АКВВГ — сімейство контрольних кабелів з алюмінієвими жилами; конкретні виконання потрібно звіряти з каталогом виробника.
        КВБбШв — броньоване виконання контрольного кабелю із захисною оболонкою.
        КВБбШвнг та КВБбШвнг-LS — броньовані варіанти з відповідними характеристиками щодо горіння та димоутворення.
        Кількість жил, переріз, екран, броня та дозволені умови використання зазначаються в паспорті конкретної моделі.
    """.trimIndent()
    "З'єднувальні проводи та шнури" -> """
        ПВС — гнучкий з'єднувальний провід із багатодротовими мідними жилами, індивідуальною ізоляцією жил і зовнішньою оболонкою з ПВХ-композиції. Застосування визначається паспортом.
        ПВСнг — виконання ПВС із нормованою характеристикою нерозповсюдження горіння за умов випробування.
        ПВСнг-LS — виконання з додатковими нормованими характеристиками димо- та газовиділення.
        ШВВП — плоский з'єднувальний шнур із гнучкими жилами; кількість жил, переріз і параметри визначаються маркуванням та паспортом.
        ШВВПнг — виконання шнура з нормованою характеристикою нерозповсюдження горіння.
        ШВВПнг-LS — виконання з додатковими характеристиками щодо димо- та газовиділення.
        Не плутай ПВС і ШВВП: це різні конструкції з окремими паспортами та межами застосування.
    """.trimIndent()
    "Проводи для електроустановок" -> """
        ППВ — плоский провід для електроустановок; матеріал жил та ізоляція визначаються конкретним виконанням.
        ППВнг та ППВнг-LS — варіанти ППВ з нормованими характеристиками щодо горіння та димоутворення.
        АППВ — плоский провід з алюмінієвими жилами.
        АППВнг та АППВнг-LS — варіанти АППВ з відповідними заявленими характеристиками.
        АПВ — установчий провід з алюмінієвою жилою та ізоляцією; конструкція й допустимі параметри вказуються виробником.
        АПВнг та АПВнг-LS — виконання АПВ з додатковими нормованими характеристиками.
        ПВ1 — установчий провід із мідною однодротовою жилою; клас провідника та переріз мають бути вказані в паспорті.
        ПВ1нг та ПВ1нг-LS — виконання ПВ1 з відповідними характеристиками щодо горіння та димоутворення.
        ПВ3 — установчий провід із мідною багатодротовою жилою; гнучкість визначається класом провідника.
        ПВ3нг та ПВ3нг-LS — виконання ПВ3 з відповідними нормованими характеристиками.
        Не визначай сферу використання лише за короткою назвою: перевіряй повне маркування, стандарт, напругу та технічний паспорт.
    """.trimIndent()
    else -> "Детальний опис для цієї групи ще готується."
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
