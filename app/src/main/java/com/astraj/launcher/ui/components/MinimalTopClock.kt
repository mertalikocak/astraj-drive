package com.astraj.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astraj.launcher.domain.model.AppLanguage
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelTextPrimary
import com.astraj.launcher.ui.theme.OpelTextSecondary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MinimalTopClock(
    fontFamily: FontFamily,
    modifier: Modifier = Modifier,
    appLanguage: AppLanguage = AppLanguage.TURKISH
) {
    var currentTime by remember { mutableStateOf(Date()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Date()
            delay(1000)
        }
    }

    val locale = if (appLanguage == AppLanguage.TURKISH) Locale("tr", "TR") else Locale.ENGLISH
    val hoursMinutesFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dayDateFormat = remember(appLanguage) { SimpleDateFormat("EEEE, d MMMM yyyy", locale) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Digital Clock Row with Red Wing Details
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(18.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(OpelPrimaryRed)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = hoursMinutesFormat.format(currentTime),
                color = OpelTextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                letterSpacing = 1.5.sp,
                lineHeight = 30.sp
            )

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .width(18.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(OpelPrimaryRed)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Date and Day
        Text(
            text = dayDateFormat.format(currentTime).uppercase(locale),
            color = OpelTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = fontFamily,
            letterSpacing = 1.2.sp
        )
    }
}
