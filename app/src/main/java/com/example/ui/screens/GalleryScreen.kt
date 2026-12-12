package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.api.DeepLinkParser
import com.example.data.api.DesignShareManager
import com.example.data.model.GalleryProject
import com.example.data.model.UiState
import com.example.ui.components.CopperGradientButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.theme.CopperMid
import com.example.ui.theme.CopperPrimary
import com.example.ui.theme.CreamChip
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeutralBorder
import kotlinx.coroutines.launch

@Composable
fun GalleryScreen(
    galleryState: UiState<List<GalleryProject>>,
    focusedDesignId: String? = null,
    onConsumeFocusedDesign: () -> Unit = {},
    onShareRecorded: (designId: String, designTitle: String, shareId: String) -> Unit = { _, _, _ -> },
    onRequestSimilarProject: (GalleryProject) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedCategory by remember { mutableStateOf("الكل") }
    var zoomedProject by remember { mutableStateOf<Pair<GalleryProject, Int>?>(null) }
    var spotlightProject by remember { mutableStateOf<Pair<GalleryProject, Int>?>(null) }
    var sharingProjectId by remember { mutableStateOf<String?>(null) }

    fun resolveFallbackRes(project: GalleryProject, index: Int): Int {
        return project.localDrawableRes ?: if (index % 2 == 0) {
            R.drawable.img_company_hero_1796760807349
        } else {
            R.drawable.img_gallery_placeholder_1796760807093
        }
    }

    fun triggerProjectShare(project: GalleryProject, fallbackRes: Int) {
        if (sharingProjectId != null) return
        sharingProjectId = project.id.ifBlank { project.title }
        scope.launch {
            val prepared = DesignShareManager.prepareDesignShare(
                context = context,
                project = project,
                fallbackDrawableRes = fallbackRes
            )
            sharingProjectId = null
            val launched = DesignShareManager.launchSystemShareSheet(context, prepared)
            if (launched) {
                onShareRecorded(prepared.designId, prepared.designTitle, prepared.shareId)
            } else {
                Toast.makeText(context, "تعذر فتح قائمة المشاركة على هذا الجهاز.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(focusedDesignId, galleryState) {
        val targetId = focusedDesignId?.trim()?.takeIf { it.isNotEmpty() } ?: return@LaunchedEffect
        if (galleryState is UiState.Success) {
            val projects = galleryState.data
            val matchedIndex = projects.indexOfFirst { proj ->
                proj.id.equals(targetId, ignoreCase = true) ||
                    DeepLinkParser.sanitizeId(proj.id).equals(targetId, ignoreCase = true)
            }
            if (matchedIndex >= 0) {
                val matched = projects[matchedIndex]
                selectedCategory = "الكل"
                spotlightProject = matched to resolveFallbackRes(matched, matchedIndex)
            } else {
                Toast.makeText(context, "تم فتح معرض ديكورات الرضا 2026–2027", Toast.LENGTH_SHORT).show()
            }
            onConsumeFocusedDesign()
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
                .widthIn(max = 840.dp)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ديكورات الرضا 2026–2027",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "معرض الأعمال المنفذة بالخامات والأكواد الحقيقية • شارك أي تصميم بضغطة واحدة",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = CreamChip,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "2026–2027",
                        style = MaterialTheme.typography.labelMedium,
                        color = CopperPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            when (galleryState) {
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
                    ErrorBanner(message = galleryState.message)
                }
                is UiState.Success -> {
                    val projects = galleryState.data
                    val categories = remember(projects) {
                        listOf("الكل") + projects.map { it.category }.filter { it.isNotBlank() }.distinct()
                    }
                    val filtered = remember(projects, selectedCategory) {
                        if (selectedCategory == "الكل") projects
                        else projects.filter { it.category == selectedCategory }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    if (filtered.isEmpty()) {
                        EmptyStateCard(
                            title = "لا توجد أعمال في هذا التصنيف",
                            subtitle = "تصفح كل الأعمال لعرض أحدث تشطيبات شركة الرضا.",
                            icon = Icons.Rounded.PhotoLibrary
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(filtered, key = { idx, item -> item.id.ifBlank { "proj_$idx" } }) { idx, project ->
                                val fallbackRes = resolveFallbackRes(project, idx)
                                val isSharingThis = sharingProjectId == project.id.ifBlank { project.title }
                                GalleryProjectCard(
                                    project = project,
                                    fallbackDrawableRes = fallbackRes,
                                    isSharing = isSharingThis,
                                    onZoomImage = { zoomedProject = project to fallbackRes },
                                    onShareDesign = { triggerProjectShare(project, fallbackRes) },
                                    onRequestSimilar = { onRequestSimilarProject(project) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    spotlightProject?.let { (project, fallbackRes) ->
        DesignDetailSpotlightDialog(
            project = project,
            fallbackDrawableRes = fallbackRes,
            isSharing = sharingProjectId == project.id.ifBlank { project.title },
            onDismiss = { spotlightProject = null },
            onZoomImage = {
                spotlightProject = null
                zoomedProject = project to fallbackRes
            },
            onShareDesign = { triggerProjectShare(project, fallbackRes) },
            onRequestSimilar = {
                spotlightProject = null
                onRequestSimilarProject(project)
            }
        )
    }

    zoomedProject?.let { (project, fallbackRes) ->
        ZoomablePortfolioImageDialog(
            project = project,
            fallbackDrawableRes = fallbackRes,
            isSharing = sharingProjectId == project.id.ifBlank { project.title },
            onDismiss = { zoomedProject = null },
            onShareDesign = { triggerProjectShare(project, fallbackRes) },
            onRequestSimilar = {
                zoomedProject = null
                onRequestSimilarProject(project)
            }
        )
    }
}

@Composable
private fun GalleryProjectCard(
    project: GalleryProject,
    fallbackDrawableRes: Int,
    isSharing: Boolean,
    onZoomImage: () -> Unit,
    onShareDesign: () -> Unit,
    onRequestSimilar: () -> Unit
) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, NeutralBorder),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.testTag("portfolio_card_${project.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(onClick = onZoomImage)
            ) {
                PortfolioProjectImage(
                    imageUrl = project.imageUrl,
                    fallbackDrawableRes = fallbackDrawableRes,
                    contentDescription = project.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = EmeraldSoftBg.copy(alpha = 0.95f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = project.badgeText.ifBlank { "تم التنفيذ الفعلي" },
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSuccess,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = project.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = NeutralBorder, thickness = 1.dp)

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = project.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )

                Surface(
                    color = Color(0xFFFAF8F6),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (project.materialName.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Layers,
                                    contentDescription = null,
                                    tint = CopperPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "الخامة: ${project.materialName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkPrimary
                                )
                            }
                        }
                        if (project.colorCode.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = null,
                                    tint = CopperPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "كود اللون: ${project.colorCode}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CopperPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (project.location.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = InkSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = project.location,
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                        }
                    }

                    if (project.areaSqm.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SquareFoot,
                                contentDescription = null,
                                tint = CopperPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = project.areaSqm,
                                style = MaterialTheme.typography.labelMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Action Row 1: Share Design + Zoom Image
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onShareDesign,
                        enabled = !isSharing,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, CopperPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CreamChip.copy(alpha = 0.5f),
                            contentColor = CopperPrimary
                        ),
                        modifier = Modifier
                            .weight(1.1f)
                            .heightIn(min = 48.dp)
                            .testTag("share_design_button_${project.id}")
                    ) {
                        if (isSharing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(17.dp),
                                color = CopperPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "جاري التجهيز...",
                                color = CopperPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "مشاركة التصميم",
                                tint = CopperPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "مشاركة التصميم",
                                color = CopperPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onZoomImage,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, InkPrimary.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(0.9f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomIn,
                            contentDescription = "تكبير الصورة",
                            tint = InkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "تكبير الصورة",
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Action Row 2: Request Similar Execution
                CopperGradientButton(
                    onClick = onRequestSimilar,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "طلب تنفيذ مماثل",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun DesignDetailSpotlightDialog(
    project: GalleryProject,
    fallbackDrawableRes: Int,
    isSharing: Boolean,
    onDismiss: () -> Unit,
    onZoomImage: () -> Unit,
    onShareDesign: () -> Unit,
    onRequestSimilar: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .padding(horizontal = 16.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.2.dp, CopperMid.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .testTag("design_spotlight_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = CreamChip,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, CopperMid.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "ديكورات الرضا 2026–2027",
                                style = MaterialTheme.typography.labelMedium,
                                color = CopperPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = Color(0xFFF6F5F2),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "إغلاق",
                                    tint = InkPrimary
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onZoomImage)
                    ) {
                        PortfolioProjectImage(
                            imageUrl = project.imageUrl,
                            fallbackDrawableRes = fallbackDrawableRes,
                            contentDescription = project.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    if (project.materialName.isNotBlank()) {
                        Text(
                            text = "الخامة: ${project.materialName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }
                    if (project.colorCode.isNotBlank()) {
                        Text(
                            text = "كود اللون / التشطيب: ${project.colorCode}",
                            style = MaterialTheme.typography.labelLarge,
                            color = CopperPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onShareDesign,
                            enabled = !isSharing,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, CopperPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("spotlight_share_design_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                tint = CopperPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSharing) "جاري التجهيز..." else "مشاركة التصميم",
                                color = CopperPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        CopperGradientButton(
                            onClick = onRequestSimilar,
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Text("طلب تنفيذ مماثل")
                        }
                    }

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("تصفح كل أعمال شركة الرضا", color = InkSecondary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoomablePortfolioImageDialog(
    project: GalleryProject,
    fallbackDrawableRes: Int,
    isSharing: Boolean,
    onDismiss: () -> Unit,
    onShareDesign: () -> Unit,
    onRequestSimilar: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 3.2f)
                            scale = newScale
                            offset = if (newScale > 1f) {
                                Offset(
                                    x = (offset.x + pan.x).coerceIn(-600f, 600f),
                                    y = (offset.y + pan.y).coerceIn(-600f, 600f)
                                )
                            } else {
                                Offset.Zero
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                val imgModifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
                PortfolioProjectImage(
                    imageUrl = project.imageUrl,
                    fallbackDrawableRes = fallbackDrawableRes,
                    contentDescription = project.title,
                    contentScale = ContentScale.Fit,
                    modifier = imgModifier
                )
            }

            Surface(
                onClick = onDismiss,
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp)
                    .align(Alignment.TopEnd)
                    .size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "إغلاق",
                        tint = InkPrimary
                    )
                }
            }

            Surface(
                color = Color.White.copy(alpha = 0.94f),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Text(
                        text = listOf(project.materialName, project.colorCode).filter { it.isNotBlank() }.joinToString(" • "),
                        style = MaterialTheme.typography.labelLarge,
                        color = CopperPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onShareDesign,
                            enabled = !isSharing,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, CopperPrimary),
                            modifier = Modifier
                                .weight(0.95f)
                                .heightIn(min = 52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "مشاركة التصميم",
                                tint = CopperPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSharing) "تجهيز..." else "مشاركة التصميم",
                                color = CopperPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        CopperGradientButton(
                            onClick = onRequestSimilar,
                            modifier = Modifier.weight(1.1f)
                        ) {
                            Text("طلب تنفيذ مماثل")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PortfolioProjectImage(
    imageUrl: String,
    fallbackDrawableRes: Int,
    contentDescription: String,
    contentScale: ContentScale,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    if (imageUrl.isNotBlank()) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
            loading = {
                Image(
                    painter = painterResource(id = fallbackDrawableRes),
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize()
                )
            },
            error = {
                Image(
                    painter = painterResource(id = fallbackDrawableRes),
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
    } else {
        Image(
            painter = painterResource(id = fallbackDrawableRes),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}
