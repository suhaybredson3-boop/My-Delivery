package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BuyerUser
import com.example.data.model.CategoryConfig
import com.example.ui.components.MarketplaceCard
import com.example.ui.components.SvgIcon
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDark
import com.example.ui.theme.BrandWhite

@Composable
fun HomeShellScreen(
    buyerUser: BuyerUser?,
    searchQuery: String,
    configuredCategories: List<CategoryConfig>,
    onSearchQueryChange: (String) -> Unit,
    onSeeMoreCategoriesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .testTag("home_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.home_search_hint),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    leadingIcon = {
                        SvgIcon(
                            iconRes = R.drawable.ic_search,
                            contentDescription = stringResource(id = R.string.cd_search),
                            size = 20.dp,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                SvgIcon(
                                    iconRes = R.drawable.ic_close,
                                    contentDescription = null,
                                    size = 18.dp,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input"),
                )
            }

            item {
                HomeHeroBanner(buyerName = buyerUser?.fullName)
            }

            item {
                SectionHeaderRow(
                    title = stringResource(id = R.string.home_categories_title),
                    actionLabel = stringResource(id = R.string.home_see_more),
                    onActionClick = onSeeMoreCategoriesClick,
                    actionTestTag = "home_categories_see_more",
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (configuredCategories.isEmpty()) {
                    EmptyShellCard(
                        iconRes = R.drawable.ic_nav_categories,
                        title = stringResource(id = R.string.home_categories_pending_title),
                        subtitle = stringResource(id = R.string.home_categories_pending_desc),
                        modifier = Modifier.testTag("home_categories_empty_card"),
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(configuredCategories, key = { it.id }) { category ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                )
                            }
                        }
                    }
                }
            }

            item {
                CatalogSectionShell(
                    iconRes = R.drawable.ic_star,
                    title = stringResource(id = R.string.home_featured_title),
                )
            }

            item {
                CatalogSectionShell(
                    iconRes = R.drawable.ic_trending,
                    title = stringResource(id = R.string.home_popular_title),
                )
            }

            item {
                CatalogSectionShell(
                    iconRes = R.drawable.ic_new_releases,
                    title = stringResource(id = R.string.home_new_arrivals_title),
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun HomeHeroBanner(buyerName: String?) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_hero_banner"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(BrandGreen, BrandGreenDark),
                    ),
                )
                .padding(20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BrandWhite.copy(alpha = 0.2f),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            SvgIcon(
                                iconRes = R.drawable.ic_verified_buyer,
                                contentDescription = null,
                                size = 14.dp,
                                tint = BrandWhite,
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (!buyerName.isNullOrBlank()) {
                                    "Hi, $buyerName"
                                } else {
                                    stringResource(id = R.string.brand_tagline)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandWhite,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(id = R.string.home_hero_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = BrandWhite,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(id = R.string.home_hero_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandWhite.copy(alpha = 0.92f),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BrandWhite.copy(alpha = 0.16f),
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        SvgIcon(
                            iconRes = R.drawable.ic_delivery_truck,
                            contentDescription = null,
                            size = 32.dp,
                            tint = BrandWhite,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogSectionShell(
    @DrawableRes iconRes: Int,
    title: String,
) {
    Column {
        SectionHeaderRow(
            title = title,
            actionLabel = null,
            onActionClick = {},
        )
        Spacer(modifier = Modifier.height(10.dp))
        EmptyShellCard(
            iconRes = iconRes,
            title = title,
            subtitle = stringResource(id = R.string.home_catalog_pending_desc),
        )
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionLabel: String?,
    onActionClick: () -> Unit,
    actionTestTag: String? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (actionLabel != null) {
            TextButton(
                onClick = onActionClick,
                modifier = if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier,
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.width(2.dp))
                SvgIcon(
                    iconRes = R.drawable.ic_chevron_right,
                    contentDescription = null,
                    size = 16.dp,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
fun EmptyShellCard(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    MarketplaceCard(
        modifier = modifier,
        cornerRadius = 18.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    SvgIcon(
                        iconRes = iconRes,
                        contentDescription = null,
                        size = 24.dp,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
