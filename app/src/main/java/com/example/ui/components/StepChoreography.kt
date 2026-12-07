package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R
import com.example.domain.ActivityStepMotion

enum class StepActionAnimation {
    HEARTBEAT_CHEST_PLACE,
    BLANKET_DRAPE_WAVE,
    WHISPER_VOICE_WAVES,
    BW_CARD_HOLD_STEADY,
    BW_CARD_EYE_FOCUS,
    BW_CARD_SWEEP_LR,
    RED_POMPON_CENTER_HOLD,
    RED_POMPON_HALF_ARC,
    RED_POMPON_DEPTH_ZOOM,
    CHEST_TUMMY_LIFT,
    FACE_EYE_CONTACT,
    PALM_GRASP_TOUCH,
    WARM_HANDS_RUB,
    ARM_STROKE_GLIDE,
    TUMMY_CLOCKWISE_SPIRAL,
    FOOT_SOLE_TICKLE,
    BICYCLE_LEGS_PEDAL,
    RHYTHM_COUNT_BEATS,
    ROCKING_CRADLE_SWAY,
    SUNLIT_LEAF_SHADOW,
    BUTTERFLY_SHADOW_FLAP,
    RATTLE_SHAKE_RIPPLE,
    HEAD_TURN_TO_SOUND,
    FABRIC_WAVE_STROKE,
    BATH_WATER_SPLASH,
    PLAY_GYM_SWAT,
    HAND_MIDLINE_MEET,
    PEEKABOO_CURTAIN_LIFT,
    MIRROR_SPARKLE_WAVE,
    ROLLING_SIDE_ARC,
    CUSHION_CLIMB_HOPS,
    BALL_ROLL_BACK_FORTH,
    TOWER_STACK_BUILD,
    TOWER_TOPPLING_FUN,
    RING_PEG_SLIDE,
    BOX_DROP_AND_OPEN,
    BOOK_PAGE_FLIP,
    DRUM_SPOON_TAP,
    TISSUE_PULL_UP,
    CRUISE_STEP_ALONG,
    FINGER_PAINT_STROKES,
    TREASURE_BASKET_PICK
}

data class StepVisualPlan(
    @param:DrawableRes val backdropRes: Int,
    val action: StepActionAnimation,
    val variant: Int = 0,
    val focalX: Float = 0.5f,
    val focalY: Float = 0.5f,
    val zoomMin: Float = 1.0f,
    val zoomMax: Float = 1.12f,
    val actionHint: String = ""
)

private fun plan(
    @DrawableRes res: Int,
    action: StepActionAnimation,
    hint: String,
    variant: Int = 0,
    focalX: Float = 0.5f,
    focalY: Float = 0.5f
) = StepVisualPlan(
    backdropRes = res,
    action = action,
    variant = variant,
    focalX = focalX,
    focalY = focalY,
    zoomMin = 1.0f,
    zoomMax = 1.12f,
    actionHint = hint
)

private fun trio(
    s1: StepVisualPlan,
    s2: StepVisualPlan,
    s3: StepVisualPlan
): List<StepVisualPlan> = listOf(s1, s2, s3)

/**
 * 0-24 ay tüm 250 oyun (750 adım) için adım bazlı birebir kontrol edilmiş görsel ve canlandırma kataloğu.
 * Her oyundaki 3 adım birbirinden ayrı sahne/odak ve hareketli canlandırmaya sahiptir.
 */
object StepVisualCatalog {

