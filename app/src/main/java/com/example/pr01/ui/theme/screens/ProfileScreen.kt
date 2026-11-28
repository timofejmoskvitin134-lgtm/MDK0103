package com.example.pr01.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.pr01.R
import com.example.pr01.components.ShippingAddressCard
import com.example.pr01.data.Profile
import com.example.pr01.utils.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: Profile?,
    onSearchClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Состояния для фото профиля
    var photoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var isPhotoCaptured by rememberSaveable { mutableStateOf(false) }

    // Состояние адреса доставки
    var shippingAddress by rememberSaveable {
        mutableStateOf("Нажмите, чтобы определить адрес доставки")
    }

    // Функция получения координат и преобразования в адрес через Geocoder
    val loadUserAddress = {
        shippingAddress = "Определяем местоположение..."
        getCurrentDeviceLocation(
            context = context,
            onSuccess = { location ->
                coroutineScope.launch {
                    val decodedAddress = getAddressFromCoordinates(
                        context = context,
                        latitude = location.latitude,
                        longitude = location.longitude
                    )
                    shippingAddress = decodedAddress
                        ?: "Широта: ${location.latitude}, Долгота: ${location.longitude}"
                }
            },
            onError = { errorMsg ->
                shippingAddress = errorMsg
            }
        )
    }

    // Хелпер разрешений на геолокацию
    val locationPermission = rememberLocationPermissionHelper(
        onGranted = {
            loadUserAddress()
        },
        onDenied = {
            shippingAddress = "Доступ к геолокации запрещён. Нажмите, чтобы разрешить."
            Toast.makeText(context, "Нет доступа к геолокации", Toast.LENGTH_SHORT).show()
        }
    )

    // Автоматически запрашиваем геолокацию при открытии экрана профиля
    LaunchedEffect(Unit) {
        if (locationPermission.hasPermission) {
            loadUserAddress()
        } else {
            locationPermission.launchPermissionRequest()
        }
    }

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

    val nunitoFamily = FontFamily(
        Font(R.font.nunito_sans, FontWeight.Normal),
        Font(R.font.nunito_sans, FontWeight.Bold)
    )
    val merriweatherBold = FontFamily(
        Font(R.font.merriweather_bold, FontWeight.Bold)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Profile",
                        fontFamily = merriweatherBold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF303030)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = "Search",
                            tint = Color(0xFF242424),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onLogoutClick,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_logout),
                            contentDescription = "Logout",
                            tint = Color(0xFF242424),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            // Блок с аватаром, именем и почтой
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD9D9D9))
                        .clickable {
                            if (cameraPermission.hasPermission) {
                                isPhotoCaptured = false
                                val uri = createPhotoUri(context)
                                photoUri = uri
                                launchStandardCamera(uri)
                            } else {
                                cameraPermission.launchPermissionRequest()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isPhotoCaptured && photoUri != null) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "User photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_profile_placeholder),
                            contentDescription = "Take photo",
                            tint = Color(0xFF808080),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(20.dp))

                Column {
                    val fullName = if (profile != null) {
                        "${profile.firstName} ${profile.lastName}".trim()
                    } else {
                        ""
                    }

                    Text(
                        text = fullName.ifEmpty { "Загрузка..." },
                        fontFamily = nunitoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFF303030)
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = profile?.email ?: "",
                        fontFamily = nunitoFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        lineHeight = 15.sp,
                        color = Color(0xFF808080)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Карточка Shipping address из макета Figma
            ShippingAddressCard(
                addressText = shippingAddress,
                onClick = {
                    if (locationPermission.hasPermission) {
                        loadUserAddress()
                    } else {
                        locationPermission.launchPermissionRequest()
                    }
                }
            )
        }
    }
}
