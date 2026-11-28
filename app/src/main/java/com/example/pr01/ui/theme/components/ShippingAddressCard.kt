package com.example.pr01.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pr01.R

@Composable
fun ShippingAddressCard(
    addressText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nunitoFamily = FontFamily(
        Font(R.font.nunito_sans, FontWeight.Normal),
        Font(R.font.nunito_sans_bold, FontWeight.Bold)
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 127.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(8.dp),
                ambientColor = Color(0x338A959E),
                spotColor = Color(0x338A959E)
            )
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Shipping address",
                fontFamily = nunitoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 18.sp,
                color = Color(0xFF303030)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = addressText,
                fontFamily = nunitoFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 25.sp,
                color = Color(0xFF808080)
            )
        }
    }
}
