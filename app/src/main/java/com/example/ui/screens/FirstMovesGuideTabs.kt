package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MovementActivityCompletionEntity
import com.example.domain.FirstMovesCatalog
import com.example.domain.MovementGameGuide

@Composable
fun CrawlingModuleTab(
    todayCompletionByGameId: Map<String, MovementActivityCompletionEntity>,
    bottomInset: Dp = 0.dp,
    onToggleComplete: (MovementGameGuide) -> Unit
) {
    var subMode by remember { mutableIntStateOf(0) } // 0 = Bilgilendirme, 1 = Oyunlar

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset + 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_first_moves_crawling),
                        contentDescription = "Emekleme gelişimi illüstrasyonu",
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Emekleme Gelişimi ve Oyunlar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = FirstMovesCatalog.CRAWLING_VARIATION_NOTE,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = subMode == 0,
                                onClick = { subMode = 0 },
                                label = { Text("Bilgilendirme (${FirstMovesCatalog.crawlingGuideTopics.size})") },
                                modifier = Modifier.testTag("crawling_sub_info")
                            )
                            FilterChip(
                                selected = subMode == 1,
                                onClick = { subMode = 1 },
                                label = { Text("Teşvik Oyunları (${FirstMovesCatalog.crawlingGames.size})") },
                                modifier = Modifier.testTag("crawling_sub_games")
                            )
                        }
                    }
                }
            }
        }

        if (subMode == 0) {
            items(FirstMovesCatalog.crawlingGuideTopics, key = { it.id }) { topic ->
                ElevatedCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${topic.orderIndex}. ${topic.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = topic.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        topic.details.forEach { detail ->
                            Text("• $detail", style = MaterialTheme.typography.bodySmall)
                        }
                        topic.highlightNote?.let { note ->
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            items(FirstMovesCatalog.crawlingGames, key = { it.id }) { game ->
                MovementGameDetailCard(
                    game = game,
                    isCompletedToday = todayCompletionByGameId.containsKey(game.id),
                    onToggleComplete = { onToggleComplete(game) }
                )
            }
        }
    }
}

@Composable
fun WalkingModuleTab(
    todayCompletionByGameId: Map<String, MovementActivityCompletionEntity>,
    bottomInset: Dp = 0.dp,
    onToggleComplete: (MovementGameGuide) -> Unit
) {
    var subMode by remember { mutableIntStateOf(0) } // 0 = Aşamalar, 1 = Etkinlikler

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset + 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_first_moves_walking),
                        contentDescription = "Yürüme gelişimi illüstrasyonu",
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Yürüme Gelişimi ve Etkinlikler", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = FirstMovesCatalog.WALKING_NEVER_FORCE_NOTE,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = subMode == 0,
                                onClick = { subMode = 0 },
                                label = { Text("Yürüme Aşamaları (${FirstMovesCatalog.walkingStages.size})") },
                                modifier = Modifier.testTag("walking_sub_stages")
                            )
                            FilterChip(
                                selected = subMode == 1,
                                onClick = { subMode = 1 },
                                label = { Text("Etkinlikler (${FirstMovesCatalog.walkingGames.size})") },
                                modifier = Modifier.testTag("walking_sub_games")
                            )
                        }
                    }
                }
            }
        }

        if (subMode == 0) {
            items(FirstMovesCatalog.walkingStages, key = { it.id }) { stage ->
                ElevatedCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${stage.orderIndex}. ${stage.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stage.ageContext,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(stage.description, style = MaterialTheme.typography.bodyMedium)

                        Text(
                            text = "Ebeveynlerin Yapabilecekleri",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        stage.whatParentsCanDo.forEach { item ->
                            Text("• $item", style = MaterialTheme.typography.bodySmall)
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Kaçınılması Gerekenler",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                stage.whatToAvoid.forEach { avoid ->
                                    Text(
                                        text = "• $avoid",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            items(FirstMovesCatalog.walkingGames, key = { it.id }) { game ->
                MovementGameDetailCard(
                    game = game,
                    isCompletedToday = todayCompletionByGameId.containsKey(game.id),
                    onToggleComplete = { onToggleComplete(game) }
                )
            }
        }
    }
}
