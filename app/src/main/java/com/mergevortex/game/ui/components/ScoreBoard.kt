package com.mergevortex.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mergevortex.game.ui.theme.GridLines
import com.mergevortex.game.ui.theme.NeonCyan
import com.mergevortex.game.ui.theme.NeonViolet

@Composable
fun ScoreBoard(score: Int, bestScore: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "MergeVortex",
                color = NeonCyan.copy(alpha = 0.7f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                text = "2048",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                style = TextStyle(
                    shadow = Shadow(
                        color = NeonCyan.copy(alpha = 0.7f),
                        blurRadius = 15f
                    )
                )
            )
        }
        
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ScoreBox("SCORE", score, NeonCyan)
            ScoreBox("BEST", bestScore, NeonViolet)
        }
    }
}

@Composable
fun ScoreBox(label: String, value: Int, color: Color) {
    Column(
        modifier = Modifier
            .background(GridLines, RoundedCornerShape(12.dp))
            .border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .widthIn(min = 70.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label, 
            color = Color.White.copy(alpha = 0.6f), 
            fontSize = 9.sp, 
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value.toString(), 
            color = Color.White, 
            fontSize = 18.sp, 
            fontWeight = FontWeight.Black
        )
    }
}
