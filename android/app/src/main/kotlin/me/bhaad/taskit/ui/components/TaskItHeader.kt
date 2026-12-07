package me.bhaad.taskit.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.bhaad.taskit.R
import me.bhaad.taskit.ui.theme.RhodiumLibreFontFamily

@Composable
fun TaskItHeader(
    modifier: Modifier = Modifier,
    showTitle: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .statusBarsPadding()
            .padding(top = 24.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.app_icon),
            contentDescription = "TaskIt logo",
            modifier = Modifier.size(100.dp)
        )
        if (showTitle) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "TaskIt",
                fontFamily = RhodiumLibreFontFamily,
                fontSize = 40.sp,
                lineHeight = 40.sp,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        }
    }
}
