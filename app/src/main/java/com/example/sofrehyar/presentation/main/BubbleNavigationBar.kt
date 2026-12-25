package com.example.sofrehyar.presentation.main

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.sofrehyar.ui.theme.SofrehColors

private val ActiveColor = SofrehColors.Rose
private val MutedColor = SofrehColors.Muted

sealed class NavItem(
    val route: String,
    val title: String,
    val outlineIcon: ImageVector,
    val filledIcon: ImageVector,
) {
    object Home : NavItem("home", "خانه", Icons.Outlined.Home, Icons.Filled.Home)
    object Pantry : NavItem("pantry", "انبار من", Icons.Outlined.Inventory2, Icons.Filled.Inventory2)
    object Recipe : NavItem("recipe", "پیشنهاد پخت", Icons.Outlined.AutoAwesome, Icons.Filled.AutoAwesome)
    object ShoppingList : NavItem("shopping_list", "لیست خرید", Icons.Outlined.ShoppingBasket, Icons.Filled.ShoppingBasket)
    object Profile : NavItem("profile", "پروفایل", Icons.Outlined.Person, Icons.Filled.Person)
}

val navItems = listOf(
    NavItem.Home,
    NavItem.Pantry,
    NavItem.Recipe,
    NavItem.ShoppingList,
    NavItem.Profile,
)

@Composable
fun BubbleNavigationBar(navController: NavHostController) {
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
    ) {
        // ۱. نوار سفید پس‌زمینه با سایه و گوشه‌های گرد که تا پایین‌ترین نقطه صفحه (پشت نوار سیستم) ادامه می‌یابد
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .shadow(elevation = 16.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), spotColor = Color(0x293E2E28))
                .background(SofrehColors.Paper, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(68.dp),
        )

        // ۲. ردیف آیتم‌های نویگیشن‌بار بالاتر از نوار سیستم‌عامل با ارتفاع ثابت ۶۸ دی‌پی
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(68.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            navItems.forEach { item ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    BubbleNavItem(
                        item = item,
                        selected = currentRoute == item.route,
                        onClick = {
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun BubbleNavItem(
    item: NavItem,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val progress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "bubblePop",
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) Color.White else MutedColor,
        label = "bubbleIconColor",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) ActiveColor else MutedColor,
        label = "bubbleTextColor",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .offset(y = (-12).dp * progress),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .requiredSize(46.dp)
                    .scale(progress.coerceAtLeast(0f))
                    .shadow(elevation = 6.dp * progress.coerceIn(0f, 1f), shape = CircleShape, spotColor = Color(0x33D98291))
                    .background(ActiveColor, shape = CircleShape),
            )
            Icon(
                imageVector = if (selected) item.filledIcon else item.outlineIcon,
                contentDescription = item.title,
                tint = iconColor,
                modifier = Modifier.size(22.dp),
            )
        }

        Spacer(modifier = Modifier.height(1.dp))

        Text(
            text = item.title,
            fontSize = 10.5.sp,
            color = textColor,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