    private val perGamePlans: Map<String, List<StepVisualPlan>> = mapOf(
        // ==================== 0. AY ====================
        "m0_g1" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Göğüs teması & kalp ritmi", 0, 0.48f, 0.52f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.BLANKET_DRAPE_WAVE, "Sırtı ince örtüyle ört", 0, 0.52f, 0.62f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "Sakin fısıltıyla konuş", 0, 0.45f, 0.36f)
        ),
        "m0_g2" to trio(
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.BW_CARD_HOLD_STEADY, "Kartı 20–25 cm sabit tut", 0, 0.34f, 0.66f),
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.BW_CARD_EYE_FOCUS, "Göz odaklanmasını bekle", 0, 0.52f, 0.42f),
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.BW_CARD_SWEEP_LR, "Sağa–sola yavaşça gezdir", 0, 0.45f, 0.55f)
        ),
        "m0_g3" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.CHEST_TUMMY_LIFT, "Göğsüne yüzüstü yerleştir", 0, 0.48f, 0.54f),
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.FACE_EYE_CONTACT, "Göz hizasından seslen", 0, 0.54f, 0.42f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.ROCKING_CRADLE_SWAY, "Kucakta kısa dinlen", 0, 0.45f, 0.46f)
        ),
        "m0_g4" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "20–25 cm yüz yüze bakış", 0, 0.48f, 0.38f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "Yavaş ve sakin ninni", 1, 0.44f, 0.34f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Nefes ve mimik tepkisi", 1, 0.54f, 0.48f)
        ),
        "m0_g5" to trio(
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.PALM_GRASP_TOUCH, "Avuç içine parmak dokunuşu", 0, 0.42f, 0.58f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.HAND_MIDLINE_MEET, "Parmakların kavraması", 1, 0.45f, 0.52f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.ARM_STROKE_GLIDE, "Sağ ve sol el değişimi", 0, 0.38f, 0.56f)
        ),
        "m0_g6" to trio(
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.WARM_HANDS_RUB, "Ellerini ısıt", 0, 0.58f, 0.48f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.ARM_STROKE_GLIDE, "Omuzdan bileğe sıvazla", 0, 0.42f, 0.62f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.TUMMY_CLOCKWISE_SPIRAL, "Göbek çevresi saat yönü", 0, 0.48f, 0.66f)
        ),
        "m0_g7" to trio(
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.FOOT_SOLE_TICKLE, "Topuktan parmağa dokunuş", 0, 0.56f, 0.56f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.BICYCLE_LEGS_PEDAL, "Yavaş bisiklet hareketi", 0, 0.54f, 0.62f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.RHYTHM_COUNT_BEATS, "Ritimli 'bir, iki' sayma", 0, 0.40f, 0.50f)
        ),
        "m0_g8" to trio(
            plan(R.drawable.img_step_red_pompon, StepActionAnimation.RED_POMPON_CENTER_HOLD, "25 cm orta hatta tut", 0, 0.50f, 0.48f),
            plan(R.drawable.img_step_red_pompon_arc, StepActionAnimation.RED_POMPON_HALF_ARC, "Sağa–sola yarım daire", 0, 0.46f, 0.48f),
            plan(R.drawable.img_step_red_pompon_depth, StepActionAnimation.RED_POMPON_DEPTH_ZOOM, "Yavaşça yaklaştır–uzaklaştır", 0, 0.52f, 0.52f)
        ),
        "m0_g9" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Baş ve kalça desteği", 0, 0.48f, 0.52f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.ROCKING_CRADLE_SWAY, "Sağa–sola sakin sarkaç", 0, 0.50f, 0.48f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "Yavaşlayıp nefesle dur", 1, 0.44f, 0.36f)
        ),
        "m0_g10" to trio(
            plan(R.drawable.img_game_sun_shadow, StepActionAnimation.SUNLIT_LEAF_SHADOW, "Duvarda yaprak gölgesi", 0, 0.56f, 0.44f),
            plan(R.drawable.img_game_sun_shadow, StepActionAnimation.BUTTERFLY_SHADOW_FLAP, "Kelebek kanat gölgesi", 0, 0.50f, 0.38f),
            plan(R.drawable.img_game_sun_shadow, StepActionAnimation.WHISPER_VOICE_WAVES, "Işık dansını anlat", 0, 0.40f, 0.68f)
        ),

        // ==================== 1. AY ====================
        "m1_g1" to trio(
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.CHEST_TUMMY_LIFT, "Önkol desteğiyle duruş", 0, 0.54f, 0.56f),
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.FACE_EYE_CONTACT, "Göz hizasında gülümse", 0, 0.48f, 0.42f),
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.RHYTHM_COUNT_BEATS, "3–5 dakika kısa takip", 1, 0.52f, 0.50f)
        ),
        "m1_g2" to trio(
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.BW_CARD_HOLD_STEADY, "Burun hizasında 25–30 cm", 1, 0.36f, 0.62f),
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.BW_CARD_SWEEP_LR, "Sağa yavaşça kaydırma", 1, 0.55f, 0.55f),
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.BW_CARD_EYE_FOCUS, "Orta hattan sola takip", 1, 0.36f, 0.55f)
        ),
        "m1_g3" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Sakin göz teması kur", 0, 0.48f, 0.38f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "Yavaşça mimik göster", 0, 0.44f, 0.35f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Tepkiyi neşeyle kutla", 1, 0.54f, 0.46f)
        ),
        "m1_g4" to trio(
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.PALM_GRASP_TOUCH, "Bileğe yumuşak tak", 0, 0.42f, 0.56f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.RATTLE_SHAKE_RIPPLE, "Kol sallanınca hafif ses", 0, 0.54f, 0.54f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.HEAD_TURN_TO_SOUND, "Sesin geldiği ele bakış", 0, 0.38f, 0.58f)
        ),
        "m1_g5" to trio(
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Müslin bezi avuca sür", 0, 0.38f, 0.55f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.FOOT_SOLE_TICKLE, "Kadifeyi ayak tabanına değdir", 1, 0.54f, 0.58f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.WHISPER_VOICE_WAVES, "Doku sözcükleriyle adlandır", 0, 0.52f, 0.50f)
        ),
        "m1_g6" to trio(
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.HEAD_TURN_TO_SOUND, "Yandan 30 cm hafif ses", 0, 0.56f, 0.52f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.RATTLE_SHAKE_RIPPLE, "Tıkırtıyla baş dönüşünü izle", 1, 0.42f, 0.58f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.FACE_EYE_CONTACT, "Bulunca gülümseyerek ödüllendir", 0, 0.48f, 0.45f)
        ),
        "m1_g7" to trio(
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.PALM_GRASP_TOUCH, "Bileklerden nazikçe tut", 1, 0.44f, 0.56f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.ARM_STROKE_GLIDE, "Kolları iki yana yavaş aç", 1, 0.48f, 0.54f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HAND_MIDLINE_MEET, "Göğüste çapraz kavuştur", 0, 0.48f, 0.52f)
        ),
        "m1_g8" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "Adını melodik ritimle söyle", 0, 0.45f, 0.36f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Fısıltı ve neşeli ton farkı", 1, 0.48f, 0.40f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Ünlü seslerine coşkuyla yanıt", 0, 0.54f, 0.48f)
        ),
        "m1_g9" to trio(
            plan(R.drawable.img_game_baby_rolling, StepActionAnimation.ROLLING_SIDE_ARC, "Sırt destekli güvenli yan yatış", 0, 0.50f, 0.56f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.HAND_MIDLINE_MEET, "İki eli önde buluştur", 0, 0.40f, 0.58f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.PALM_GRASP_TOUCH, "Ellerini bakarak keşfet", 0, 0.42f, 0.56f)
        ),
        "m1_g10" to trio(
            plan(R.drawable.img_game_bath_music, StepActionAnimation.FOOT_SOLE_TICKLE, "Ayak parmaklarını ılık suya değdir", 0, 0.62f, 0.68f),
            plan(R.drawable.img_game_bath_music, StepActionAnimation.BATH_WATER_SPLASH, "Süngerle ılık damlacık akıt", 0, 0.50f, 0.58f),
            plan(R.drawable.img_game_bath_music, StepActionAnimation.WHISPER_VOICE_WAVES, "Su şarkısıyla neşelendir", 0, 0.46f, 0.40f)
        ),

        // ==================== 2. AY ====================
        "m2_g1" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "25 cm mesafede göz teması", 0, 0.48f, 0.38f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "'Agu, oou' sesini geri söyle", 0, 0.45f, 0.36f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.RHYTHM_COUNT_BEATS, "Sıra sende sohbet ritmi", 0, 0.52f, 0.46f)
        ),
        "m2_g2" to trio(
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.BLANKET_DRAPE_WAVE, "Göğüs altına rulo havlu koy", 0, 0.52f, 0.58f),
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.CHEST_TUMMY_LIFT, "45° baş ve göğüs kaldır", 0, 0.50f, 0.44f),
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.BW_CARD_SWEEP_LR, "Sağa–sola çevirip etrafı izle", 0, 0.48f, 0.48f)
        ),
        "m2_g3" to trio(
            plan(R.drawable.img_game_play_gym, StepActionAnimation.PLAY_GYM_SWAT, "El mesafesine oyuncağı as", 0, 0.50f, 0.42f),
            plan(R.drawable.img_game_play_gym, StepActionAnimation.ROCKING_CRADLE_SWAY, "Dokunup sallanışını göster", 0, 0.46f, 0.40f),
            plan(R.drawable.img_game_play_gym, StepActionAnimation.DRUM_SPOON_TAP, "Vuruş anını alkışla kutla", 0, 0.52f, 0.56f)
        ),
        "m2_g4" to trio(
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.PLAY_GYM_SWAT, "Kurdeleyi göz üstünde tut", 1, 0.52f, 0.44f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Hafif üfleyip dalgalandır", 1, 0.48f, 0.48f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.FOOT_SOLE_TICKLE, "Sağa–sola yürütüp ayağa değdir", 0, 0.52f, 0.60f)
        ),
        "m2_g5" to trio(
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.MIRROR_SPARKLE_WAVE, "Kırılmaz aynaya birlikte bak", 0, 0.34f, 0.44f),
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.FACE_EYE_CONTACT, "'Kim varmış burada?' gülüşü", 0, 0.56f, 0.42f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Yanağına sevgi öpücüğü", 0, 0.48f, 0.44f)
        ),
        "m2_g6" to trio(
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.PALM_GRASP_TOUCH, "İki avucunu nazikçe aç", 0, 0.42f, 0.56f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.HAND_MIDLINE_MEET, "Tekerlemeyle elleri buluştur", 0, 0.46f, 0.54f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.RHYTHM_COUNT_BEATS, "Yavaş ve neşeli tempo farkı", 0, 0.52f, 0.48f)
        ),
        "m2_g7" to trio(
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.FOOT_SOLE_TICKLE, "Renkli desenli çorap giydir", 0, 0.54f, 0.54f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.BICYCLE_LEGS_PEDAL, "Dizleri büküp ayakları göster", 0, 0.52f, 0.58f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.HAND_MIDLINE_MEET, "İki ayak tabanıyla alkış yap", 1, 0.55f, 0.56f)
        ),
        "m2_g8" to trio(
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Yumuşak müslini tabana sür", 0, 0.44f, 0.54f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.FOOT_SOLE_TICKLE, "Silikon dokuyu parmaklara gezdir", 1, 0.54f, 0.56f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.BICYCLE_LEGS_PEDAL, "Parmak kıvırma refleksini izle", 1, 0.50f, 0.60f)
        ),
        "m2_g9" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Omza yaslayıp dik tut", 0, 0.46f, 0.42f),
            plan(R.drawable.img_game_sun_shadow, StepActionAnimation.SUNLIT_LEAF_SHADOW, "Lamba, perde, bitkiyi tanıt", 0, 0.54f, 0.46f),
            plan(R.drawable.img_game_sun_shadow, StepActionAnimation.FABRIC_WAVE_STROKE, "Güvenli yaprak/perdeye dokun", 0, 0.64f, 0.48f)
        ),
        "m2_g10" to trio(
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.PALM_GRASP_TOUCH, "Her parmağı tek tek tut", 0, 0.42f, 0.56f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.RHYTHM_COUNT_BEATS, "Başparmaktan serçeye say", 0, 0.48f, 0.52f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.ARM_STROKE_GLIDE, "Avuç içi gıdıklama finali", 1, 0.45f, 0.58f)
        ),

        // ==================== 3. AY ====================
        "m3_g1" to trio(
            plan(R.drawable.img_game_play_gym, StepActionAnimation.BLANKET_DRAPE_WAVE, "Düz matta sırtüstü rahatlık", 0, 0.50f, 0.62f),
            plan(R.drawable.img_game_play_gym, StepActionAnimation.PLAY_GYM_SWAT, "Bez halkayı ortaya indir", 0, 0.50f, 0.44f),
            plan(R.drawable.img_game_play_gym, StepActionAnimation.HAND_MIDLINE_MEET, "İki elle orta hatta kavra", 0, 0.48f, 0.52f)
        ),
        "m3_g2" to trio(
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.PALM_GRASP_TOUCH, "Hafif çıngırağı avuca koy", 0, 0.56f, 0.58f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.RATTLE_SHAKE_RIPPLE, "Birlikte hafifçe salla", 0, 0.54f, 0.54f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.HEAD_TURN_TO_SOUND, "Kendi sallayıp ses çıkarsın", 0, 0.40f, 0.56f)
        ),
        "m3_g3" to trio(
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.MIRROR_SPARKLE_WAVE, "Aynayı 25 cm öne yerleştir", 0, 0.34f, 0.46f),
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.CHEST_TUMMY_LIFT, "Görmek için baş-göğsü kaldır", 0, 0.52f, 0.48f),
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.FACE_EYE_CONTACT, "Aynadaki gülümsemeyle konuş", 0, 0.58f, 0.42f)
        ),
        "m3_g4" to trio(
            plan(R.drawable.img_game_baby_rolling, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Yan tarafa parlak oyuncak koy", 0, 0.72f, 0.66f),
            plan(R.drawable.img_game_baby_rolling, StepActionAnimation.ROLLING_SIDE_ARC, "Bacak büküp kalçadan çevir", 0, 0.48f, 0.62f),
            plan(R.drawable.img_game_baby_rolling, StepActionAnimation.BICYCLE_LEGS_PEDAL, "İki yöne dönüşü kutla", 0, 0.52f, 0.54f)
        ),
        "m3_g5" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "Yavaş ve kalın sesle merhaba", 0, 0.44f, 0.36f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.BUTTERFLY_SHADOW_FLAP, "İnce neşeli kuş sesi çıkar", 0, 0.48f, 0.38f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Kıkırdama tepkisine katıl", 0, 0.52f, 0.44f)
        ),
        "m3_g6" to trio(
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.MIRROR_SPARKLE_WAVE, "Elini sallayarak dikkat çek", 0, 0.44f, 0.42f),
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.BLANKET_DRAPE_WAVE, "Elini ince mendille ört", 0, 0.48f, 0.54f),
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "'Ce-ee!' diyerek mendili aç", 0, 0.52f, 0.48f)
        ),
        "m3_g7" to trio(
            plan(R.drawable.img_game_play_gym, StepActionAnimation.PLAY_GYM_SWAT, "Göğüs hizasına yüksekliği ayarla", 1, 0.50f, 0.44f),
            plan(R.drawable.img_game_play_gym, StepActionAnimation.RATTLE_SHAKE_RIPPLE, "Dokunup ses çıkarmasını göster", 0, 0.58f, 0.42f),
            plan(R.drawable.img_game_play_gym, StepActionAnimation.HAND_MIDLINE_MEET, "Sağ ve sol kolla uzansın", 1, 0.48f, 0.52f)
        ),
        "m3_g8" to trio(
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Kontrastlı bez sayfayı aç", 0, 0.56f, 0.62f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Sayfayı sıkıp hışırtıyı dinlet", 0, 0.42f, 0.56f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.PALM_GRASP_TOUCH, "Bebeğin sıkıp ses çıkarması", 0, 0.54f, 0.58f)
        ),
        "m3_g9" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Sırtını göğsüne yasla", 0, 0.46f, 0.50f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.PLAY_GYM_SWAT, "Önüne renkli halka yaklaştır", 0, 0.55f, 0.52f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.ROCKING_CRADLE_SWAY, "Sola–sağa hafifçe esne", 0, 0.48f, 0.46f)
        ),
        "m3_g10" to trio(
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.MIRROR_SPARKLE_WAVE, "Aynada gülümseyen mutlu yüz", 0, 0.34f, 0.44f),
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.FACE_EYE_CONTACT, "Şaşkın 'Ooo!' yüz ifadesi", 0, 0.58f, 0.42f),
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.PALM_GRASP_TOUCH, "Burnuna dokunup 'Bip!' de", 0, 0.54f, 0.46f)
        ),

        // ==================== 4. AY ====================
        "m4_g1" to trio(
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.BLANKET_DRAPE_WAVE, "Mat üzerine yüzüstü yerleştir", 0, 0.52f, 0.58f),
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.BW_CARD_HOLD_STEADY, "Oyuncağı göz üstüne kaldır", 0, 0.38f, 0.54f),
            plan(R.drawable.img_game_tummy_cards, StepActionAnimation.CHEST_TUMMY_LIFT, "Ellere basıp göğsü kaldır", 0, 0.54f, 0.48f)
        ),
        "m4_g2" to trio(
            plan(R.drawable.img_game_baby_rolling, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Yan mesafeye hedef oyuncak koy", 0, 0.72f, 0.66f),
            plan(R.drawable.img_game_baby_rolling, StepActionAnimation.ROLLING_SIDE_ARC, "Omuz ve bacak sırayla dönsün", 0, 0.46f, 0.60f),
            plan(R.drawable.img_game_baby_rolling, StepActionAnimation.CHEST_TUMMY_LIFT, "Kolu çıkarıp yüzüstünü kutla", 0, 0.54f, 0.52f)
        ),
        "m4_g3" to trio(
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.HAND_MIDLINE_MEET, "Halkayı iki elin ortasına tut", 0, 0.50f, 0.54f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.PALM_GRASP_TOUCH, "Çift elle kavrayıp göğse çek", 0, 0.62f, 0.64f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.RING_PEG_SLIDE, "Hafif çekmece oyunu yap", 0, 0.66f, 0.66f)
        ),
        "m4_g4" to trio(
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.MIRROR_SPARKLE_WAVE, "Aynaya yan yana otur", 0, 0.34f, 0.46f),
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.FACE_EYE_CONTACT, "Yansımaya el sallayıp seslen", 0, 0.56f, 0.42f),
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.TUMMY_CLOCKWISE_SPIRAL, "Karnı gıdıklayıp kahkaha at", 0, 0.54f, 0.58f)
        ),
        "m4_g5" to trio(
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.BLANKET_DRAPE_WAVE, "Yüzünün önüne ince örtü tut", 0, 0.40f, 0.36f),
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.HEAD_TURN_TO_SOUND, "'Nerdeymişim ben?' diye sor", 0, 0.46f, 0.40f),
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "Örtüyü açıp 'Ce-ee!' gülüş", 0, 0.60f, 0.52f)
        ),
        "m4_g6" to trio(
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.PALM_GRASP_TOUCH, "Duyu topunu avuçta yuvarla", 0, 0.42f, 0.58f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.ARM_STROKE_GLIDE, "Sırt ve bacakta hafif yuvarla", 0, 0.46f, 0.62f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "İki eliyle sıkmaya çalışsın", 0, 0.46f, 0.50f)
        ),
        "m4_g7" to trio(
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Kucakta renkli sayfayı aç", 0, 0.56f, 0.62f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.WHISPER_VOICE_WAVES, "Hayvan resmini gösterip seslen", 0, 0.52f, 0.56f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.FABRIC_WAVE_STROKE, "Eliyle bez sayfayı hışırdat", 0, 0.60f, 0.64f)
        ),
        "m4_g8" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Koltukaltından gövdeyi destekle", 0, 0.48f, 0.50f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.BICYCLE_LEGS_PEDAL, "Dizinde ayak tabanıyla yaylan", 0, 0.50f, 0.60f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.ROCKING_CRADLE_SWAY, "Tekerleme bitince kucakla öp", 0, 0.46f, 0.42f)
        ),
        "m4_g9" to trio(
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Ilık ve oda sıcaklığı kaşık", 0, 0.30f, 0.54f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.ARM_STROKE_GLIDE, "Önce ele, sonra yanağa dokundur", 0, 0.52f, 0.44f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'Ilık – serin' yüz tepkisini izle", 0, 0.48f, 0.38f)
        ),
        "m4_g10" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "Yavaşça 'Aaa... Ouu...' uzat", 0, 0.44f, 0.36f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Bebeğin dudak taklidini izle", 0, 0.54f, 0.42f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEAD_TURN_TO_SOUND, "Çıkardığı sesle melodik düet", 0, 0.48f, 0.40f)
        ),

        // ==================== 5. AY ====================
        "m5_g1" to trio(
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.BICYCLE_LEGS_PEDAL, "Ayakları yukarı kaldırmaya yardım", 0, 0.52f, 0.56f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.FOOT_SOLE_TICKLE, "Elleri ayak parmaklarına yönlendir", 0, 0.48f, 0.54f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.RHYTHM_COUNT_BEATS, "'Nerede minik ayaklar?' şarkısı", 0, 0.40f, 0.46f)
        ),
        "m5_g2" to trio(
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.PALM_GRASP_TOUCH, "Sağ eline halkayı ver", 0, 0.42f, 0.56f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.HAND_MIDLINE_MEET, "Diğer eline ikinci nesne sun", 0, 0.50f, 0.54f),
            plan(R.drawable.img_game_newborn_rattle, StepActionAnimation.DRUM_SPOON_TAP, "El değiştirince alkışla kutla", 0, 0.48f, 0.44f)
        ),
        "m5_g3" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.BLANKET_DRAPE_WAVE, "Yastıkla çevrili dik oturt", 0, 0.44f, 0.50f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Ulaşım mesafesine blokları diz", 0, 0.72f, 0.66f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.HAND_MIDLINE_MEET, "Öne uzanıp bloğu alsın", 0, 0.54f, 0.56f)
        ),
        "m5_g4" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Net şekilde 'ba-ba-ba' göster", 0, 0.46f, 0.36f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEAD_TURN_TO_SOUND, "5–10 sn ses çıkarmasını bekle", 0, 0.54f, 0.42f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "'Ma-ma / De-de' neşeli tekrar", 0, 0.48f, 0.40f)
        ),
        "m5_g5" to trio(
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Matın üstünde oyuncağı göster", 0, 0.62f, 0.66f),
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.BLANKET_DRAPE_WAVE, "Ucu dışarıda kalacak şekilde ört", 0, 0.52f, 0.58f),
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "Örtüyü çekip oyuncağı bulsun", 0, 0.60f, 0.54f)
        ),
        "m5_g6" to trio(
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.BOX_DROP_AND_OPEN, "Renkli kumaş uçlarını çıkar", 0, 0.50f, 0.52f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.TISSUE_PULL_UP, "Ucundan çekip uzayışını göster", 0, 0.52f, 0.46f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Renkli fularları tek tek çeksin", 0, 0.48f, 0.56f)
        ),
        "m5_g7" to trio(
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.MIRROR_SPARKLE_WAVE, "Aynaya bakıp 'Merhaba!' salla", 0, 0.32f, 0.44f),
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.ARM_STROKE_GLIDE, "Bebeğin elini nazikçe salla", 0, 0.56f, 0.46f),
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.DRUM_SPOON_TAP, "Kendi el sallayınca alkışla", 0, 0.58f, 0.52f)
        ),
        "m5_g8" to trio(
            plan(R.drawable.img_game_bath_music, StepActionAnimation.BATH_WATER_SPLASH, "Yüzen ördeği suya bırak", 0, 0.74f, 0.70f),
            plan(R.drawable.img_game_bath_music, StepActionAnimation.ROCKING_CRADLE_SWAY, "Hafif dalgayla ördeği yüzdür", 0, 0.62f, 0.72f),
            plan(R.drawable.img_game_bath_music, StepActionAnimation.HAND_MIDLINE_MEET, "Uzanıp ördeği yakalasın", 0, 0.54f, 0.56f)
        ),
        "m5_g9" to trio(
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.PALM_GRASP_TOUCH, "Önce kuru süngeri sıkıp tanısın", 0, 0.50f, 0.56f),
            plan(R.drawable.img_game_bath_music, StepActionAnimation.BATH_WATER_SPLASH, "Ilık sulu süngeri sıkıp damlat", 0, 0.50f, 0.62f),
            plan(R.drawable.img_game_bath_music, StepActionAnimation.FOOT_SOLE_TICKLE, "Bacaklarına ılık yağmur damlat", 0, 0.58f, 0.68f)
        ),
        "m5_g10" to trio(
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.BICYCLE_LEGS_PEDAL, "Ayak bileklerini nazikçe kavra", 0, 0.54f, 0.56f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.RHYTHM_COUNT_BEATS, "Şarkıyla dizleri büküp aç", 0, 0.50f, 0.60f),
            plan(R.drawable.img_step_massage_bicycle, StepActionAnimation.FOOT_SOLE_TICKLE, "Ayak tabanını matla tanıştır", 0, 0.48f, 0.64f)
        ),

        // ==================== 6. AY ====================
        "m6_g1" to trio(
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Hazine sepetini kucağına koy", 0, 0.50f, 0.56f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.PALM_GRASP_TOUCH, "Eşya seçip evirip çevirsin", 0, 0.34f, 0.52f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.WHISPER_VOICE_WAVES, "'Tahta kaşık sert' diye anlat", 0, 0.66f, 0.58f)
        ),
        "m6_g2" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.RATTLE_SHAKE_RIPPLE, "Kapalı kutuyu sallayıp ses çıkar", 0, 0.78f, 0.66f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Kapağı aralayıp açmasını sağla", 0, 0.76f, 0.64f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TISSUE_PULL_UP, "İçindeki bloğu çıkarıp koy", 0, 0.72f, 0.68f)
        ),
        "m6_g3" to trio(
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.MIRROR_SPARKLE_WAVE, "Ayna karşısına yan yana otur", 0, 0.34f, 0.44f),
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.BLANKET_DRAPE_WAVE, "Yüzünü şeffaf müslinle ört", 0, 0.56f, 0.46f),
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "'Ce-ee!' çekip aynada buluş", 0, 0.46f, 0.44f)
        ),
        "m6_g4" to trio(
            plan(R.drawable.img_game_baby_rolling, StepActionAnimation.BALL_ROLL_BACK_FORTH, "45° sağına sevdiği oyuncağı koy", 0, 0.74f, 0.64f),
            plan(R.drawable.img_game_baby_rolling, StepActionAnimation.ROLLING_SIDE_ARC, "Kollarıyla itip yana dönsün", 0, 0.50f, 0.58f),
            plan(R.drawable.img_game_baby_rolling, StepActionAnimation.TUMMY_CLOCKWISE_SPIRAL, "İki yöne pivot dönüş tekrarı", 0, 0.52f, 0.56f)
        ),
        "m6_g5" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "İki eline birer hafif küp ver", 0, 0.76f, 0.72f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.HAND_MIDLINE_MEET, "Küpleri vurup 'Tık tık!' göster", 0, 0.54f, 0.54f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.DRUM_SPOON_TAP, "İki küpü orta hatta vuruşu alkışla", 0, 0.62f, 0.58f)
        ),
        "m6_g6" to trio(
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Tepsi veya mat üstüne oyuncak koy", 0, 0.46f, 0.50f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.BOX_DROP_AND_OPEN, "Aşağı bırakıp düşüşünü izlesin", 0, 0.42f, 0.66f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "'Aşağı gitti!' deyip geri ver", 0, 0.50f, 0.48f)
        ),
        "m6_g7" to trio(
            plan(R.drawable.img_game_kitchen_drum, StepActionAnimation.TREASURE_BASKET_PICK, "Güvenli silikon kaşığı eline ver", 0, 0.62f, 0.58f),
            plan(R.drawable.img_game_kitchen_drum, StepActionAnimation.FACE_EYE_CONTACT, "'Ham!' diyerek ağza götür", 0, 0.50f, 0.40f),
            plan(R.drawable.img_game_kitchen_drum, StepActionAnimation.DRUM_SPOON_TAP, "Kase kenarına kaşıkla vur", 0, 0.60f, 0.68f)
        ),
        "m6_g8" to trio(
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Büyük hayvan kartı/sayfası aç", 0, 0.56f, 0.62f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.WHISPER_VOICE_WAVES, "'Miyav / Möö!' neşeli ses taklidi", 0, 0.52f, 0.52f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.FACE_EYE_CONTACT, "Bebeğin sesine gülümseyerek katıl", 0, 0.42f, 0.44f)
        ),
        "m6_g9" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Parmak kuklayla selam ver", 0, 0.48f, 0.40f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.CUSHION_CLIMB_HOPS, "Omuz-dize zıp zıp yaklaştır", 0, 0.50f, 0.54f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.PALM_GRASP_TOUCH, "Uzanıp kuklaya dokunsun", 0, 0.52f, 0.52f)
        ),
        "m6_g10" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Göğsünün yanından sıkıca tut", 0, 0.48f, 0.52f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.FOOT_SOLE_TICKLE, "Çıplak ayak tabanını mata değdir", 0, 0.44f, 0.64f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.BICYCLE_LEGS_PEDAL, "Kısa şarkıyla esneyip oturt", 0, 0.40f, 0.56f)
        ),

        // ==================== 7. AY ====================
        "m7_g1" to trio(
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.FACE_EYE_CONTACT, "Karşılıklı dengeli otur", 0, 0.46f, 0.46f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Topu bacak arasına yuvarla", 0, 0.48f, 0.56f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Vurup geri göndermesini kutla", 0, 0.52f, 0.50f)
        ),
        "m7_g2" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Oyuncağı bardağın altına sakla", 0, 0.64f, 0.62f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.WHISPER_VOICE_WAVES, "Bardağa vurup 'Nerde?' diye sor", 0, 0.62f, 0.56f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "Bardağı kaldırıp sürprizi bul", 0, 0.64f, 0.58f)
        ),
        "m7_g3" to trio(
            plan(R.drawable.img_game_baby_rolling, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Elin 10–15 cm ötesine koy", 0, 0.76f, 0.66f),
            plan(R.drawable.img_game_baby_rolling, StepActionAnimation.FOOT_SOLE_TICKLE, "Ayak tabanına destekle itiş", 0, 0.28f, 0.64f),
            plan(R.drawable.img_game_baby_rolling, StepActionAnimation.ROLLING_SIDE_ARC, "İlerleyip alınca bol bol öv", 0, 0.58f, 0.56f)
        ),
        "m7_g4" to trio(
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.PALM_GRASP_TOUCH, "Açık avuçla 'Bana ver' de", 0, 0.52f, 0.50f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Bırakınca 'Teşekkür ederim!' de", 0, 0.48f, 0.50f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.FACE_EYE_CONTACT, "'Şimdi senin sıran!' geri sun", 0, 0.42f, 0.46f)
        ),
        "m7_g5" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Halkayı kaseye 'Hop, içine!' at", 0, 0.44f, 0.66f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "Eline halka verip ağza tut", 0, 0.42f, 0.56f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TISSUE_PULL_UP, "Kaseyi çevirip boşalt–doldur", 0, 0.54f, 0.64f)
        ),
        "m7_g6" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HAND_MIDLINE_MEET, "Dizde yüz yüze ellerini tut", 0, 0.48f, 0.50f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.ROCKING_CRADLE_SWAY, "Öne-arkaya kayıkçı ritmi", 0, 0.48f, 0.46f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.DRUM_SPOON_TAP, "'Alkış alkış!' elleri buluştur", 0, 0.50f, 0.52f)
        ),
        "m7_g7" to trio(
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Dokulu karton kitabı aç", 0, 0.56f, 0.62f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.FABRIC_WAVE_STROKE, "Koyun yününe parmak uçlarıyla dokun", 0, 0.62f, 0.64f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.WHISPER_VOICE_WAVES, "'Koyun: mee, yumuşacık!' söyle", 0, 0.48f, 0.46f)
        ),
        "m7_g8" to trio(
            plan(R.drawable.img_game_bath_music, StepActionAnimation.BATH_WATER_SPLASH, "Süzgeçten ılık su yağmuru akıt", 0, 0.54f, 0.58f),
            plan(R.drawable.img_game_bath_music, StepActionAnimation.PALM_GRASP_TOUCH, "Akan damlaları avucunda tutsun", 0, 0.52f, 0.52f),
            plan(R.drawable.img_game_bath_music, StepActionAnimation.ROCKING_CRADLE_SWAY, "Maşrapayı iki elle döküp izle", 0, 0.46f, 0.64f)
        ),
        "m7_g9" to trio(
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Şarkıyla elleri ritmik salla", 0, 0.48f, 0.52f),
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.FACE_EYE_CONTACT, "Ani sessizlikte gülüp 'Dur!'", 0, 0.50f, 0.42f),
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.RATTLE_SHAKE_RIPPLE, "Kıpırdanınca coşkuyla devam", 0, 0.42f, 0.48f)
        ),
        "m7_g10" to trio(
            plan(R.drawable.img_game_cushion_climb, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Yan tarafa sevdiği oyuncağı koy", 0, 0.28f, 0.66f),
            plan(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Tek elle mindere basıp uzansın", 0, 0.48f, 0.56f),
            plan(R.drawable.img_game_cushion_climb, StepActionAnimation.ROLLING_SIDE_ARC, "Oyuncağı alıp geri doğrulsun", 0, 0.54f, 0.48f)
        ),

        // ==================== 8. AY ====================
        "m8_g1" to trio(
            plan(R.drawable.img_game_cushion_climb, StepActionAnimation.TOWER_STACK_BUILD, "Minderleri basamaklı diz", 0, 0.58f, 0.68f),
            plan(R.drawable.img_game_cushion_climb, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Peluş oyuncağı uçta hedef yap", 0, 0.26f, 0.68f),
            plan(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Minder üstünden tırmanıp emekle", 0, 0.52f, 0.54f)
        ),
        "m8_g2" to trio(
            plan(R.drawable.img_step_first_steps, StepActionAnimation.CHEST_TUMMY_LIFT, "Puf/kanepe üstüne oyuncak koy", 0, 0.24f, 0.48f),
            plan(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Tutunup diz üstü yükselsin", 0, 0.34f, 0.56f),
            plan(R.drawable.img_step_first_steps, StepActionAnimation.RHYTHM_COUNT_BEATS, "Yukarıda dengede kalmayı kutla", 0, 0.44f, 0.52f)
        ),
        "m8_g3" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TREASURE_BASKET_PICK, "Tepsiye büyük parçaları aralıkla diz", 0, 0.72f, 0.68f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.PALM_GRASP_TOUCH, "Parmak ucuyla cımbız tutuşu", 0, 0.52f, 0.54f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Aldığı parçayı yan kaseye bırak", 0, 0.64f, 0.60f)
        ),
        "m8_g4" to trio(
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Duyu şişesini halıda yuvarla", 0, 0.50f, 0.68f),
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.RATTLE_SHAKE_RIPPLE, "İki elle kaldırıp salla–izle", 0, 0.42f, 0.50f),
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.ROCKING_CRADLE_SWAY, "Ters çevirip boncuk süzülüşünü izle", 0, 0.56f, 0.54f)
        ),
        "m8_g5" to trio(
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "'Bay-bay ayıcık!' el salla", 0, 0.40f, 0.42f),
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.MIRROR_SPARKLE_WAVE, "Bebeğin el sallamasını bekle", 0, 0.68f, 0.56f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Dönünce 'Merhaba!' kucaklaş", 0, 0.48f, 0.46f)
        ),
        "m8_g6" to trio(
            plan(R.drawable.img_game_kitchen_drum, StepActionAnimation.TREASURE_BASKET_PICK, "Ters kase & tahta kaşık hazırla", 0, 0.62f, 0.68f),
            plan(R.drawable.img_game_kitchen_drum, StepActionAnimation.DRUM_SPOON_TAP, "Yavaş ve hızlı tempoda vur", 0, 0.60f, 0.60f),
            plan(R.drawable.img_game_kitchen_drum, StepActionAnimation.PALM_GRASP_TOUCH, "Avuç içiyle dokunup farklı ses duy", 0, 0.48f, 0.54f)
        ),
        "m8_g7" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Yumuşak topu gösterip kutuyu işaretle", 0, 0.76f, 0.62f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "'Pıt!' sesiyle kutuya bırak", 0, 0.78f, 0.66f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TISSUE_PULL_UP, "İçinden çıkarıp tekrar atsın", 0, 0.70f, 0.64f)
        ),
        "m8_g8" to trio(
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.FACE_EYE_CONTACT, "Bacakları açıp top yolu kur", 0, 0.46f, 0.52f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "'Geliyor!' diyerek yuvarla", 0, 0.48f, 0.54f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Elleriyle itip geri göndersin", 0, 0.40f, 0.50f)
        ),
        "m8_g9" to trio(
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "3 büyük oyuncağı keseye koy", 0, 0.50f, 0.56f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.PALM_GRASP_TOUCH, "Elini sokup görmeden seçsin", 0, 0.44f, 0.54f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.TISSUE_PULL_UP, "Çıkarınca adını ve işini söyle", 0, 0.56f, 0.52f)
        ),
        "m8_g10" to trio(
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.TREASURE_BASKET_PICK, "Ayıcık ve topu aralıkla koy", 0, 0.48f, 0.56f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.HEAD_TURN_TO_SOUND, "'Top nerede?' diye sor", 0, 0.40f, 0.46f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.FACE_EYE_CONTACT, "Bakıp dokununca 'Evet, top!'", 0, 0.48f, 0.48f)
        ),

        // ==================== 9. AY ====================
        "m9_g1" to trio(
            plan(R.drawable.img_game_cushion_climb, StepActionAnimation.BLANKET_DRAPE_WAVE, "Sandalyeler arası güvenli tünel kur", 0, 0.50f, 0.48f),
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "Karşı uçtan 'Ce-ee! Gel!' çağır", 0, 0.42f, 0.46f),
            plan(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Emekleyip geçince kucakla", 0, 0.52f, 0.54f)
        ),
        "m9_g2" to trio(
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Kalın karton kitabı kucakta aç", 0, 0.56f, 0.62f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.WHISPER_VOICE_WAVES, "'Kedi: miyav!' hayvan sesi yap", 0, 0.54f, 0.58f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.PALM_GRASP_TOUCH, "'Kedi nerede?' parmakla göstersin", 0, 0.58f, 0.64f)
        ),
        "m9_g3" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Halka kulesini otururken önüne koy", 0, 0.32f, 0.64f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "Üst halkayı yukarı çekip çıkar", 0, 0.34f, 0.56f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.RHYTHM_COUNT_BEATS, "Çıkan her halkanın rengini say", 0, 0.44f, 0.60f)
        ),
        "m9_g4" to trio(
            plan(R.drawable.img_step_first_steps, StepActionAnimation.CUSHION_CLIMB_HOPS, "Kanepe minderine oyuncak koy", 0, 0.28f, 0.46f),
            plan(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Kenara tutunup ayağa kalksın", 0, 0.34f, 0.56f),
            plan(R.drawable.img_step_first_steps, StepActionAnimation.ROLLING_SIDE_ARC, "Diz büküp yavaşça yumuşak otursun", 0, 0.36f, 0.66f)
        ),
        "m9_g5" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'Alo, kim arıyor?' kulağa tut", 0, 0.46f, 0.36f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HAND_MIDLINE_MEET, "'Sana soruyor!' bebeğe uzat", 0, 0.52f, 0.50f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "Hecelerine telefon sohbetiyle yanıt", 0, 0.54f, 0.42f)
        ),
        "m9_g6" to trio(
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Çorap ve toplarla dolu sepet koy", 0, 0.50f, 0.58f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.TISSUE_PULL_UP, "Eşyaları keyifle çıkarıp boşaltsın", 0, 0.46f, 0.48f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.BOX_DROP_AND_OPEN, "'Yuvaya koyalım!' birlikte doldur", 0, 0.54f, 0.56f)
        ),
        "m9_g7" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.HAND_MIDLINE_MEET, "Boş kulplu bardağı iki elle tutsun", 0, 0.54f, 0.54f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.CHEST_TUMMY_LIFT, "Yavaşça kaldırıp dudaklara yaklaştır", 0, 0.50f, 0.44f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Dik şekilde yere/tepsiye bırak", 0, 0.64f, 0.64f)
        ),
        "m9_g8" to trio(
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.ROCKING_CRADLE_SWAY, "Müzikle omuz ve başı sallayın", 0, 0.52f, 0.46f),
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Nakaratta alkış çırpıp gülümse", 0, 0.56f, 0.62f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Şarkı bitince kollarını açıp sarıl", 0, 0.48f, 0.48f)
        ),
        "m9_g9" to trio(
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Renkli büyük keçeleri bez panoya koy", 0, 0.44f, 0.52f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.TISSUE_PULL_UP, "Köşeden kaldırıp çekip söksün", 0, 0.54f, 0.50f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.RHYTHM_COUNT_BEATS, "Elindeki her büyük parçanın rengi", 0, 0.62f, 0.60f)
        ),
        "m9_g10" to trio(
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.BLANKET_DRAPE_WAVE, "Perde/kapı kenarından gizlen", 0, 0.36f, 0.40f),
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.HEAD_TURN_TO_SOUND, "'Beni bulabilecek mi?' seslen", 0, 0.52f, 0.44f),
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "Başka yandan çıkıp 'Ce-ee!'", 0, 0.64f, 0.54f)
        ),

        // ==================== 10. AY ====================
        "m10_g1" to trio(
            plan(R.drawable.img_step_first_steps, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Oyuncağı 2 adım yana koy", 0, 0.24f, 0.48f),
            plan(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Kanepeye tutunarak yan adım at", 0, 0.34f, 0.60f),
            plan(R.drawable.img_step_first_steps, StepActionAnimation.DRUM_SPOON_TAP, "Ulaşınca coşkuyla alkışla", 0, 0.68f, 0.48f)
        ),
        "m10_g2" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "2 büyük küpü üst üste kur", 0, 0.64f, 0.58f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "Üçüncü küpü üstüne koymayı dene", 0, 0.64f, 0.50f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_TOPPLING_FUN, "'Pat, yıkıldı!' gülüşüp devir", 0, 0.66f, 0.62f)
        ),
        "m10_g3" to trio(
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Saat, top, pencereyi parmakla göster", 0, 0.56f, 0.60f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.HEAD_TURN_TO_SOUND, "Yanına gidip kısa cümleyle anlat", 0, 0.44f, 0.44f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.WHISPER_VOICE_WAVES, "Gösterdiği her şeyin adını söyle", 0, 0.48f, 0.48f)
        ),
        "m10_g4" to trio(
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Kavanozu tut, büyük topu ver", 0, 0.60f, 0.58f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Ağızdan içeri parmakları açıp bırak", 0, 0.76f, 0.64f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.RHYTHM_COUNT_BEATS, "'1, 2, 3 top oldu!' sayıp boşalt", 0, 0.50f, 0.56f)
        ),
        "m10_g5" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'Başımız nerede?' başına dokun", 0, 0.54f, 0.40f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.PALM_GRASP_TOUCH, "Burun ve dizini sırayla göster", 0, 0.48f, 0.48f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.DRUM_SPOON_TAP, "Neşeli vücut şarkısıyla tekrarla", 0, 0.46f, 0.52f)
        ),
        "m10_g6" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "3 kaseyi iç içe koyup sun", 0, 0.64f, 0.64f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TISSUE_PULL_UP, "Üstteki küçük kaseyi çekip çıkar", 0, 0.64f, 0.52f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "Üçünü yan yana dizip kıyasla", 0, 0.48f, 0.68f)
        ),
        "m10_g7" to trio(
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.MIRROR_SPARKLE_WAVE, "Ayna karşısında 'Gözler nerede?'", 0, 0.34f, 0.44f),
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.FACE_EYE_CONTACT, "Burnuna dokunup aynadan izlet", 0, 0.56f, 0.42f),
            plan(R.drawable.img_game_mirror_cups, StepActionAnimation.PALM_GRASP_TOUCH, "Elini burnuna ve aynaya dokundur", 0, 0.48f, 0.46f)
        ),
        "m10_g8" to trio(
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Müzik çalarken alkışla sallan", 0, 0.54f, 0.58f),
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.FACE_EYE_CONTACT, "Müziği durdurup eller havada 'Duuur!'", 0, 0.50f, 0.42f),
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.RATTLE_SHAKE_RIPPLE, "Kısa sessizlik sonrası yeniden başlat", 0, 0.42f, 0.46f)
        ),
        "m10_g9" to trio(
            plan(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Geniş yastıktan eğimli rampa kur", 0, 0.56f, 0.62f),
            plan(R.drawable.img_game_cushion_climb, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Topu tepeden aşağı 'Vızz!' bırak", 0, 0.30f, 0.72f),
            plan(R.drawable.img_game_cushion_climb, StepActionAnimation.ROLLING_SIDE_ARC, "Tekrar tepeden bırakıp izlesin", 0, 0.46f, 0.58f)
        ),
        "m10_g10" to trio(
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Temiz renkli çorap sepeti koy", 0, 0.50f, 0.56f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "'Bunun eşi nerede?' çorap seç", 0, 0.42f, 0.52f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.BOX_DROP_AND_OPEN, "'Toplayalım!' sepete geri koy", 0, 0.56f, 0.58f)
        ),

        // ==================== 11. AY ====================
        "m11_g1" to trio(
            plan(R.drawable.img_step_first_steps, StepActionAnimation.HAND_MIDLINE_MEET, "Göğüs hizasında ellerden destekle", 0, 0.48f, 0.50f),
            plan(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "'Bir, iki, üç!' yavaş adımlar", 0, 0.36f, 0.64f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Mola verip güvenle oturt ve sarıl", 0, 0.48f, 0.48f)
        ),
        "m11_g2" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TREASURE_BASKET_PICK, "En büyük halkayı eline ver", 0, 0.38f, 0.60f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "Deliği çubuğun ucuna geçir", 0, 0.32f, 0.56f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.DRUM_SPOON_TAP, "Halka kayınca neşeyle alkışla", 0, 0.50f, 0.52f)
        ),
        "m11_g3" to trio(
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "'Topu al, sepete koy!' yönerge ver", 0, 0.52f, 0.56f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.BOX_DROP_AND_OPEN, "Gerekirse eliyle sepeti işaret et", 0, 0.48f, 0.60f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.DRUM_SPOON_TAP, "Koyunca coşkulu övgüyle alkışla", 0, 0.50f, 0.48f)
        ),
        "m11_g4" to trio(
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.PALM_GRASP_TOUCH, "Kalın karton sayfayı hafif arala", 0, 0.62f, 0.62f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Sayfayı diğer tarafa çevirsin", 0, 0.56f, 0.60f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.WHISPER_VOICE_WAVES, "Yeni sayfadaki resmi seslendir", 0, 0.44f, 0.46f)
        ),
        "m11_g5" to trio(
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Kedi ve Araba kartlarını aç", 0, 0.56f, 0.62f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.HEAD_TURN_TO_SOUND, "'Hangisi kedi?' diye sor", 0, 0.46f, 0.48f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.DRUM_SPOON_TAP, "Dokununca 'Evet, miyav kedi!' öv", 0, 0.50f, 0.54f)
        ),
        "m11_g6" to trio(
            plan(R.drawable.img_game_kitchen_drum, StepActionAnimation.TREASURE_BASKET_PICK, "Kaseden büyük bez topu kaşığa al", 0, 0.60f, 0.60f),
            plan(R.drawable.img_game_kitchen_drum, StepActionAnimation.BOX_DROP_AND_OPEN, "Yandaki boş kaseye taşıyıp bırak", 0, 0.56f, 0.68f),
            plan(R.drawable.img_game_kitchen_drum, StepActionAnimation.HAND_MIDLINE_MEET, "İki elle dengeli kaşık uyumu", 0, 0.52f, 0.52f)
        ),
        "m11_g7" to trio(
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Peluş ayıcığı kucağa alıp merhaba", 0, 0.36f, 0.62f),
            plan(R.drawable.img_game_kitchen_drum, StepActionAnimation.DRUM_SPOON_TAP, "Oyuncak kaşıkla 'Ham!' yedir", 0, 0.56f, 0.56f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.BLANKET_DRAPE_WAVE, "Pışpışlayıp üstünü ört, iyi uykular", 0, 0.50f, 0.58f)
        ),
        "m11_g8" to trio(
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "İnce örtüyle baş üstünde çadır kur", 0, 0.44f, 0.36f),
            plan(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Çadırın içine girip baksın", 0, 0.52f, 0.54f),
            plan(R.drawable.img_game_peekaboo_parent, StepActionAnimation.FABRIC_WAVE_STROKE, "Örtüyü neşeyle yukarı aşağı dalgalandır", 0, 0.46f, 0.52f)
        ),
        "m11_g9" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "2 farklı renkli büyük kase koy", 0, 0.52f, 0.68f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "'Maviyi maviye koyalım!' göster", 0, 0.74f, 0.68f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Bebeğin bloğu kaseye atmasını izle", 0, 0.66f, 0.64f)
        ),
        "m11_g10" to trio(
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.RATTLE_SHAKE_RIPPLE, "Marakasla 1-2-3 ritim tut", 0, 0.40f, 0.48f),
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Diğer marakası verip birlikte çal", 0, 0.56f, 0.60f),
            plan(R.drawable.img_step_rattle_music, StepActionAnimation.RHYTHM_COUNT_BEATS, "'Çok yavaş... şimdi hızlandı!' geçişi", 0, 0.50f, 0.44f)
        ),

        // ==================== 12. AY ====================
        "m12_g1" to trio(
            plan(R.drawable.img_step_first_steps, StepActionAnimation.FACE_EYE_CONTACT, "2 adım mesafede kollarını aç", 0, 0.68f, 0.46f),
            plan(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Desteksiz sana doğru adım atsın", 0, 0.34f, 0.62f),
            plan(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Ulaşınca neşeyle kucakla", 0, 0.48f, 0.46f)
        ),
        "m12_g2" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "Büyük kap içine küçüğü yerleştir", 0, 0.64f, 0.62f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "3 kapla kule kur", 0, 0.64f, 0.54f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_TOPPLING_FUN, "Gülerek devir ve büyük-küçük kıyasla", 0, 0.66f, 0.64f)
        ),
        "m12_g3" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.PALM_GRASP_TOUCH, "En kolay büyük daire parçasını ver", 0, 0.78f, 0.64f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Daire boşluğuna döndürüp yerleştir", 0, 0.80f, 0.60f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.DRUM_SPOON_TAP, "İçine düşünce kutuyu açıp alkışla", 0, 0.74f, 0.66f)
        ),
        "m12_g4" to trio(
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.FACE_EYE_CONTACT, "Su ve top tutup 'Hangisi?' sor", 0, 0.52f, 0.42f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "'Top! Ver top!' kelimesini modelle", 0, 0.46f, 0.50f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Ses çıkarınca gülümseyip topu ver", 0, 0.42f, 0.50f)
        ),
        "m12_g5" to trio(
            plan(R.drawable.img_step_first_steps, StepActionAnimation.HAND_MIDLINE_MEET, "İtme arabası tutamacını iki elle tut", 0, 0.36f, 0.52f),
            plan(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Boş koridorda yavaşça itip yürü", 0, 0.44f, 0.62f),
            plan(R.drawable.img_step_first_steps, StepActionAnimation.ROLLING_SIDE_ARC, "Duvar yakınına gelince yön değiştir", 0, 0.54f, 0.56f)
        ),
        "m12_g6" to trio(
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Kendine ve bebeğe 2 temiz bez ver", 0, 0.44f, 0.54f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Dairesel hareketle birlikte sil", 0, 0.52f, 0.56f),
            plan(R.drawable.img_game_sensory_basket, StepActionAnimation.DRUM_SPOON_TAP, "'Harika yardım ettin!' teşekkür et", 0, 0.56f, 0.46f)
        ),
        "m12_g7" to trio(
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.TREASURE_BASKET_PICK, "Sepeti 1 adım önüne koy", 0, 0.68f, 0.58f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.BOX_DROP_AND_OPEN, "Yay çizerek atıp 'Basket!' de", 0, 0.48f, 0.48f),
            plan(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Sırayla topları atıp say", 0, 0.38f, 0.54f)
        ),
        "m12_g8" to trio(
            plan(R.drawable.img_game_finger_paint, StepActionAnimation.TREASURE_BASKET_PICK, "Sebzeli doğal boya kaplarını diz", 0, 0.38f, 0.68f),
            plan(R.drawable.img_game_finger_paint, StepActionAnimation.FINGER_PAINT_STROKES, "Kağıda renkli el ve parmak izleri", 0, 0.50f, 0.58f),
            plan(R.drawable.img_game_bath_music, StepActionAnimation.BATH_WATER_SPLASH, "Ilık suyla yıkayıp kurula", 0, 0.50f, 0.56f)
        ),
        "m12_g9" to trio(
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Büyük ve küçük kabı yan yana diz", 0, 0.64f, 0.66f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.HAND_MIDLINE_MEET, "'Büyük kabı verir misin?' iste", 0, 0.52f, 0.54f),
            plan(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Küçüğü büyüğün içine koy: 'Sığdı!'", 0, 0.64f, 0.60f)
        ),
        "m12_g10" to trio(
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "2 uyku kitabından birini seçtir", 0, 0.58f, 0.60f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.WHISPER_VOICE_WAVES, "Kucakta sakin ve yavaş tonda oku", 0, 0.42f, 0.44f),
            plan(R.drawable.img_game_book_lullaby, StepActionAnimation.BLANKET_DRAPE_WAVE, "Hayvanlara 'İyi geceler' deyip kapat", 0, 0.50f, 0.56f)
        )
    ) + StepChoreography13To24.plans

    fun resolve(
        activityId: String,
        stepIndex: Int,
        motion: ActivityStepMotion,
        cueLabel: String
    ): StepVisualPlan {
        val gameSteps = perGamePlans[activityId]
        if (gameSteps != null && stepIndex in gameSteps.indices) {
            return gameSteps[stepIndex]
        }
        return fallbackPlan(motion, stepIndex, cueLabel)
    }

    fun hasExplicitPlan(activityId: String): Boolean = perGamePlans.containsKey(activityId)

    fun allExplicitPlans(): Map<String, List<StepVisualPlan>> = perGamePlans

    private fun fallbackPlan(
        motion: ActivityStepMotion,
        stepIndex: Int,
        cueLabel: String
    ): StepVisualPlan {
        val res = stepIllustrationDrawable(motion)
        val action = when (motion) {
            ActivityStepMotion.BABY_TUMMY_LIFT -> StepActionAnimation.CHEST_TUMMY_LIFT
            ActivityStepMotion.CARD_FOCUS_TRACKING -> StepActionAnimation.BW_CARD_SWEEP_LR
            ActivityStepMotion.RED_POMPON_TRACK -> StepActionAnimation.RED_POMPON_CENTER_HOLD
            ActivityStepMotion.PARENT_BABY_FACE_CHAT -> StepActionAnimation.FACE_EYE_CONTACT
            ActivityStepMotion.VOICE_LULLABY_CHAT -> StepActionAnimation.WHISPER_VOICE_WAVES
            ActivityStepMotion.SOUND_LISTEN_WAVES -> StepActionAnimation.HEAD_TURN_TO_SOUND
            ActivityStepMotion.NEWBORN_PALM_RATTLE -> StepActionAnimation.PALM_GRASP_TOUCH
            ActivityStepMotion.SKIN_TO_SKIN_CUDDLE -> StepActionAnimation.HEARTBEAT_CHEST_PLACE
            ActivityStepMotion.GENTLE_MASSAGE_STROKES -> StepActionAnimation.ARM_STROKE_GLIDE
            ActivityStepMotion.BICYCLE_LEGS_EXERCISE -> StepActionAnimation.BICYCLE_LEGS_PEDAL
            ActivityStepMotion.FABRIC_TOUCH_HAND_FOOT -> StepActionAnimation.FABRIC_WAVE_STROKE
            ActivityStepMotion.GRASP_RATTLE_SHAKE -> StepActionAnimation.RATTLE_SHAKE_RIPPLE
            ActivityStepMotion.PLAY_GYM_REACH -> StepActionAnimation.PLAY_GYM_SWAT
            ActivityStepMotion.MIRROR_PEEKABOO_CLOTHS -> StepActionAnimation.PEEKABOO_CURTAIN_LIFT
            ActivityStepMotion.MIRROR_SIT_TOGETHER -> StepActionAnimation.MIRROR_SPARKLE_WAVE
            ActivityStepMotion.PARENT_CLOTH_PEEKABOO -> StepActionAnimation.PEEKABOO_CURTAIN_LIFT
            ActivityStepMotion.ROLLING_SIDE_TO_TUMMY -> StepActionAnimation.ROLLING_SIDE_ARC
            ActivityStepMotion.HAND_TO_HAND_PASS -> StepActionAnimation.HAND_MIDLINE_MEET
            ActivityStepMotion.TREASURE_BASKET_PLAY -> StepActionAnimation.TREASURE_BASKET_PICK
            ActivityStepMotion.SITTING_BALANCE_REACH -> StepActionAnimation.HAND_MIDLINE_MEET
            ActivityStepMotion.ROLL_BALL_BACK_FORTH -> StepActionAnimation.BALL_ROLL_BACK_FORTH
            ActivityStepMotion.CUSHION_CRAWL_COURSE -> StepActionAnimation.CUSHION_CLIMB_HOPS
            ActivityStepMotion.CRUISING_ALONG_SOFA -> StepActionAnimation.CRUISE_STEP_ALONG
            ActivityStepMotion.FIRST_STEPS_WALK -> StepActionAnimation.CRUISE_STEP_ALONG
            ActivityStepMotion.CUP_NEST_AND_STACK -> StepActionAnimation.TOWER_STACK_BUILD
            ActivityStepMotion.BOX_DROP_AND_FIND -> StepActionAnimation.BOX_DROP_AND_OPEN
            ActivityStepMotion.BOOK_OPEN_AND_POINT -> StepActionAnimation.BOOK_PAGE_FLIP
            ActivityStepMotion.CLAP_AND_RHYTHM_DRUM -> StepActionAnimation.DRUM_SPOON_TAP
            ActivityStepMotion.KITCHEN_SPOON_DRUM -> StepActionAnimation.DRUM_SPOON_TAP
            ActivityStepMotion.WATER_SPLASH_BATH -> StepActionAnimation.BATH_WATER_SPLASH
            ActivityStepMotion.BABY_GRASP_CLOTH -> StepActionAnimation.TISSUE_PULL_UP
            ActivityStepMotion.TOY_TARGET_BOUNCE -> StepActionAnimation.BALL_ROLL_BACK_FORTH
            ActivityStepMotion.STRETCH_SHADOW_LIGHT -> StepActionAnimation.SUNLIT_LEAF_SHADOW
            ActivityStepMotion.FINGER_PAINT_PLAY -> StepActionAnimation.FINGER_PAINT_STROKES
        }
        return plan(res, action, cueLabel, variant = stepIndex)
    }
}
