package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Recipe
import com.example.data.model.RecipeDifficulty
import com.example.data.model.resolveRecipeImageRes

@Composable
fun TintedPill(
    text: String,
    tint: Color,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(100.dp)
    val bg = tint.copy(alpha = 0.14f)
    val border = BorderStroke(1.dp, tint.copy(alpha = 0.32f))

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = bg,
            border = border
        ) {
            TintedPillContent(text = text, tint = tint, leadingIcon = leadingIcon, trailingIcon = trailingIcon)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = bg,
            border = border
        ) {
            TintedPillContent(text = text, tint = tint, leadingIcon = leadingIcon, trailingIcon = trailingIcon)
        }
    }
}

@Composable
private fun TintedPillContent(
    text: String,
    tint: Color,
    leadingIcon: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?
) {
    Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (leadingIcon != null) leadingIcon()
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = tint
        )
        if (trailingIcon != null) trailingIcon()
    }
}

@Composable
fun DifficultyBadge(
    difficulty: RecipeDifficulty,
    modifier: Modifier = Modifier,
    onPhotoOverlay: Boolean = false
) {
    val accentColor = when (difficulty) {
        RecipeDifficulty.EASY -> MaterialTheme.colorScheme.tertiary
        RecipeDifficulty.MEDIUM -> MaterialTheme.colorScheme.secondary
        RecipeDifficulty.CHEF -> MaterialTheme.colorScheme.primary
    }

    if (onPhotoOverlay) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(100.dp),
            color = Color(0xCC141110),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = difficulty.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFF6F0E8)
                )
            }
        }
    } else {
        TintedPill(
            text = difficulty.label,
            tint = accentColor,
            modifier = modifier,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
            }
        )
    }
}

@Composable
fun MissingItemsBadge(
    missingCount: Int,
    modifier: Modifier = Modifier
) {
    val hasMissing = missingCount > 0
    val tint = if (hasMissing) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.tertiary
    }
    val label = when (missingCount) {
        0 -> stringResource(R.string.label_missing_none)
        1 -> stringResource(R.string.label_missing_count_one)
        else -> stringResource(R.string.label_missing_count_many, missingCount)
    }

    TintedPill(
        text = label,
        tint = tint,
        modifier = modifier,
        leadingIcon = {
            Icon(
                imageVector = if (hasMissing) Icons.Filled.ShoppingBag else Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeCard(
    recipe: Recipe,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier,
    showDeleteAction: Boolean = false,
    onDelete: (() -> Unit)? = null
) {
    val imageRes = resolveRecipeImageRes(recipe.imageKey)
    val timedStepsCount = recipe.steps.count { it.timerSeconds > 0 }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("recipe_card_${recipe.id}")
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            if (imageRes != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                ) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = stringResource(R.string.cd_recipe_photo, recipe.title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x33141110),
                                        Color(0x1A141110),
                                        Color(0xD9141110)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xB3141110),
                            border = BorderStroke(1.dp, Color(0x40F6F0E8))
                        ) {
                            if (showDeleteAction && onDelete != null) {
                                IconButton(
                                    onClick = onDelete,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("delete_recipe_${recipe.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_delete_recipe),
                                        tint = Color(0xFFF6F0E8)
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = onToggleSave,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("bookmark_recipe_${recipe.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = stringResource(
                                            if (isSaved) R.string.cd_unsave_recipe else R.string.cd_save_recipe
                                        ),
                                        tint = if (isSaved) MaterialTheme.colorScheme.primary else Color(0xFFF6F0E8)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DifficultyBadge(difficulty = recipe.difficulty, onPhotoOverlay = true)
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = Color(0xCC141110),
                            border = BorderStroke(1.dp, Color(0x33F6F0E8))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = Color(0xFFF6F0E8),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = stringResource(R.string.label_prep_time, recipe.totalTimeMinutes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFF6F0E8)
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = recipe.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = recipe.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (imageRes == null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        if (showDeleteAction && onDelete != null) {
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("delete_recipe_${recipe.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_recipe),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            IconButton(
                                onClick = onToggleSave,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("bookmark_recipe_${recipe.id}")
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = stringResource(
                                        if (isSaved) R.string.cd_unsave_recipe else R.string.cd_save_recipe
                                    ),
                                    tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (imageRes == null) {
                        DifficultyBadge(difficulty = recipe.difficulty)
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = stringResource(R.string.label_prep_time, recipe.totalTimeMinutes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    MissingItemsBadge(missingCount = recipe.missingIngredients.size)

                    if (timedStepsCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "$timedStepsCount timers",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (recipe.missingIngredients.isNotEmpty()) {
                    Text(
                        text = "Missing: ${recipe.missingIngredients.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
