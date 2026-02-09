package com.wingspan.kidsapp.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.wingspan.kidsapp.ui.theme.LightSkyBlue
import com.wingspan.kidsapp.ui.theme.SoftLavender
import com.wingspan.kidsapp.ui.theme.greytext


object AppTextStyles {


    val MainHeadingPrimary = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = SoftLavender,
        textAlign = TextAlign.Center
    )

    val MainHeadingBlack = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center
    )

    val HeadingBlack = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = greytext,
        textAlign = TextAlign.Center
    )

    val HeadingPrimary = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = LightSkyBlue,
        textAlign = TextAlign.Center
    )

    val NormalPrimary = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        color = LightSkyBlue
    )

    val NormalGrey = TextStyle(
        fontSize = 16.sp,
        color = Color.Gray
    )
    val SmallBlack = TextStyle(
        fontSize = 14.sp,
        color = greytext,
    )
    val SmallPrimary = TextStyle(
        fontSize = 14.sp,
        color = SoftLavender,
    )
    val NormalWhite = TextStyle(
        fontSize = 16.sp,
        color = Color.White
    )
    val NormalBlack = TextStyle(
        fontSize = 16.sp,
        color = greytext,
    )


    val SmallGrey = TextStyle(
        fontSize = 12.sp,
        color = Color(0xFF7C7E7C)
    )


}
