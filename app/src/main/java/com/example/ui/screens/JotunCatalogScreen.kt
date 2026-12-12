package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.data.api.DesignShareManager
import com.example.data.model.JotunColor
import com.example.data.model.UiState
import kotlinx.coroutines.launch
import com.example.ui.components.CopperGradientButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.parseHexColor
import com.example.ui.theme.CopperMid
import com.example.ui.theme.CopperPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LuxurySerifFontFamily
import com.example.ui.theme.NeutralBorder

private enum class CatalogSectionMode {
    ALL_CATALOG,
    JOURNEYS_2027
}

private val JOURNEYS_2027_THEMES = listOf(
    "ذكريات تحيينا",
    "اكتشافات تقودنا",
    "تجارب تصنعنا"
)

@Composable
fun JotunCatalogScreen(
    colorsState: UiState<List<JotunColor>>,
    focusedColorCode: String? = null,
    onConsumeFocusedColor: () -> Unit = {},
    onShareColorTracked: (designId: String, designTitle: String, shareId: String) -> Unit = { _, _, _ -> },
    onAskAdvisorAboutColor: (JotunColor) -> Unit,
    onRequestInspectionWithColor: (JotunColor) -> Unit
) {
    var sectionMode by remember { mutableStateOf(CatalogSectionMode.ALL_CATALOG) }
    var selectedJourneyTheme by remember { mutableStateOf(JOURNEYS_2027_THEMES.first()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("الكل") }
    var selectedPopularCode by remember { mutableStateOf<String?>(null) }
    var selectedColor by remember { mutableStateOf<JotunColor?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(focusedColorCode, colorsState) {
        val codeTarget = focusedColorCode?.trim()?.takeIf { it.isNotEmpty() } ?: return@LaunchedEffect
        if (colorsState is UiState.Success) {
            val matched = colorsState.data.firstOrNull {
                it.code.equals(codeTarget, ignoreCase = true)
            }
            if (matched != null) {
                selectedColor = matched
            }
            onConsumeFocusedColor()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 920.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (sectionMode == CatalogSectionMode.JOURNEYS_2027) {
                            "ألوان 2027 - Journeys"
                        } else {
                            "كتالوج ألوان جوتن"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (sectionMode == CatalogSectionMode.JOURNEYS_2027) {
                            "أحدث مجموعات جوتن العالمية 2027 المصنفة حسب الطابع"
                        } else {
                            "اختر درجة اللون المناسبة لمشروعك بدقة عالية"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = if (sectionMode == CatalogSectionMode.JOURNEYS_2027) "2027" else "JOTUN",
                        fontFamily = LuxurySerifFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = CopperPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            // Section Switcher: Full Catalog vs Journeys 2027
            Surface(
                shape = CircleShape,
                color = Color(0xFFF6F5F2),
                border = BorderStroke(1.dp, NeutralBorder.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SectionTogglePill(
                        title = "الكتالوج الكامل",
                        badge = null,
                        selected = sectionMode == CatalogSectionMode.ALL_CATALOG,
                        onClick = { sectionMode = CatalogSectionMode.ALL_CATALOG },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("catalog_tab_all")
                    )
                    SectionTogglePill(
                        title = "ألوان 2027 - Journeys",
                        badge = "جديد",
                        selected = sectionMode == CatalogSectionMode.JOURNEYS_2027,
                        onClick = { sectionMode = CatalogSectionMode.JOURNEYS_2027 },
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("catalog_tab_journeys_2027")
                    )
                }
            }

            // Pill Search Field
            Surface(
                shape = CircleShape,
                color = Color(0xFFF7F6F3),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        if (it.isNotBlank()) selectedPopularCode = null
                    },
                    placeholder = {
                        Text(
                            text = "ابحث باسم اللون أو الكود (مثل 1519)...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "بحث",
                            tint = CopperPrimary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "مسح البحث",
                                    tint = InkSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color(0xFFF7F6F3),
                        focusedBorderColor = CopperPrimary,
                        unfocusedBorderColor = NeutralBorder.copy(alpha = 0.7f),
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_search_input")
                )
            }

            when (colorsState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CopperPrimary)
                    }
                }
                is UiState.Error -> {
                    ErrorBanner(message = colorsState.message)
                }
                is UiState.Success -> {
                    val allColors = colorsState.data
                    val categories = remember(allColors) {
                        listOf("الكل") + allColors.map { it.category }.filter { it.isNotBlank() }.distinct()
                    }
                    val popularItems = remember(allColors) {
                        val codes = listOf("1519", "0552", "10341", "1624", "9918")
                        codes.mapNotNull { c -> allColors.firstOrNull { it.code == c } }
                    }

                    val filteredColors = remember(
                        allColors,
                        sectionMode,
                        selectedJourneyTheme,
                        searchQuery,
                        selectedCategory,
                        selectedPopularCode
                    ) {
                        val q = searchQuery.trim()
                        allColors.filter { color ->
                            val matchesQuery = q.isEmpty() ||
                                color.nameAr.contains(q, ignoreCase = true) ||
                                color.nameEn.contains(q, ignoreCase = true) ||
                                color.code.contains(q, ignoreCase = true)

                            if (sectionMode == CatalogSectionMode.JOURNEYS_2027) {
                                val rawTheme = color.theme.trim()
                                val matchesTheme = when (selectedJourneyTheme) {
                                    "ذكريات تحيينا" -> rawTheme.contains("ذكريات") || rawTheme.contains("memor", ignoreCase = true)
                                    "اكتشافات تقودنا" -> rawTheme.contains("اكتشاف") || rawTheme.contains("discover", ignoreCase = true)
                                    "تجارب تصنعنا" -> rawTheme.contains("تجارب") || rawTheme.contains("experienc", ignoreCase = true)
                                    else -> rawTheme.equals(selectedJourneyTheme, ignoreCase = true)
                                }
                                matchesTheme && matchesQuery
                            } else {
                                val matchesPopular = selectedPopularCode == null || color.code == selectedPopularCode
                                val matchesCategory = selectedCategory == "الكل" || color.category == selectedCategory
                                matchesPopular && matchesCategory && matchesQuery
                            }
                        }
                    }

                    if (sectionMode == CatalogSectionMode.JOURNEYS_2027) {
                        // Exact 3 Journeys 2027 Theme Tabs
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 2.dp),
                            modifier = Modifier.testTag("journeys_2027_tabs")
                        ) {
                            items(JOURNEYS_2027_THEMES) { themeTab ->
                                CatalogFilterPill(
                                    label = themeTab,
                                    selected = selectedJourneyTheme == themeTab,
                                    onClick = { selectedJourneyTheme = themeTab }
                                )
                            }
                        }
                    } else {
                        if (popularItems.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                items(popularItems, key = { "pop_${it.code}" }) { pop ->
                                    CatalogFilterPill(
                                        label = "${pop.code} • ${pop.nameAr}",
                                        selected = selectedPopularCode == pop.code,
                                        onClick = {
                                            selectedPopularCode = if (selectedPopularCode == pop.code) null else pop.code
                                        }
                                    )
                                }
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(categories) { category ->
                                CatalogFilterPill(
                                    label = category,
                                    selected = selectedCategory == category,
                                    onClick = {
                                        selectedCategory = category
                                        selectedPopularCode = null
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = if (sectionMode == CatalogSectionMode.JOURNEYS_2027) {
                            "$selectedJourneyTheme (${filteredColors.size} لون)"
                        } else {
                            "الألوان المعروضة (${filteredColors.size} من ${allColors.size})"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = InkSecondary,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (filteredColors.isEmpty()) {
                        JotunColorAccuracyDisclaimerBox()
                        EmptyStateCard(
                            title = "لا توجد ألوان مطابقة",
                            subtitle = if (sectionMode == CatalogSectionMode.JOURNEYS_2027) {
                                "سيتم عرض ألوان هذه المجموعة فور إضافتها تحت تصنيف $selectedJourneyTheme."
                            } else {
                                "جرب البحث بكود آخر أو تصفح كل العائلات اللونية."
                            },
                            icon = Icons.Rounded.Palette
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 104.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            item(
                                key = "jotun_color_accuracy_disclaimer",
                                span = { GridItemSpan(2) }
                            ) {
                                JotunColorAccuracyDisclaimerBox()
                            }
                            items(filteredColors, key = { it.id.ifBlank { it.code } }) { color ->
                                val show2027Badge = sectionMode == CatalogSectionMode.JOURNEYS_2027 ||
                                    color.theme.isNotBlank()
                                JotunColorCard(
                                    color = color,
                                    showNew2027Badge = show2027Badge,
                                    onOpenPreview = { selectedColor = color }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedColor?.let { color ->
        FullScreenJotunColorDialog(
            color = color,
            onDismiss = { selectedColor = null },
            onCopyCode = { copyJotunColorCode(context, color) },
            onShare = {
                scope.launch {
                    val prepared = DesignShareManager.prepareColorShare(context, color)
                    if (DesignShareManager.launchSystemShareSheet(context, prepared)) {
                        onShareColorTracked(prepared.designId, prepared.designTitle, prepared.shareId)
                    } else {
                        shareJotunColor(context, color)
                    }
                }
            },
            onRequestInspection = {
                selectedColor = null
                onRequestInspectionWithColor(color)
            },
            onAskAdvisor = {
                selectedColor = null
                onAskAdvisorAboutColor(color)
            }
        )
    }
}

@Composable
private fun JotunColorAccuracyDisclaimerBox() {
    Surface(
        color = Color(0xFFFFF8EE),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("jotun_color_disclaimer_box")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = CopperPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "تنويه هام: الألوان المعروضة قد تختلف عن الواقع نظراً لاختلاف دقة وإضاءة شاشات الهواتف. نرجو الاعتماد على الكتالوج الورقي الرسمي كمرجع نهائي لاختيار الدرجات.",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary
            )
        }
    }
}

@Composable
private fun SectionTogglePill(
    title: String,
    badge: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) CopperPrimary else Color.Transparent,
        shape = CircleShape,
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) Color.White else InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (badge != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = if (selected) Color.White else CopperPrimary.copy(alpha = 0.14f),
                    shape = CircleShape
                ) {
                    Text(
                        text = badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CopperPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) CopperPrimary else Color.White,
        shape = CircleShape,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) CopperPrimary else NeutralBorder
        ),
        shadowElevation = if (selected) 3.dp else 1.dp,
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun JotunColorSwatchPhoto(
    color: JotunColor,
    modifier: Modifier = Modifier
) {
    val fallbackHexColor = parseHexColor(color.hex)
    val context = LocalContext.current
    val imageUrl = color.imageUrl.trim()

    Box(
        modifier = modifier.background(fallbackHexColor),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .crossfade(true)
                    .precision(Precision.EXACT)
                    .build(),
                contentDescription = "${color.nameAr} (${color.code})",
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(fallbackHexColor),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = CopperPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                error = {
                    if (color.localImageRes != null) {
                        Image(
                            painter = painterResource(id = color.localImageRes),
                            contentDescription = color.nameAr,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(fallbackHexColor)
                        )
                    }
                }
            )
        } else if (color.localImageRes != null) {
            Image(
                painter = painterResource(id = color.localImageRes),
                contentDescription = color.nameAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun JotunColorCard(
    color: JotunColor,
    showNew2027Badge: Boolean,
    onOpenPreview: () -> Unit
) {
    val swatchShape = RoundedCornerShape(16.dp)

    Card(
        onClick = onOpenPreview,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(0.8.dp, Color(0xFFECE8E1)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("jotun_color_${color.code}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.02f)
                    .clip(swatchShape)
                    .border(1.dp, Color(0xFFE7E2DA), swatchShape)
            ) {
                JotunColorSwatchPhoto(
                    color = color,
                    modifier = Modifier.fillMaxSize()
                )

                if (showNew2027Badge) {
                    Surface(
                        color = Color.White.copy(alpha = 0.94f),
                        shape = CircleShape,
                        border = BorderStroke(0.8.dp, CopperMid.copy(alpha = 0.55f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "جديد 2027",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CopperPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = color.nameAr,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = color.nameEn,
                    fontFamily = LuxurySerifFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Surface(
                    color = CopperPrimary.copy(alpha = 0.1f),
                    shape = CircleShape,
                    border = BorderStroke(0.8.dp, CopperMid.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = color.code,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = CopperPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FullScreenJotunColorDialog(
    color: JotunColor,
    onDismiss: () -> Unit,
    onCopyCode: () -> Unit,
    onShare: () -> Unit,
    onRequestInspection: () -> Unit,
    onAskAdvisor: () -> Unit
) {
    val fallbackSwatch = parseHexColor(color.hex)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(fallbackSwatch)
        ) {
            JotunColorSwatchPhoto(
                color = color,
                modifier = Modifier.fillMaxSize()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color.White),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "إغلاق",
                            tint = InkPrimary
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = onAskAdvisor,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, Color.White),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "استشر الذكاء الاصطناعي",
                                tint = CopperPrimary
                            )
                        }
                    }

                    Surface(
                        onClick = onShare,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, Color.White),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "مشاركة",
                                tint = InkPrimary
                            )
                        }
                    }
                }
            }

            Surface(
                color = Color.White.copy(alpha = 0.88f),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.92f)),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 18.dp)
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = CopperPrimary.copy(alpha = 0.12f),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = "JOTUN ${color.code}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CopperPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                                if (color.theme.isNotBlank()) {
                                    Surface(
                                        color = CopperPrimary,
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = "جديد 2027",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = color.nameAr,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            Text(
                                text = color.nameEn,
                                fontFamily = LuxurySerifFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = InkSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(fallbackSwatch)
                                .border(2.dp, Color.White, CircleShape)
                                .border(1.dp, CopperMid.copy(alpha = 0.45f), CircleShape)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCopyCode,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, InkPrimary),
                            modifier = Modifier
                                .weight(0.85f)
                                .height(54.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                tint = InkPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "نسخ الكود",
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        CopperGradientButton(
                            onClick = onRequestInspection,
                            modifier = Modifier.weight(1.35f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "اطلب معاينة بهذا اللون",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun copyJotunColorCode(context: Context, color: JotunColor) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("jotun_code", "${color.code} - ${color.nameEn}"))
    Toast.makeText(context, "تم نسخ كود اللون ${color.code}", Toast.LENGTH_SHORT).show()
}

private fun shareJotunColor(context: Context, color: JotunColor) {
    val text = "لون جوتن ${color.nameAr} (${color.nameEn}) — كود: ${color.code}\nمختار من كتالوج شركة الرضا للدهانات والديكور | 01115134295"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "مشاركة لون جوتن"))
    }
}
