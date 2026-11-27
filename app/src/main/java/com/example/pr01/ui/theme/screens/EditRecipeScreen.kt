package com.example.pr01.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.pr01.components.DifficultInputField
import com.example.pr01.components.PrimaryButton
import com.example.pr01.utils.createPhotoUri
import com.example.pr01.utils.rememberCameraPermissionHelper
import com.example.pr01.utils.rememberStandardCameraLauncher
import com.example.pr01.viewmodels.RecipesViewModel

@Composable
fun EditRecipeScreen(
    recipeId: String,
    viewModel: RecipesViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val recipe by viewModel.selectedRecipe.collectAsState()
    var difficult by remember { mutableStateOf("") }


    var photoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var isPhotoCaptured by rememberSaveable { mutableStateOf(false) }


    val launchStandardCamera = rememberStandardCameraLauncher(
        onPhotoResult = { success ->
            isPhotoCaptured = success
            if (!success) {
                Toast.makeText(context, "Съемка отменена", Toast.LENGTH_SHORT).show()
            }
        }
    )

    val cameraPermission = rememberCameraPermissionHelper(
        onGranted = {
            isPhotoCaptured = false
            val uri = createPhotoUri(context)
            photoUri = uri
            launchStandardCamera(uri)
        },
        onDenied = {
            Toast.makeText(context, "Нет доступа к камере", Toast.LENGTH_SHORT).show()
        }
    )

    LaunchedEffect(recipeId) {
        viewModel.getRecipeById(recipeId)
    }

    LaunchedEffect(recipe) {
        recipe?.let {
            difficult = it.difficulty
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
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

        if (isPhotoCaptured && photoUri != null) {
            AsyncImage(
                model = photoUri,
                contentDescription = "Фото блюда",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }

        PrimaryButton(
            text = if (isPhotoCaptured) "Переснять фото" else "Сделать фото блюда",
            onClick = {
                if (cameraPermission.hasPermission) {
                    isPhotoCaptured = false
                    val uri = createPhotoUri(context)
                    photoUri = uri
                    launchStandardCamera(uri)
                } else {
                    cameraPermission.launchPermissionRequest()
                }
            }
        )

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
