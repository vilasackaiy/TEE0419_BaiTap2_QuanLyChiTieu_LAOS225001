package com.laos225001.sochitieu.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.laos225001.sochitieu.data.TransactionType

/**
 * Biểu tượng và màu sắc nhận diện cho từng hạng mục thu/chi của sinh viên.
 */
data class CategoryVisual(
    val icon: ImageVector,
    val color: Color,
    val softBackground: Color
)

object CategoryStyle {
    fun forCategory(category: String, type: TransactionType): CategoryVisual {
        val (icon, color) = when (category) {
            // Chi tiêu
            "Ăn uống" -> Icons.Rounded.Restaurant to CatFood
            "Tiền trọ" -> Icons.Rounded.Home to CatRent
            "Đi lại" -> Icons.Rounded.DirectionsBus to CatTransport
            "Học tập" -> Icons.Rounded.School to CatStudy
            "Giải trí" -> Icons.Rounded.Movie to CatEntertainment
            "Mua sắm" -> Icons.Rounded.ShoppingBag to CatShopping

            // Thu nhập
            "Trợ cấp gia đình" -> Icons.Rounded.AccountBalanceWallet to CatAllowance
            "Làm thêm" -> Icons.Rounded.Work to CatPartTime
            "Học bổng" -> Icons.Rounded.WorkspacePremium to CatScholarship

            else -> Icons.Rounded.Category to if (type == TransactionType.INCOME) CatAllowance else CatOther
        }
        return CategoryVisual(
            icon = icon,
            color = color,
            softBackground = color.copy(alpha = 0.14f)
        )
    }
}
