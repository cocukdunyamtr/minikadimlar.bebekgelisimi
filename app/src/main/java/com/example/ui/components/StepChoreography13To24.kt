package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R

private fun plan13(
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

private fun trio13(
    s1: StepVisualPlan,
    s2: StepVisualPlan,
    s3: StepVisualPlan
): List<StepVisualPlan> = listOf(s1, s2, s3)

internal object StepChoreography13To24 {
    val plans: Map<String, List<StepVisualPlan>> = mapOf(
        // ==================== 13. AY ====================
        "m13_g1" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "İki büyük küpü tabana koy", 0, 0.60f, 0.68f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "Üçüncü küpü üstüne bırak", 0, 0.62f, 0.52f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.RHYTHM_COUNT_BEATS, "'Bir, iki, üç!' sayıp alkışla", 0, 0.50f, 0.58f)
        ),
        "m13_g2" to trio13(
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "İki alçak minderi aralıklı diz", 0, 0.52f, 0.64f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Minder üzerine adım atıp geç", 0, 0.44f, 0.60f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.HAND_MIDLINE_MEET, "Yere inip dengede kal", 0, 0.56f, 0.52f)
        ),
        "m13_g3" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Sepetten elma veya muz çıkar", 0, 0.46f, 0.56f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'Sarı muz! Elma kırmızı!' anlat", 0, 0.50f, 0.40f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.BOX_DROP_AND_OPEN, "Meyveyi tekrar sepete koy", 0, 0.56f, 0.62f)
        ),
        "m13_g4" to trio13(
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Ahizeyi kulağa koyup 'Alo!'", 0, 0.46f, 0.38f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Oyuncağı uzatıp 'Baba arıyor!'", 0, 0.52f, 0.50f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "Hecelerine gülümseyerek yanıt", 0, 0.54f, 0.46f)
        ),
        "m13_g5" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Peluşu kutuya koyup kapat", 0, 0.72f, 0.64f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TISSUE_PULL_UP, "'İçinde kim var?' kapağı aç", 0, 0.64f, 0.54f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "'Buldun!' diyerek alkışla", 0, 0.50f, 0.50f)
        ),
        "m13_g6" to trio13(
            plan13(R.drawable.img_game_finger_paint, StepActionAnimation.TREASURE_BASKET_PICK, "Geniş sünger fırçayı suya batır", 0, 0.38f, 0.64f),
            plan13(R.drawable.img_game_finger_paint, StepActionAnimation.FINGER_PAINT_STROKES, "Kartonda koyu su izleri çiz", 0, 0.52f, 0.58f),
            plan13(R.drawable.img_game_sun_shadow, StepActionAnimation.SUNLIT_LEAF_SHADOW, "İzler kuruyunca 'Nereye gitti?'", 0, 0.54f, 0.48f)
        ),
        "m13_g7" to trio13(
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.HAND_MIDLINE_MEET, "Göğüs hizasında el ele tutuş", 0, 0.48f, 0.48f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Şarkıyla iki yana sallan", 0, 0.52f, 0.54f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "'Hop!' deyip gülerek çömel", 0, 0.46f, 0.60f)
        ),
        "m13_g8" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "2 renk çorap çiftini halıya yay", 0, 0.44f, 0.58f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "'Kırmızı çorabın eşi hangisi?'", 0, 0.54f, 0.50f),
            plan13(R.drawable.img_step_massage_bicycle, StepActionAnimation.FOOT_SOLE_TICKLE, "Çorabı neşeyle ayağa dokundur", 0, 0.56f, 0.62f)
        ),
        "m13_g9" to trio13(
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Günlük eşya sayfasını aç", 0, 0.56f, 0.60f),
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.HEAD_TURN_TO_SOUND, "'Bana topu gösterir misin?'", 0, 0.44f, 0.46f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Gösterdiği nesneyi neşeyle anlat", 0, 0.50f, 0.42f)
        ),
        "m13_g10" to trio13(
            plan13(R.drawable.img_game_kitchen_drum, StepActionAnimation.TREASURE_BASKET_PICK, "Farklı boy ölçü kaşıklarını incele", 0, 0.46f, 0.54f),
            plan13(R.drawable.img_game_kitchen_drum, StepActionAnimation.DRUM_SPOON_TAP, "Kaseye büyük-küçük kaşıkla vur", 0, 0.56f, 0.60f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Kaşıkları büyükten küçüğe diz", 0, 0.60f, 0.62f)
        ),

        // ==================== 14. AY ====================
        "m14_g1" to trio13(
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Büyük topu koridora yuvarla", 0, 0.46f, 0.58f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "'Hadi yakala!' peşinden yürü", 0, 0.40f, 0.62f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Topu getirince neşeyle alkışla", 0, 0.54f, 0.48f)
        ),
        "m14_g2" to trio13(
            plan13(R.drawable.img_game_kitchen_drum, StepActionAnimation.TREASURE_BASKET_PICK, "Büyük bez topu kaşığa koy", 0, 0.54f, 0.56f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "İki adım öteye dökmeden taşı", 0, 0.48f, 0.60f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "'Şıp!' sesiyle kaseye bırak", 0, 0.64f, 0.64f)
        ),
        "m14_g3" to trio13(
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Kedi ve köpek kartlarını koy", 0, 0.56f, 0.62f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.HEAD_TURN_TO_SOUND, "'Hav hav! Köpek nerede?' seslen", 0, 0.44f, 0.46f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Doğru karta yürüyüp sarıl", 0, 0.50f, 0.56f)
        ),
        "m14_g4" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Kumaş şeridin ucunu göster", 0, 0.40f, 0.52f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TISSUE_PULL_UP, "'Cııırt!' çekip şeridi ayır", 0, 0.52f, 0.48f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.HAND_MIDLINE_MEET, "Parçayı geri bastırıp yapıştır", 0, 0.58f, 0.58f)
        ),
        "m14_g5" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Ayıcığı iki adım uzağa koy", 0, 0.42f, 0.56f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "'Ayıcığı al, sepete koy!'", 0, 0.50f, 0.58f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Sepete koyunca övgüyle kutla", 0, 0.62f, 0.62f)
        ),
        "m14_g6" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "İki kap ve kapağı yan yana koy", 0, 0.54f, 0.64f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Küçük kapağı büyükte dene", 0, 0.72f, 0.60f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Doğru kapağı bastırıp alkışla", 0, 0.50f, 0.52f)
        ),
        "m14_g7" to trio13(
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Koridora iki yumuşak yastık koy", 0, 0.50f, 0.62f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.ROLLING_SIDE_ARC, "Sepeti yastık etrafından döndür", 0, 0.44f, 0.56f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Bitiş çizgisinde durup alkışla", 0, 0.58f, 0.54f)
        ),
        "m14_g8" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "İlk küple 'Çuf çuf tren!' başla", 0, 0.56f, 0.66f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "Vagon küpleri arkasına diz", 0, 0.66f, 0.62f),
            plan13(R.drawable.img_game_baby_rolling, StepActionAnimation.ROLLING_SIDE_ARC, "Treni halıda yavaşça ileri sür", 0, 0.50f, 0.56f)
        ),
        "m14_g9" to trio13(
            plan13(R.drawable.img_game_peekaboo_parent, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "İki eline sevimli kuklalar tak", 0, 0.44f, 0.42f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Kukla 'Nasılsın?' diye sorsun", 0, 0.52f, 0.40f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Kuklayı bebeğin eline geçir", 0, 0.48f, 0.52f)
        ),
        "m14_g10" to trio13(
            plan13(R.drawable.img_game_bath_music, StepActionAnimation.BATH_WATER_SPLASH, "Plastik ördeği yüzdür: 'Yüzüyor!'", 0, 0.54f, 0.56f),
            plan13(R.drawable.img_game_bath_music, StepActionAnimation.BOX_DROP_AND_OPEN, "Silikon kaşık dibe insin", 0, 0.44f, 0.64f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Süngeri sıkıp damlacık akıt", 0, 0.52f, 0.54f)
        ),

        // ==================== 15. AY ====================
        "m15_g1" to trio13(
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Ayağının yanına renkli top koy", 0, 0.50f, 0.66f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Desteksiz çömelip topu al", 0, 0.48f, 0.58f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Doğrulup sepete koy ve kutla", 0, 0.56f, 0.48f)
        ),
        "m15_g2" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Karton ruloyu dik tut", 0, 0.52f, 0.60f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "Halkayı yukarıdan ruloya geçir", 0, 0.60f, 0.50f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Ruloyu çevirip şangır dök!", 0, 0.46f, 0.56f)
        ),
        "m15_g3" to trio13(
            plan13(R.drawable.img_game_mirror_cups, StepActionAnimation.MIRROR_SPARKLE_WAVE, "Ayna önünde yan yana el salla", 0, 0.36f, 0.44f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'Senin burnun nerede?' dokun", 0, 0.54f, 0.42f),
            plan13(R.drawable.img_game_mirror_cups, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "Göz ve saçını aynada adlandır", 0, 0.56f, 0.46f)
        ),
        "m15_g4" to trio13(
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Yere 2 metre düz bant yapıştır", 0, 0.48f, 0.66f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.ROLLING_SIDE_ARC, "'Çizgiden gidelim!' yürüyüşü", 0, 0.40f, 0.56f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Yol bitince elleri çırpıp kutla", 0, 0.54f, 0.52f)
        ),
        "m15_g5" to trio13(
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Birleşik hayvan resmini tanıt", 0, 0.52f, 0.56f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "İki parçayı ayırıp uzat", 0, 0.44f, 0.52f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Yan yana getirip birleştir", 0, 0.60f, 0.58f)
        ),
        "m15_g6" to trio13(
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Müzikle neşeyle dans et", 0, 0.54f, 0.56f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Durdurup 'Hop, donduk!' kal", 0, 0.48f, 0.42f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.RATTLE_SHAKE_RIPPLE, "Müziği açıp gülüşerek devam", 0, 0.44f, 0.50f)
        ),
        "m15_g7" to trio13(
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Peluş bebeğe şapkayı tak", 0, 0.48f, 0.44f),
            plan13(R.drawable.img_step_massage_bicycle, StepActionAnimation.ARM_STROKE_GLIDE, "Yumuşak tarakla saçını tara", 0, 0.52f, 0.50f),
            plan13(R.drawable.img_game_mirror_cups, StepActionAnimation.MIRROR_SPARKLE_WAVE, "'Şimdi sıra senin şapkanda!'", 0, 0.40f, 0.46f)
        ),
        "m15_g8" to trio13(
            plan13(R.drawable.img_game_bath_music, StepActionAnimation.BATH_WATER_SPLASH, "Geniş tepsiye az ılık su koy", 0, 0.52f, 0.58f),
            plan13(R.drawable.img_game_finger_paint, StepActionAnimation.FINGER_PAINT_STROKES, "Avuç içiyle suya şaplat", 0, 0.48f, 0.56f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Ellerini havluyla kurula", 0, 0.44f, 0.52f)
        ),
        "m15_g9" to trio13(
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Peluşu minderin üstüne koy", 0, 0.52f, 0.48f),
            plan13(R.drawable.img_game_peekaboo_parent, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "Minderin altına gizle: 'Altında!'", 0, 0.46f, 0.58f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "'Topu üstüne koy!' yönergesi", 0, 0.56f, 0.54f)
        ),
        "m15_g10" to trio13(
            plan13(R.drawable.img_game_kitchen_drum, StepActionAnimation.DRUM_SPOON_TAP, "Büyük silikon parçayı kaşıkla al", 0, 0.56f, 0.58f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Diğer kaseye sayarak aktar", 0, 0.66f, 0.62f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Dolunca ters yöne tekrar aktar", 0, 0.44f, 0.54f)
        ),

        // ==================== 16. AY ====================
        "m16_g1" to trio13(
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Tek elden tutup basamağa çık", 0, 0.44f, 0.56f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.HAND_MIDLINE_MEET, "Tepede 2 saniye dengede dur", 0, 0.52f, 0.48f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Öne veya geri kontrollü in", 0, 0.48f, 0.64f)
        ),
        "m16_g2" to trio13(
            plan13(R.drawable.img_game_finger_paint, StepActionAnimation.TREASURE_BASKET_PICK, "Büyük kağıdı yere bantla", 0, 0.42f, 0.62f),
            plan13(R.drawable.img_game_finger_paint, StepActionAnimation.FINGER_PAINT_STROKES, "Kalın mum boyayla çizgiler çek", 0, 0.54f, 0.54f),
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "'Mavi çizgi, kırmızı nokta!' de", 0, 0.48f, 0.50f)
        ),
        "m16_g3" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Kavanozun içindeki oyuncağı göster", 0, 0.62f, 0.62f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Kapağı çevirip açmasını izle", 0, 0.60f, 0.50f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Çıkarıp koyarak tekrar kapat", 0, 0.48f, 0.56f)
        ),
        "m16_g4" to trio13(
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.RATTLE_SHAKE_RIPPLE, "Sesli ve sessiz kutuları salla", 0, 0.42f, 0.50f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.HEAD_TURN_TO_SOUND, "'Hangisi ses çıkarıyor?' bul", 0, 0.56f, 0.46f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Sesli kutuyla şarkıya ritim tut", 0, 0.50f, 0.58f)
        ),
        "m16_g5" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Kırmızı ve sarı sepetleri kur", 0, 0.46f, 0.56f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "'Kırmızı topu kırmızı sepete at!'", 0, 0.52f, 0.52f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Sepetteki topları '1, 2, 3!' say", 0, 0.64f, 0.60f)
        ),
        "m16_g6" to trio13(
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Kitaptaki eylem resmini göster", 0, 0.56f, 0.58f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "'Bak uyuyor! Pışpış...' taklidi", 0, 0.48f, 0.44f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "'Zıplıyor!' sayfasında yaylan", 0, 0.50f, 0.56f)
        ),
        "m16_g7" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Peluşun ucundaki kurdeleyi uzat", 0, 0.44f, 0.54f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TISSUE_PULL_UP, "'Çek bakalım!' kurdeleyi çektir", 0, 0.52f, 0.48f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Peluş yaklaşınca kucakla", 0, 0.48f, 0.50f)
        ),
        "m16_g8" to trio13(
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Minderlerden eğimli tepe kur", 0, 0.50f, 0.60f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.ROLLING_SIDE_ARC, "El ve dizle tepeye tırman", 0, 0.44f, 0.48f),
            plan13(R.drawable.img_game_baby_rolling, StepActionAnimation.ROLLING_SIDE_ARC, "'Önce ayaklar!' güvenli in", 0, 0.56f, 0.58f)
        ),
        "m16_g9" to trio13(
            plan13(R.drawable.img_game_bath_music, StepActionAnimation.BATH_WATER_SPLASH, "Küçük kabı suya daldırıp doldur", 0, 0.46f, 0.58f),
            plan13(R.drawable.img_game_bath_music, StepActionAnimation.TISSUE_PULL_UP, "Büyük kaba suyu şırıl dök", 0, 0.56f, 0.54f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "'Doldu – Boşaldı' kavramını söyle", 0, 0.62f, 0.62f)
        ),
        "m16_g10" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Büyük, orta, küçük kabı diz", 0, 0.56f, 0.64f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "Büyükten küçüğe iç içe koy", 0, 0.64f, 0.54f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_TOPPLING_FUN, "Ters çevirip 3'lü kule yap", 0, 0.50f, 0.58f)
        ),

        // ==================== 17. AY ====================
        "m17_g1" to trio13(
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "'Kurbağa gibi zıp!' diz bük", 0, 0.50f, 0.60f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Hafif el desteğiyle yaylan", 0, 0.44f, 0.52f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Her kalkışta 'Hop!' alkışla", 0, 0.54f, 0.48f)
        ),
        "m17_g2" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "İki bloğu köprü ayağı yap", 0, 0.56f, 0.64f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "Üstüne yatay köprü bloğu koy", 0, 0.62f, 0.50f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Altından 'Düt düt!' araba geçir", 0, 0.44f, 0.58f)
        ),
        "m17_g3" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Oyuncağı 1 bardağın altına gizle", 0, 0.66f, 0.62f),
            plan13(R.drawable.img_game_mirror_cups, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "Bardakları yavaşça kaydır", 0, 0.48f, 0.54f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Doğru bardağı kaldırıp alkışla", 0, 0.52f, 0.50f)
        ),
        "m17_g4" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Büyük yaprak ve kozalak sepeti", 0, 0.46f, 0.54f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Yumuşak ve tırtıklı dokuyu keşfet", 0, 0.54f, 0.48f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Bulduğun yaprakları sepete say", 0, 0.64f, 0.60f)
        ),
        "m17_g5" to trio13(
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.RATTLE_SHAKE_RIPPLE, "Tef ve kaşık enstrümanları dağıt", 0, 0.42f, 0.48f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Fısıltı ve davul sesini dene", 0, 0.54f, 0.58f),
            plan13(R.drawable.img_game_kitchen_drum, StepActionAnimation.DRUM_SPOON_TAP, "'Şimdi bebeğin solo sırası!'", 0, 0.56f, 0.54f)
        ),
        "m17_g6" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Küçük havluyu önüne aç", 0, 0.46f, 0.54f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.HAND_MIDLINE_MEET, "İkiye katlayıp düzeltmesini izle", 0, 0.54f, 0.50f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Katlananları temiz sepete koy", 0, 0.40f, 0.60f)
        ),
        "m17_g7" to trio13(
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Tavşan ve maymunu göster", 0, 0.56f, 0.58f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'Tavşan havuç yer!' anlat", 0, 0.48f, 0.40f),
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.HEAD_TURN_TO_SOUND, "'Tavşan ne yer?' resme dokunsun", 0, 0.44f, 0.48f)
        ),
        "m17_g8" to trio13(
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Topu göğüs hizasında tut", 0, 0.48f, 0.50f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.BALL_ROLL_BACK_FORTH, "'Pıt!' yere bırakıp zıplat", 0, 0.42f, 0.62f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Zıplayan topu kucakla", 0, 0.56f, 0.52f)
        ),
        "m17_g9" to trio13(
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Yastıkları kıvrımlı patika diz", 0, 0.52f, 0.60f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Labirent ucuna sesli oyuncak koy", 0, 0.36f, 0.66f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Yolu takip edip oyuncağa ulaş", 0, 0.48f, 0.56f)
        ),
        "m17_g10" to trio13(
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Netçe 'Top at!' modeli ol", 0, 0.48f, 0.38f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Kelimeyi genişlet: 'Büyük top!'", 0, 0.52f, 0.52f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "İsteğini neşeyle gerçekleştir", 0, 0.46f, 0.48f)
        ),

        // ==================== 18. AY ====================
        "m18_g1" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "İlk 3 küpü sabit zemine diz", 0, 0.60f, 0.66f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "4. ve 5. küpü üstüne ekle", 0, 0.62f, 0.46f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.RHYTHM_COUNT_BEATS, "'1, 2, 3, 4, 5!' sayıp kutla", 0, 0.48f, 0.52f)
        ),
        "m18_g2" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Cırt cırtlı elmayı masada tut", 0, 0.48f, 0.54f),
            plan13(R.drawable.img_game_kitchen_drum, StepActionAnimation.DRUM_SPOON_TAP, "Ahşap bıçakla ortadan ikiye ayır", 0, 0.54f, 0.60f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "İki yarıyı birleştirip 'Bütün!'", 0, 0.46f, 0.50f)
        ),
        "m18_g3" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "3 renkli kaseyi önüne sırala", 0, 0.52f, 0.66f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "'Sarı bloğu sarı kaseye koy!'", 0, 0.70f, 0.60f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Aynı renkleri kontrol edip öv", 0, 0.48f, 0.52f)
        ),
        "m18_g4" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Farklı dokulu örtüleri peş peşe ser", 0, 0.44f, 0.56f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Çıplak ayakla dokuları hisset", 0, 0.48f, 0.64f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Geri yürüyüp favori dokuyu seç", 0, 0.54f, 0.58f)
        ),
        "m18_g5" to trio13(
            plan13(R.drawable.img_game_mirror_cups, StepActionAnimation.MIRROR_SPARKLE_WAVE, "Aynada kocaman 'Mutlu Yüz' yap", 0, 0.36f, 0.44f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'Aaa, çok şaşırdık!' yüzü göster", 0, 0.52f, 0.40f),
            plan13(R.drawable.img_game_mirror_cups, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "Yaptığı komik yüzleri adlandır", 0, 0.56f, 0.48f)
        ),
        "m18_g6" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "4 yapboz parçasını yan yana çıkar", 0, 0.46f, 0.56f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Parçayı döndürüp boşluğa koy", 0, 0.68f, 0.60f),
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Tamamlanan resmi adlandır", 0, 0.54f, 0.54f)
        ),
        "m18_g7" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Ayıcığı kutunun içine koy", 0, 0.66f, 0.60f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "'Şimdi dışına çıkaralım!'", 0, 0.44f, 0.54f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Boş kutuya ayağını sokup çıkar", 0, 0.50f, 0.62f)
        ),
        "m18_g8" to trio13(
            plan13(R.drawable.img_game_bath_music, StepActionAnimation.BATH_WATER_SPLASH, "Süngeri sulu kaba batır", 0, 0.46f, 0.58f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Islak süngeri boş kaba taşı", 0, 0.52f, 0.50f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TISSUE_PULL_UP, "İki elle sıkıp suyu akıt", 0, 0.54f, 0.56f)
        ),
        "m18_g9" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Uzun kumaş şeridi düz uzat", 0, 0.48f, 0.60f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "'Uçak gibi kolları aç!' yürü", 0, 0.42f, 0.52f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.ROLLING_SIDE_ARC, "Sona ulaşıp çizgiden geri dön", 0, 0.58f, 0.56f)
        ),
        "m18_g10" to trio13(
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Loş ışıkta kucakta sakinleş", 0, 0.46f, 0.46f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "'Bugün parkta top oynadık...' anlat", 0, 0.52f, 0.38f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Hatırladığı kelimeyi gülerek onayla", 0, 0.44f, 0.42f)
        ),

        // ==================== 19. AY ====================
        "m19_g1" to trio13(
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "3-4 adım uzakta 'Hazır mısın?'", 0, 0.48f, 0.40f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "'Başla!' deyince hızlı adımlar", 0, 0.44f, 0.58f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "'Duuur!' sinyaliyle sarıl", 0, 0.50f, 0.48f)
        ),
        "m19_g2" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Kırmızı, mavi, kırmızı sırası diz", 0, 0.56f, 0.64f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "'Sırada hangi renk gelsin?'", 0, 0.46f, 0.50f),
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Renk sırasını parmakla oku", 0, 0.52f, 0.58f)
        ),
        "m19_g3" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Kedi ve ayı yuvalarını hazırla", 0, 0.46f, 0.56f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Ayıcığı kendi kutusuna koy", 0, 0.66f, 0.62f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Küçük bezle örtüp 'İyi uykular'", 0, 0.52f, 0.52f)
        ),
        "m19_g4" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TISSUE_PULL_UP, "'Cırt!' kağıdın ucundan yırt", 0, 0.44f, 0.50f),
            plan13(R.drawable.img_game_finger_paint, StepActionAnimation.FINGER_PAINT_STROKES, "İki elle büyük şeritler yırt", 0, 0.52f, 0.58f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Parçaları sepete yağmur gibi at", 0, 0.58f, 0.54f)
        ),
        "m19_g5" to trio13(
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'Topu al, yastığın üstüne koy!'", 0, 0.48f, 0.38f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Topu alıp yastığa doğru götür", 0, 0.52f, 0.56f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Görevi tamamlayınca sarılıp öv", 0, 0.46f, 0.50f)
        ),
        "m19_g6" to trio13(
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Sert yastıktan kaydırak rampa kur", 0, 0.52f, 0.60f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.BALL_ROLL_BACK_FORTH, "'Bir, iki, üç, vızz!' kamyonu bırak", 0, 0.34f, 0.70f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Eğimi değiştirip hız farkını izle", 0, 0.48f, 0.56f)
        ),
        "m19_g7" to trio13(
            plan13(R.drawable.img_game_finger_paint, StepActionAnimation.FINGER_PAINT_STROKES, "Kağıda büyük balon taslağı çiz", 0, 0.48f, 0.56f),
            plan13(R.drawable.img_game_finger_paint, StepActionAnimation.PALM_GRASP_TOUCH, "Parmak ucuyla pıt pıt noktalar bas", 0, 0.56f, 0.62f),
            plan13(R.drawable.img_game_bath_music, StepActionAnimation.BATH_WATER_SPLASH, "Bitince elleri yıkayıp resmi as", 0, 0.50f, 0.54f)
        ),
        "m19_g8" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "'Bu çorabın ikizini bulalım!'", 0, 0.42f, 0.52f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Sepette karıştırıp doğru rengi seç", 0, 0.54f, 0.58f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Çiftleri top yapıp sepete at", 0, 0.64f, 0.62f)
        ),
        "m19_g9" to trio13(
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "'Kaplumbağa gibi çook yavaş!' yürü", 0, 0.44f, 0.62f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.RATTLE_SHAKE_RIPPLE, "Marakası hızlandırıp tavşan adımı", 0, 0.48f, 0.48f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Tempo bitince oturup derin nefes", 0, 0.56f, 0.56f)
        ),
        "m19_g10" to trio13(
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Yumuşak taze hamurdan parça ver", 0, 0.46f, 0.52f),
            plan13(R.drawable.img_game_finger_paint, StepActionAnimation.FINGER_PAINT_STROKES, "Avuç içiyle bastırıp iz bırak", 0, 0.52f, 0.60f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Plastik bardakla daire izi çıkar", 0, 0.62f, 0.62f)
        ),

        // ==================== 20. AY ====================
        "m20_g1" to trio13(
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Topu ayağının önüne yerleştir", 0, 0.48f, 0.62f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "'Şut!' deyip hafifçe ayakla vur", 0, 0.40f, 0.60f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Karşılıklı paslaşıp 'Gol!' de", 0, 0.54f, 0.54f)
        ),
        "m20_g2" to trio13(
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Birleşik iki büyük bloğu ayır", 0, 0.44f, 0.50f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "'Klik!' sesiyle üst üste birleştir", 0, 0.62f, 0.56f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Kendi hayalindeki kuleyi kur", 0, 0.70f, 0.62f)
        ),
        "m20_g3" to trio13(
            plan13(R.drawable.img_game_bath_music, StepActionAnimation.BATH_WATER_SPLASH, "İlk kaptaki ılık suya dokun", 0, 0.46f, 0.56f),
            plan13(R.drawable.img_game_bath_music, StepActionAnimation.FOOT_SOLE_TICKLE, "Diğer kaptaki serin suyu hisset", 0, 0.58f, 0.62f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "İki kap arası sıcaklık farkını anlat", 0, 0.48f, 0.52f)
        ),
        "m20_g4" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Peluş misafirleri mindere oturt", 0, 0.46f, 0.56f),
            plan13(R.drawable.img_game_kitchen_drum, StepActionAnimation.DRUM_SPOON_TAP, "'Ayıcığa su ikram edelim!' uzat", 0, 0.56f, 0.58f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "'Afiyet olsun, teşekkürler!' sohbeti", 0, 0.48f, 0.46f)
        ),
        "m20_g5" to trio13(
            plan13(R.drawable.img_game_sun_shadow, StepActionAnimation.SUNLIT_LEAF_SHADOW, "Üç siyah gölge kartını halıya diz", 0, 0.54f, 0.48f),
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Renkli elma kartını gölgesine koy", 0, 0.56f, 0.60f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Tam eşleşince alkışla kutla", 0, 0.48f, 0.52f)
        ),
        "m20_g6" to trio13(
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "Büyük yumuşak pamuk topunu koy", 0, 0.46f, 0.44f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Dudakları büzüp 'Füüü!' üfle", 0, 0.52f, 0.38f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Karşılıklı üfleyip topu yarışlat", 0, 0.48f, 0.56f)
        ),
        "m20_g7" to trio13(
            plan13(R.drawable.img_game_peekaboo_parent, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "Tünel ucundan 'Gel bakalım!' çağır", 0, 0.44f, 0.42f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Eğilerek veya emekleyerek geç", 0, 0.52f, 0.56f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Çıkışta kucaklaşıp ters yöne geç", 0, 0.48f, 0.48f)
        ),
        "m20_g8" to trio13(
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "3 basit olay kartını tanıt", 0, 0.56f, 0.60f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "'Önce bütün elma!' ilk sıraya koy", 0, 0.46f, 0.50f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Son kartla hikayeyi neşeyle bitir", 0, 0.50f, 0.42f)
        ),
        "m20_g9" to trio13(
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Mandalı sıkıp sepete takmayı göster", 0, 0.46f, 0.52f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Takılı mandalları sıkıp çıkar", 0, 0.52f, 0.58f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Tekrar sepet kenarına bastırıp tak", 0, 0.66f, 0.60f)
        ),
        "m20_g10" to trio13(
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "4 açık karttan aynı 2 tanesini bul", 0, 0.54f, 0.58f),
            plan13(R.drawable.img_game_mirror_cups, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "Çifti ters çevirip 'Acaba nerede?'", 0, 0.44f, 0.48f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Aynı resmi bulunca alkışla", 0, 0.52f, 0.54f)
        ),

        // ==================== 21. AY ====================
        "m21_g1" to trio13(
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Çizgi gerisinde dizleri bük", 0, 0.50f, 0.60f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "'1, 2, 3, zıp!' çizgiden atla", 0, 0.42f, 0.58f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Geri dönüp hareketi alkışla", 0, 0.54f, 0.50f)
        ),
        "m21_g2" to trio13(
            plan13(R.drawable.img_game_finger_paint, StepActionAnimation.FINGER_PAINT_STROKES, "Kaşık ve bardağın konturunu çiz", 0, 0.48f, 0.58f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "'Bardağın yeri neresi?' sor", 0, 0.60f, 0.62f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Her nesneyi çiziminin üstüne koy", 0, 0.72f, 0.60f)
        ),
        "m21_g3" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Kutuyu açıp 'Bak, kutu açık!'", 0, 0.68f, 0.58f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Kapağı kapatıp 'Şimdi kapalı!'", 0, 0.60f, 0.64f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "'Mavi kutuyu aç!' yönergesi", 0, 0.48f, 0.54f)
        ),
        "m21_g4" to trio13(
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "3 minderi 1'er adım arayla diz", 0, 0.52f, 0.62f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Her basışta 'Bir! İki! Üç!' say", 0, 0.44f, 0.56f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "3. minderde alkışlayıp geri dön", 0, 0.56f, 0.50f)
        ),
        "m21_g5" to trio13(
            plan13(R.drawable.img_game_finger_paint, StepActionAnimation.FINGER_PAINT_STROKES, "Büyük bloğu hamur içine gizle", 0, 0.48f, 0.58f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Parmaklarla kazıp bloğu çıkar", 0, 0.54f, 0.52f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Bloğu hamurda yuvarlayıp iz yap", 0, 0.44f, 0.60f)
        ),
        "m21_g6" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "6 oyuncağı ortaya karışık koy", 0, 0.46f, 0.56f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Arabalar ve hayvanları iki sepete ayır", 0, 0.66f, 0.62f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Doğru sepetleri övgüyle kutla", 0, 0.50f, 0.50f)
        ),
        "m21_g7" to trio13(
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Sevdiği park sayfasını aç", 0, 0.56f, 0.60f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'Köpek ne yapıyor? Top ne renk?'", 0, 0.48f, 0.40f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "'Evet, kırmızı top zıplıyor!' genişlet", 0, 0.52f, 0.46f)
        ),
        "m21_g8" to trio13(
            plan13(R.drawable.img_game_sun_shadow, StepActionAnimation.SUNLIT_LEAF_SHADOW, "Parmak ucunda 'Dev gibi yüksek!'", 0, 0.54f, 0.40f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Dizleri büküp 'Karınca gibi alçak!'", 0, 0.48f, 0.62f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Şarkı ritmiyle yüksek-alçak geçiş", 0, 0.52f, 0.52f)
        ),
        "m21_g9" to trio13(
            plan13(R.drawable.img_game_finger_paint, StepActionAnimation.TREASURE_BASKET_PICK, "Büyük kağıdı yere serip sabitle", 0, 0.40f, 0.64f),
            plan13(R.drawable.img_game_finger_paint, StepActionAnimation.FINGER_PAINT_STROKES, "Kalın fırçayla geniş dalgalar çiz", 0, 0.52f, 0.56f),
            plan13(R.drawable.img_game_bath_music, StepActionAnimation.BATH_WATER_SPLASH, "Fırçayı yıkayıp resmi sergile", 0, 0.50f, 0.54f)
        ),
        "m21_g10" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "'Önce ayıcığın ellerini silelim!'", 0, 0.44f, 0.54f),
            plan13(R.drawable.img_game_kitchen_drum, StepActionAnimation.DRUM_SPOON_TAP, "'Sonra kaşıkla yemek yedirelim!'", 0, 0.56f, 0.58f),
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Günlük rutinde önce-sonra sırası", 0, 0.52f, 0.56f)
        ),

        // ==================== 22. AY ====================
        "m22_g1" to trio13(
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Bant çizgisinde yavaşça ilerle", 0, 0.44f, 0.60f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.HAND_MIDLINE_MEET, "'Leylek gibi!' tek ayağı kaldır", 0, 0.52f, 0.50f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "'2 saniye durdun!' kutlaması", 0, 0.50f, 0.54f)
        ),
        "m22_g2" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "İlk 3 küpü merkezli taban kur", 0, 0.60f, 0.66f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "4., 5. ve 6. küpleri yavaşça koy", 0, 0.62f, 0.44f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_TOPPLING_FUN, "'1..6' sayıp gülerek yık", 0, 0.54f, 0.58f)
        ),
        "m22_g3" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "İlk 1-2 kolay parçayı yerleştir", 0, 0.68f, 0.60f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Oturmayan parçayı çevirip dene", 0, 0.46f, 0.52f),
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Son parçayla resmi tamamla", 0, 0.54f, 0.58f)
        ),
        "m22_g4" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Meyve-sebzeleri tezgaha diz", 0, 0.46f, 0.56f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'2 elma verir misiniz lütfen?'", 0, 0.50f, 0.40f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Bez çantaya koyup 'Teşekkürler!'", 0, 0.48f, 0.52f)
        ),
        "m22_g5" to trio13(
            plan13(R.drawable.img_game_sun_shadow, StepActionAnimation.SUNLIT_LEAF_SHADOW, "Rulo dürbünden 'Saat nerede?' bak", 0, 0.56f, 0.46f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "'Sarı bir şey bulalım!' odada gez", 0, 0.44f, 0.58f),
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Gördüğü nesneyi işaret edip adlandır", 0, 0.52f, 0.56f)
        ),
        "m22_g6" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Tüm halkaları çıkarıp halıya yay", 0, 0.46f, 0.58f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "'En büyük halka hangisi?' tak", 0, 0.60f, 0.52f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Tepe parçasını takıp alkışla", 0, 0.50f, 0.48f)
        ),
        "m22_g7" to trio13(
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Büyük sarı topu gösterip bekle", 0, 0.48f, 0.54f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'Evet, büyük sarı top yuvarlanıyor!'", 0, 0.50f, 0.40f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.BALL_ROLL_BACK_FORTH, "'Köpek topu yakaladı!' canlandır", 0, 0.42f, 0.60f)
        ),
        "m22_g8" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Büyük kutuyu yan yatırıp kale yap", 0, 0.66f, 0.62f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Topu yuvarlayıp kaleye sok", 0, 0.44f, 0.56f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Kutudan alıp tekrar pas ver", 0, 0.52f, 0.48f)
        ),
        "m22_g9" to trio13(
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "'Vırak vırak!' kurbağa zıplayışı", 0, 0.50f, 0.58f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.ROLLING_SIDE_ARC, "El-ayak yerde ayı yürüyüşü", 0, 0.44f, 0.52f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Kolları açıp 'Cik cik uçuyoruz!'", 0, 0.56f, 0.50f)
        ),
        "m22_g10" to trio13(
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Kucakta veya yatakta sarıl", 0, 0.48f, 0.48f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "Parmakla günün 3 güzel anını say", 0, 0.44f, 0.38f),
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Oyuncağa iyi geceler öpücüğü", 0, 0.54f, 0.56f)
        ),

        // ==================== 23. AY ====================
        "m23_g1" to trio13(
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "Ayakları birleştirip dizleri kır", 0, 0.50f, 0.62f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Su birikintisi hayaliyle atla!", 0, 0.44f, 0.56f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "'Hop, geçtik!' alkışla say", 0, 0.54f, 0.48f)
        ),
        "m23_g2" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Kapları renklerine göre grupla", 0, 0.60f, 0.64f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "'Büyük mavi kabı getir!' seç", 0, 0.46f, 0.54f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Küçüğü aynı renk büyüğe koy", 0, 0.70f, 0.60f)
        ),
        "m23_g3" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Bir kaseye 1, diğerine 6 blok koy", 0, 0.46f, 0.56f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "'Hangisinde çok var?' karşılaştır", 0, 0.66f, 0.62f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Aktararak ikisini dengele", 0, 0.50f, 0.50f)
        ),
        "m23_g4" to trio13(
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Ucu sert kısa ip ve büyük boncuk", 0, 0.44f, 0.52f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "Boncuk deliğinden ipi geçir", 0, 0.58f, 0.54f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "'Ne güzel kolye oldu!' kutla", 0, 0.50f, 0.48f)
        ),
        "m23_g5" to trio13(
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Üzgün kuklayı sarılıp teselli et", 0, 0.48f, 0.48f),
            plan13(R.drawable.img_game_peekaboo_parent, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "'Çok mutlu oldum!' kukla zıplasın", 0, 0.44f, 0.40f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Kuklayı kucaklayıp okşasın", 0, 0.54f, 0.44f)
        ),
        "m23_g6" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Bilekle havada renkli daire çiz", 0, 0.44f, 0.50f),
            plan13(R.drawable.img_game_sun_shadow, StepActionAnimation.SUNLIT_LEAF_SHADOW, "'Yukarı dalga, aşağı yılan!'", 0, 0.54f, 0.46f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Müzik eşliğinde kurdele dansı", 0, 0.50f, 0.56f)
        ),
        "m23_g7" to trio13(
            plan13(R.drawable.img_game_bath_music, StepActionAnimation.BATH_WATER_SPLASH, "Kaşıkla kaseden biraz su al", 0, 0.48f, 0.58f),
            plan13(R.drawable.img_game_kitchen_drum, StepActionAnimation.DRUM_SPOON_TAP, "Yatay tutup boş kaseye taşı", 0, 0.56f, 0.56f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Damlarsa küçük havluyla sil", 0, 0.42f, 0.52f)
        ),
        "m23_g8" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "'En sevdiğin 3 oyuncağı getir!'", 0, 0.46f, 0.56f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'Ne renk? Nasıl ses çıkarır?'", 0, 0.50f, 0.40f),
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Üçünü minik hikayede buluştur", 0, 0.54f, 0.58f)
        ),
        "m23_g9" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Garaj için yan ve arka duvar kur", 0, 0.60f, 0.64f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Üzerine düz blokla çatı kapat", 0, 0.66f, 0.52f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Arabayı garaja sür: 'İyi akşamlar!'", 0, 0.44f, 0.58f)
        ),
        "m23_g10" to trio13(
            plan13(R.drawable.img_game_peekaboo_parent, StepActionAnimation.PEEKABOO_CURTAIN_LIFT, "'Bak, minderin arkasında!'", 0, 0.44f, 0.46f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "'Sandalyenin yanında duruyor!'", 0, 0.54f, 0.56f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "'Şimdi sen sakla, ben bulayım!'", 0, 0.48f, 0.60f)
        ),

        // ==================== 24. AY ====================
        "m24_g1" to trio13(
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "1. Etap: Çizgi ve minderden yürü", 0, 0.44f, 0.58f),
            plan13(R.drawable.img_game_cushion_climb, StepActionAnimation.CUSHION_CLIMB_HOPS, "2. Etap: Eğilip yerden topu al", 0, 0.50f, 0.62f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "3. Etap: Sepete basket at!", 0, 0.66f, 0.58f)
        ),
        "m24_g2" to trio13(
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "İki kısa kuleyi yan yana kur", 0, 0.58f, 0.64f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.RING_PEG_SLIDE, "Uzun blokla üstlerini birleştir", 0, 0.62f, 0.48f),
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.BALL_ROLL_BACK_FORTH, "Topları dev kapı altından geçir", 0, 0.44f, 0.58f)
        ),
        "m24_g3" to trio13(
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Kitaptan hayvan ve eylem seç", 0, 0.56f, 0.60f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'Kedi süt içiyor!' 3 kelimeli model", 0, 0.48f, 0.40f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "Sonraki sayfada kısa cümle kur", 0, 0.44f, 0.44f)
        ),
        "m24_g4" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "6 parçayı resmi yukarı diz", 0, 0.46f, 0.56f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.BOX_DROP_AND_OPEN, "Renklerden bulup kenarı birleştir", 0, 0.68f, 0.60f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "6 parça tamamlanınca hikayeleştir", 0, 0.50f, 0.52f)
        ),
        "m24_g5" to trio13(
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Kırmızı-mavi daire ve kare yay", 0, 0.44f, 0.58f),
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "'Kırmızı daireyi bul!' iki kural", 0, 0.56f, 0.56f),
            plan13(R.drawable.img_game_cup_stacking, StepActionAnimation.TOWER_STACK_BUILD, "Aynı şekil ve renkleri üst üste diz", 0, 0.62f, 0.62f)
        ),
        "m24_g6" to trio13(
            plan13(R.drawable.img_game_mirror_cups, StepActionAnimation.MIRROR_SPARKLE_WAVE, "Ayna önünde şapkasını kendi taksın", 0, 0.36f, 0.44f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.FABRIC_WAVE_STROKE, "Geniş çorabı parmağa geçirmeyi dene", 0, 0.48f, 0.56f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "'Ben yaptım!' diyerek alkışla", 0, 0.54f, 0.50f)
        ),
        "m24_g7" to trio13(
            plan13(R.drawable.img_step_ball_pass, StepActionAnimation.HAND_MIDLINE_MEET, "Parmakları açarak '1..5' say", 0, 0.46f, 0.50f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Sayarak 5 büyük adım at", 0, 0.42f, 0.60f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "5 kez alkış yapıp 'Bitti!' de", 0, 0.54f, 0.52f)
        ),
        "m24_g8" to trio13(
            plan13(R.drawable.img_game_book_lullaby, StepActionAnimation.BOOK_PAGE_FLIP, "Mutlu, üzgün, şaşkın kartları incele", 0, 0.56f, 0.58f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "'Şu an nasıl hissediyorsun?'", 0, 0.48f, 0.40f),
            plan13(R.drawable.img_game_mirror_cups, StepActionAnimation.MIRROR_SPARKLE_WAVE, "Seçtiği yüzü birlikte aynada yap", 0, 0.38f, 0.46f)
        ),
        "m24_g9" to trio13(
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.WHISPER_VOICE_WAVES, "'Toplayalım, sepete koyalım!' şarkısı", 0, 0.46f, 0.40f),
            plan13(R.drawable.img_game_sensory_basket, StepActionAnimation.TREASURE_BASKET_PICK, "Birlikte oyuncakları sepete taşı", 0, 0.52f, 0.58f),
            plan13(R.drawable.img_step_rattle_music, StepActionAnimation.DRUM_SPOON_TAP, "Zemin boşalınca el çakıp kutla", 0, 0.50f, 0.50f)
        ),
        "m24_g10" to trio13(
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.FACE_EYE_CONTACT, "Oynayacağı favori oyunu seçsin", 0, 0.48f, 0.38f),
            plan13(R.drawable.img_step_first_steps, StepActionAnimation.CRUISE_STEP_ALONG, "Seçtiği hareketi alkışla sergile", 0, 0.44f, 0.58f),
            plan13(R.drawable.img_game_cuddle_massage, StepActionAnimation.HEARTBEAT_CHEST_PLACE, "Ailece kocaman sarılıp kutla!", 0, 0.50f, 0.48f)
        )
    )
}
