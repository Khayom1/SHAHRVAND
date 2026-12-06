package tj.shahrvand.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.UUID

private val dishNames = listOf(
    Triple("Оши палав", "Плов", "Oshi palav"),
    Triple("Қурутоб", "Курутоб", "Qurutob"),
    Triple("Шӯрбо", "Шурпа", "Shurbo"),
    Triple("Самбӯса", "Самса", "Sambusa"),
    Triple("Манту", "Манты", "Mantu"),
    Triple("Лағмон", "Лагман", "Laghmon"),
    Triple("Шакароб", "Шакароб", "Shakarob"),
    Triple("Дамлама", "Дымляма", "Damlama"),
    Triple("Угро", "Угро", "Ugro"),
    Triple("Оши бурида", "Ош-и бурида", "Oshi burida"),
    Triple("Мастоба", "Мастава", "Mastoba"),
    Triple("Фатир", "Фатир", "Fatir")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FoodJournalPage(language: String, adults: Boolean, foods: List<FoodReference>?, catalogError: Boolean,
    recipes: List<FoodReference>, onSelect: (FoodReference?) -> Unit, onRecipe: (FoodReference) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var recipeMode by rememberSaveable { mutableStateOf(false) }
    var recipeName by rememberSaveable { mutableStateOf("") }
    var cookedWeight by rememberSaveable { mutableStateOf("") }
    var ingredient by remember { mutableStateOf<FoodReference?>(null) }
    var ingredientWeight by rememberSaveable { mutableStateOf("") }
    val ingredients = remember { mutableStateListOf<HealthEntry>() }
    val cleanQuery = query.trim().lowercase(Locale.ROOT).replace('ё', 'е')
    val results = remember(foods, recipes, cleanQuery, recipeMode) {
        val catalog = foods.orEmpty()
        if (cleanQuery.isEmpty()) {
            val ordered = catalog.asSequence().filter { it.tajik.isNotBlank() }.take(20).toList()
            if (recipeMode) ordered else recipes.takeLast(10).asReversed() + ordered
        } else {
            val source = if (recipeMode) catalog.asSequence() else (recipes.asSequence() + catalog.asSequence())
            source.filter { it.matches(cleanQuery) }.take(60).toList()
        }
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
        item {
            Text(lt(language, "Дафтари ғизо", "Дневник питания", "Food diary"), style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(query, { query = it.take(100) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                label = { Text(lt(language, "Ҷустуҷӯи ғизо", "Поиск продуктов", "Search foods")) })
            if (foods == null && !catalogError) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (catalogError) Text(lt(language, "Феҳрист кушода нашуд. Воридкунии дастӣ дастрас аст.",
                "Каталог не открылся. Доступен ручной ввод.", "Catalogue unavailable. Manual entry is available."))
            if (foods != null) Text(lt(language, "Маълумоти ғизоӣ аз USDA FoodData Central. Баъзе номҳо англисӣ ҳастанд.",
                "Данные USDA FoodData Central. Некоторые названия только на английском.",
                "Food data from USDA FoodData Central. Some names are English only."),
                style = MaterialTheme.typography.bodySmall)
        }
        if (!recipeMode) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onSelect(null) }) {
                        Text(lt(language, "Вориди дастӣ", "Ввести вручную", "Manual entry"))
                    }
                    if (adults) Button(onClick = { recipeMode = true; query = "" }) {
                        Text(lt(language, "Сохтани дорухат", "Создать рецепт", "Build recipe"))
                    }
                }
            }
            if (cleanQuery.isEmpty() || dishNames.any { dish ->
                    sequenceOf(dish.first, dish.second, dish.third).any { it.lowercase(Locale.ROOT).contains(cleanQuery) }
                }) item {
                Text(lt(language, "Таомҳои тоҷикӣ", "Таджикские блюда", "Tajik dishes"), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    dishNames.filter { dish -> cleanQuery.isEmpty() ||
                        sequenceOf(dish.first, dish.second, dish.third).any { it.lowercase(Locale.ROOT).contains(cleanQuery) }
                    }.forEach { (tg, ru, en) ->
                        val name = lt(language, tg, ru, en)
                        SuggestionChip(onClick = {
                            if (adults) { recipeName = name; recipeMode = true; query = "" }
                            else onSelect(FoodReference("", name, null))
                        }, label = { Text(name) })
                    }
                }
            }
        } else {
            item {
                OutlinedTextField(recipeName, { recipeName = it.take(100) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    label = { Text(lt(language, "Номи таом", "Название блюда", "Recipe name")) })
                Text(lt(language, "Аз феҳрист маҳсулотро бо вазни истифодашуда илова кунед. Баъд тамоми таоми тайёрро баркашед.",
                    "Добавьте ингредиенты с использованным весом. Затем взвесьте всё готовое блюдо.",
                    "Add ingredients by the weight used, then weigh the whole cooked dish."))
                HealthNumberField(cookedWeight, { cookedWeight = it }, lt(language, "Вазни тамоми таоми тайёр (г)",
                    "Вес всего готового блюда (г)", "Whole cooked dish weight (g)"))
                val weight = HealthRules.amount(cookedWeight, 30000)
                val density = weight?.let { HealthRules.density(ingredients, it) }?.takeIf { it <= 900.toBigDecimal() }
                if (density != null) Text(density.healthText() + " kcal / 100 g")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(enabled = recipeName.isNotBlank() && density != null, onClick = {
                        val recipe = FoodReference("recipe:" + UUID.randomUUID(), recipeName.trim(), density)
                        onRecipe(recipe)
                        ingredients.clear(); recipeName = ""; cookedWeight = ""; query = ""; recipeMode = false
                        onSelect(recipe)
                    }) { Text(lt(language, "Сабти дорухат", "Сохранить рецепт", "Save recipe")) }
                    TextButton(onClick = {
                        ingredients.clear(); recipeName = ""; cookedWeight = ""; query = ""; recipeMode = false
                    }) { Text(lt(language, "Бекор", "Отмена", "Cancel")) }
                }
            }
            items(ingredients.toList(), key = HealthEntry::id) { line ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(line.label + " · " + line.amount.healthText() + " g", Modifier.weight(1f))
                    TextButton(onClick = { ingredients.remove(line) }) { Text(lt(language, "Нест кардан", "Удалить", "Remove")) }
                }
            }
        }
        item {
            Text(lt(language, "Натиҷаҳои феҳрист", "Результаты каталога", "Catalogue results"),
                style = MaterialTheme.typography.titleMedium)
            if (foods != null && results.isEmpty()) Text(lt(language, "Натиҷае ёфт нашуд.", "Ничего не найдено.", "No matches."))
        }
        items(results, key = FoodReference::id) { food ->
            Card(onClick = {
                if (recipeMode) { ingredient = food; ingredientWeight = "" } else onSelect(food)
            }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(food.title(language))
                        if (adults && food.kcalPer100 != null) Text(food.kcalPer100.healthText() + " kcal / 100 g",
                            style = MaterialTheme.typography.bodySmall)
                    }
                    Text("+", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
    ingredient?.let { food ->
        val amount = HealthRules.amount(ingredientWeight, 30000)
        AlertDialog(onDismissRequest = { ingredient = null }, title = { Text(food.title(language)) },
            text = { HealthNumberField(ingredientWeight, { ingredientWeight = it }, lt(language, "Вазни маҳсулот (г)",
                "Вес ингредиента (г)", "Ingredient weight (g)")) },
            confirmButton = { TextButton(enabled = amount != null && food.kcalPer100 != null, onClick = {
                ingredients.add(HealthEntry(kind = HealthKind.FOOD, label = food.title(language),
                    amount = requireNotNull(amount), kcalPer100 = food.kcalPer100, source = food.id))
                ingredient = null
            }) { Text(lt(language, "Илова кардан", "Добавить", "Add")) } },
            dismissButton = { TextButton(onClick = { ingredient = null }) { Text(lt(language, "Бекор", "Отмена", "Cancel")) } })
    }
}
