package com.example.appbanco_s8.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.appbanco_s8.R
import com.example.appbanco_s8.ui.theme.BrandNavy
import com.example.appbanco_s8.ui.theme.MountainDeep
import com.example.appbanco_s8.ui.theme.MountainLight
import com.example.appbanco_s8.ui.theme.MountainMid
import com.example.appbanco_s8.ui.theme.MountainPale

@Composable
fun CajaLogo(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    framed: Boolean = false
) {
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (framed) Modifier.background(BrandNavy, RoundedCornerShape(size * 0.24f))
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_app_1024_transparente),
            contentDescription = "Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(if (framed) size * 0.82f else size)
        )
    }
}

@Composable
fun MountainBackground(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        mountain(
            color = MountainPale,
            points = listOf(0f to h, .26f to .12f, .56f to h, .74f to .44f, 1f to h)
        )
        mountain(
            color = MountainLight,
            points = listOf(0f to h, .26f to .12f, .55f to h)
        )
        mountain(
            color = MountainMid,
            points = listOf(.09f to .55f, .26f to .12f, .42f to .64f, .56f to h)
        )
        mountain(
            color = MountainDeep,
            points = listOf(0f to h, .12f to .43f, .21f to .35f, .28f to h)
        )
        mountain(
            color = MountainMid.copy(alpha = .62f),
            points = listOf(.51f to h, .74f to .44f, 1f to h)
        )
    }
}

private fun DrawScope.mountain(color: Color, points: List<Pair<Float, Float>>) {
    val path = Path().apply {
        points.forEachIndexed { index, point ->
            val offset = Offset(size.width * point.first, point.second)
            if (index == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
        }
        close()
    }
    drawPath(path, color)
}
