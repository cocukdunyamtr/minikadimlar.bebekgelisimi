package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ActivityStepMotion
import com.example.domain.ActivityVisualKey

@DrawableRes
fun activityCoverDrawable(visualKey: ActivityVisualKey): Int = when (visualKey) {
    ActivityVisualKey.TUMMY_CARDS -> R.drawable.img_game_tummy_cards
    ActivityVisualKey.RED_POMPON -> R.drawable.img_step_red_pompon
    ActivityVisualKey.LULLABY_CHAT -> R.drawable.img_game_cuddle_massage
    ActivityVisualKey.MASSAGE_BICYCLE -> R.drawable.img_step_massage_bicycle
    ActivityVisualKey.WATER_BATH -> R.drawable.img_game_bath_music
    ActivityVisualKey.SENSORY_FABRICS -> R.drawable.img_game_sensory_basket
    ActivityVisualKey.PEEKABOO_MIRROR -> R.drawable.img_game_mirror_cups
    ActivityVisualKey.PEEKABOO_PARENT -> R.drawable.img_game_peekaboo_parent
    ActivityVisualKey.TREASURE_BASKET -> R.drawable.img_game_sensory_basket
    ActivityVisualKey.CUSHION_CLIMB -> R.drawable.img_game_cushion_climb
    ActivityVisualKey.BABY_ROLLING -> R.drawable.img_game_baby_rolling
    ActivityVisualKey.BALL_PLAY -> R.drawable.img_step_ball_pass
    ActivityVisualKey.FIRST_STEPS -> R.drawable.img_step_first_steps
    ActivityVisualKey.RATTLE_MUSIC -> R.drawable.img_step_rattle_music
    ActivityVisualKey.NEWBORN_RATTLE -> R.drawable.img_game_newborn_rattle
    ActivityVisualKey.KITCHEN_DRUM -> R.drawable.img_game_kitchen_drum
    ActivityVisualKey.ANIMAL_BOOK -> R.drawable.img_game_book_lullaby
    ActivityVisualKey.CUP_STACKING -> R.drawable.img_game_cup_stacking
    ActivityVisualKey.PLAY_GYM -> R.drawable.img_game_play_gym
    ActivityVisualKey.FINGER_PAINT -> R.drawable.img_game_finger_paint
    ActivityVisualKey.SUN_SHADOW -> R.drawable.img_game_sun_shadow
}

@DrawableRes
fun stepIllustrationDrawable(motion: ActivityStepMotion): Int = when (motion) {
    ActivityStepMotion.BABY_TUMMY_LIFT,
    ActivityStepMotion.CARD_FOCUS_TRACKING -> R.drawable.img_game_tummy_cards

    ActivityStepMotion.RED_POMPON_TRACK -> R.drawable.img_step_red_pompon

    ActivityStepMotion.PARENT_BABY_FACE_CHAT,
    ActivityStepMotion.VOICE_LULLABY_CHAT,
    ActivityStepMotion.SKIN_TO_SKIN_CUDDLE -> R.drawable.img_game_cuddle_massage

    ActivityStepMotion.GENTLE_MASSAGE_STROKES,
    ActivityStepMotion.BICYCLE_LEGS_EXERCISE -> R.drawable.img_step_massage_bicycle

    ActivityStepMotion.FABRIC_TOUCH_HAND_FOOT,
    ActivityStepMotion.TREASURE_BASKET_PLAY,
    ActivityStepMotion.BABY_GRASP_CLOTH -> R.drawable.img_game_sensory_basket

    ActivityStepMotion.PLAY_GYM_REACH -> R.drawable.img_game_play_gym

    ActivityStepMotion.MIRROR_PEEKABOO_CLOTHS,
    ActivityStepMotion.MIRROR_SIT_TOGETHER -> R.drawable.img_game_mirror_cups

    ActivityStepMotion.PARENT_CLOTH_PEEKABOO -> R.drawable.img_game_peekaboo_parent

    ActivityStepMotion.ROLLING_SIDE_TO_TUMMY -> R.drawable.img_game_baby_rolling

    ActivityStepMotion.CUSHION_CRAWL_COURSE,
    ActivityStepMotion.TOY_TARGET_BOUNCE -> R.drawable.img_game_cushion_climb

    ActivityStepMotion.HAND_TO_HAND_PASS,
    ActivityStepMotion.SITTING_BALANCE_REACH,
    ActivityStepMotion.ROLL_BALL_BACK_FORTH -> R.drawable.img_step_ball_pass

    ActivityStepMotion.CRUISING_ALONG_SOFA,
    ActivityStepMotion.FIRST_STEPS_WALK -> R.drawable.img_step_first_steps

    ActivityStepMotion.CUP_NEST_AND_STACK,
    ActivityStepMotion.BOX_DROP_AND_FIND -> R.drawable.img_game_cup_stacking

    ActivityStepMotion.BOOK_OPEN_AND_POINT -> R.drawable.img_game_book_lullaby

    ActivityStepMotion.NEWBORN_PALM_RATTLE -> R.drawable.img_game_newborn_rattle

    ActivityStepMotion.KITCHEN_SPOON_DRUM -> R.drawable.img_game_kitchen_drum

    ActivityStepMotion.STRETCH_SHADOW_LIGHT -> R.drawable.img_game_sun_shadow

    ActivityStepMotion.SOUND_LISTEN_WAVES,
    ActivityStepMotion.GRASP_RATTLE_SHAKE,
    ActivityStepMotion.CLAP_AND_RHYTHM_DRUM -> R.drawable.img_step_rattle_music

    ActivityStepMotion.WATER_SPLASH_BATH -> R.drawable.img_game_bath_music

    ActivityStepMotion.FINGER_PAINT_PLAY -> R.drawable.img_game_finger_paint
}

@DrawableRes
fun stepIllustrationDrawable(
    activityId: String,
    stepIndex: Int,
    motion: ActivityStepMotion
): Int = StepVisualCatalog.resolve(activityId, stepIndex, motion, "").backdropRes

@Composable
fun ZoomableGameIllustration(
    motion: ActivityStepMotion,
    title: String,
    cueLabel: String,
    modifier: Modifier = Modifier,
    activityId: String = "",
    stepIndex: Int = -1
) {
    val stepPlan = remember(activityId, stepIndex, motion, cueLabel) {
        StepVisualCatalog.resolve(activityId, stepIndex, motion, cueLabel)
    }
    val zoomTransition = rememberInfiniteTransition(label = "game_step_zoom_in_out")
    val zoomScale by zoomTransition.animateFloat(
        initialValue = stepPlan.zoomMin,
        targetValue = stepPlan.zoomMax,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "game_step_zoom_scale"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(224.dp)
            .testTag("game_zoomable_illustration")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
        ) {
            Image(
                painter = painterResource(id = stepPlan.backdropRes),
                contentDescription = "$title - $cueLabel görseli",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoomScale
                        scaleY = zoomScale
                        transformOrigin = TransformOrigin(stepPlan.focalX, stepPlan.focalY)
                    }
            )

            val stepPrefix = if (stepIndex >= 0) "Adım ${stepIndex + 1} • " else ""
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = "$stepPrefix$cueLabel",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            if (stepPlan.actionHint.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = stepPlan.actionHint,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
