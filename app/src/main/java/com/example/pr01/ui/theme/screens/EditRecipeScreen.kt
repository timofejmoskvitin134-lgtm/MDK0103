package com.example.pr01.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pr01.components.DifficultInputField
import com.example.pr01.components.PrimaryButton
import com.example.pr01.viewmodels.RecipesViewModel

@Composable
fun EditRecipeScreen(
    recipeId: String,
    viewModel: RecipesViewModel,
    onNavigateBack: () -> Unit
) {
    val recipe by viewModel.selectedRecipe.collectAsState()
    var difficult by remember { mutableStateOf("") }

    LaunchedEffect(recipeId) {
        viewModel.getRecipeById(recipeId)
    }

    LaunchedEffect(recipe) {
        recipe?.let {
            difficult = it.difficulty ?: ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(horizontal = 12.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(151.dp),
            shape = RoundedCornerShape(4.dp),
            color = Color(0xFFFFFFFF),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp)
            ) {
                Spacer(modifier = Modifier.height(25.dp))

                Text(
                    text = recipe?.name ?: "Minimal Stand",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF242424),
                    modifier = Modifier.padding(start = 32.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                DifficultInputField(
                    value = difficult,
                    onValueChange = { difficult = it }
                )
            }
        }

        PrimaryButton(
            text = "Save",
            onClick = {
                viewModel.updateRecipe(
                    recipeId = recipeId,
                    difficulty = difficult,
                    onSuccess = onNavigateBack
                )
            }
        )
    }
}
