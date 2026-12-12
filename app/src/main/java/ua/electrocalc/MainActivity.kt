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
        "ВВГ, ВВГнг, ВВГнг-LS, ВВГ-П, АВВГ, ВБбШв",
        "Для передавання та розподілу електроенергії. Є різні виконання для стаціонарних мереж.",
        "Жили можуть бути мідними або алюмінієвими. Ізоляція та оболонка залежать від конкретної марки й виконання.",
        "https://kablex.ua/katalog"
    ),
    CableGroup(
        "Контрольні кабелі",
        "https://kablex.ua/storage/app/media/3-Catalog-category/Kabeli_kontrolni_b.jpg",
        "КВВГ, АКВВГ, КВВГнг, КВБбШв",
        "Застосовуються у колах керування, сигналізації та під'єднання стаціонарних електричних апаратів.",
        "Матеріал жил, кількість жил, ізоляція та наявність броні визначаються паспортом конкретного виробу.",
        "https://kablex.ua/katalog"
    ),
    CableGroup(
        "З'єднувальні проводи та шнури",
        "https://kablex.ua/storage/app/media/3-Catalog-category/Shnuri-zednuvalni_b.jpg",
        "ПВС, ПВСнг, ШВВП, ШВВПнг",
        "Гнучкі з'єднувальні вироби для електроприладів та обладнання відповідно до призначення виробника.",
        "Конструкція жил і матеріал ізоляції залежать від типу та конкретної модифікації.",
        "https://kablex.ua/katalog"
    ),
    CableGroup(
        "Проводи для електроустановок",
        "https://kablex.ua/storage/app/media/3-Catalog-category/Droty_dlia_elektroustanovok_b.jpg",
        "ПВ1, ПВ3, АПВ, ППВ, АППВ",
        "Проводи для електроустановок; точне призначення та умови використання визначаються паспортом виробу.",
        "Виконання можуть відрізнятися матеріалом жили, гнучкістю та видом ізоляції.",
        "https://kablex.ua/katalog"
    )
)

@Composable
private fun ElectroCalcApp() {
    var showCatalog by remember { mutableStateOf(false) }
    BackHandler(enabled = showCatalog) { showCatalog = false }
    val items = listOf(
        CalculatorItem("Струм і потужність", "Розрахунок для трифазної мережі"),
        CalculatorItem("Переріз кабелю", "Підбір за вихідною таблицею"),
        CalculatorItem("Падіння напруги", "Перевірка втрат напруги"),
        CalculatorItem("Автоматичний вимикач", "Довідковий розрахунок захисту"),
        CalculatorItem("Збережені розрахунки", "Історія ваших обчислень"),
        CalculatorItem("Каталог кабелів і проводів", "Фото, будова, матеріали та марки"),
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
            AnimatedContent(targetState = showCatalog, transitionSpec = {
                androidx.compose.animation.fadeIn(tween(220)) togetherWith
                    androidx.compose.animation.fadeOut(tween(160))
            }, label = "screen_transition") { catalogVisible ->
            if (catalogVisible) {
                CableCatalogScreen(onBack = { showCatalog = false })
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
                                            if (item.title == "Каталог кабелів і проводів") showCatalog = true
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
    val context = LocalContext.current
    var searchText by remember { mutableStateOf("") }
    val filteredGroups = cableGroups.filter { group ->
        val query = searchText.trim()
        query.isEmpty() || group.title.contains(query, ignoreCase = true) ||
            group.types.contains(query, ignoreCase = true) ||
            group.description.contains(query, ignoreCase = true) ||
            group.material.contains(query, ignoreCase = true)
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
                    TextButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(group.sourceUrl)))
                    }) {
                        Text("Відкрити каталог виробника")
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
