package com.example.pr01.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pr01.data.Recipes
import com.example.pr01.viewmodels.RecipesViewModel

@Composable
fun RecipeScreen(
    viewModel: RecipesViewModel,
    onRecipeClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val recipesList by viewModel.recipesList.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getRecipeAuth()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(recipesList) { recipe ->
            RecipeCard(
                recipe = recipe,
                onClick = {
                    recipe.id?.let { id ->
                        onRecipeClick(id)
                    }
                }
            )
        }
    }
}

@Composable
fun RecipeCard(
    recipe: Recipes,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(151.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(4.dp),
        color = Color(0xFFFFFFFF),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 50.dp, top = 25.dp, end = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = recipe.name ?: "",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF242424)
            )
            Text(
                text = recipe.difficulty ?: "",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF303030)
            )
        }
    }
}
