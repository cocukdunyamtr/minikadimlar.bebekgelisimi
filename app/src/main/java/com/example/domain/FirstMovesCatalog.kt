package com.example.domain

object FirstMovesCatalog {

    const val AGE_FLEXIBILITY_NOTE =
        "Her bebeğin hareket gelişimi kendine özgüdür. Burada yer alan ay aralıkları kesin sınırlar değildir; " +
            "bebekler bazı basamakları daha erken veya birkaç ay sonra tamamlayabilir. Prematüre doğan bebeklerde " +
            "gelişim değerlendirilirken ilk 24 ay boyunca düzeltilmiş yaş dikkate alınmalıdır."

    const val CRAWLING_VARIATION_NOTE =
        "Klasik dört ayak üzerinde çapraz emekleme her bebekte görülmeyebilir. Bazı bebekler karın üstünde " +
            "sürünerek, poposu üzerinde kayarak veya emekleme aşamasını atlayıp doğrudan tutunarak ayağa " +
            "kalkarak yürümeye geçebilir; bunlar da sağlıklı gelişimin doğal çeşitlilikleri arasında yer alabilir."

    const val WALKING_NEVER_FORCE_NOTE =
        "Bebeği yürümeye zorlamayın, kollarından veya ellerinden yukarı doğru çekerek yürütmeye çalışmayın ve " +
            "yürüteç (örümcek) kullanmayın. Yürüteçler hem denge/kas koordinasyonunu doğal gelişimden uzaklaştırır " +
            "hem de ev içi düşme ve çarpma riskini artırır."

    val healthAndSafetyGuidelines: List<String> = listOf(
        "Bu modül yalnızca bilgilendirme, oyun önerisi ve ebeveyn takibi içindir; tıbbi teşhis yerine geçmez.",
        "Gelişim basamaklarında bireysel farklılıklar normaldir. Bebeğinizi başka bebeklerle kıyaslamayın.",
        "Daha önce kazandığı bir hareket becerisini kaybetmesi, belirgin vücut asimetrisi, bir kolunu veya bacağını belirgin biçimde az kullanması ya da içgüdüsel bir endişe hissetmeniz durumunda çocuk doktorunuza başvurun.",
        "Tüm hareket etkinliklerini mutlaka yetişkin gözetiminde, sert köşelerden ve küçük nesnelerden arındırılmış düz ve kaymaz bir zeminde uygulayın.",
        "Yüzüstü (tummy time) etkinlikler yalnızca bebek tamamen uyanıkken ve gözetim altındayken yapılmalıdır. Uyku sırasında bebek her zaman sırtüstü yatırılmalıdır."
    )

    val movementStages: List<MovementStageGuide> = listOf(
        MovementStageGuide(
            id = "stage_head_trunk",
            orderIndex = 1,
            title = "Baş ve gövde kontrolü",
            generalAgeRange = "Yaklaşık 0–3 ay (kesin sınır değildir)",
            minMonthHint = 0,
            maxMonthHint = 3,
            description = "Bebeğin boyun ve sırt kaslarının güçlenerek başını dik tutmaya ve gövdesini kısa süre dengede tutmaya başladığı ilk hareket aşamasıdır.",
            observableBehaviors = listOf(
                "Kucakta dik tutulurken başını kısa süre sabit tutabilir.",
                "Yüzüstü yatırıldığında başını 45° kadar yukarı kaldırabilir.",
                "Ses ve ışık yönüne doğru başını kontrollü şekilde çevirir."
            ),
            parentTips = listOf(
                "Bebek tamamen uyanıkken günde birkaç kez kısa süreli yüzüstü zamanı (tummy time) uygulayın.",
                "Kucakta taşırken baş ve omuz desteğini bebeğin kontrolüne göre nazikçe ayarlayın."
            ),
            safetyWarnings = listOf(
                "Yüzüstü pozisyon yalnızca bebek uyanıkken ve yanınızdayken yapılmalıdır; uykuda daima sırtüstü yatırın.",
                "Başını aniden geriye atmasını önlemek için omuz hizasından destekleyin."
            ),
            icon = MovementStageIcon.HEAD_CONTROL
        ),
        MovementStageGuide(
            id = "stage_tummy_push",
            orderIndex = 2,
            title = "Yüzüstü pozisyonda kollarıyla yükselme",
            generalAgeRange = "Yaklaşık 3–5 ay (kesin sınır değildir)",
            minMonthHint = 3,
            maxMonthHint = 5,
            description = "Bebek önkollarına ve ardından avuç içlerine basarak göğsünü yerden kaldırır; omuz, sırt ve gövde kasları emekleme için güçlenir.",
            observableBehaviors = listOf(
                "Önkollarının üzerinde göğsünü yerden kaldırıp çevreyi izler.",
                "Bir elini yerden kaldırıp oyuncaklara uzanmayı dener.",
                "Bacaklarını uzatıp yüzme benzeri hareketler yapabilir."
            ),
            parentTips = listOf(
                "Göz hizasında kırılmaz ayna veya yüksek kontrastlı kitap koyarak başını yukarı tutmasını teşvik edin.",
                "Sert ama yumuşak dokulu düz bir oyun matı tercih edin."
            ),
            safetyWarnings = listOf(
                "Yumuşak yatak veya puf üzerinde yüzüstü bırakmayın; düz bir zemin seçin.",
                "Bebek yorulduğunda zorlamadan sırtüstüne çevirin."
            ),
            icon = MovementStageIcon.TUMMY_PUSH
        ),
        MovementStageGuide(
            id = "stage_rolling",
            orderIndex = 3,
            title = "Dönme ve yuvarlanma",
            generalAgeRange = "Yaklaşık 4–6 ay (kesin sınır değildir)",
            minMonthHint = 4,
            maxMonthHint = 6,
            description = "Bebeğin gövde rotasyonunu keşfederek yüzüstünden sırtüstüne ve sırtüstünden yüzüstüne yuvarlanmaya başladığı dönemdir.",
            observableBehaviors = listOf(
                "Yan yatıp ayağını veya omzunu çevirerek dönme denemeleri yapar.",
                "İki yöne doğru yuvarlanarak sevdiği oyuncağa yönelir.",
                "Sırtüstü yatarken ayaklarını tutup yanlara sallanır."
            ),
            parentTips = listOf(
                "Matın sağ ve sol yanına parlak oyuncaklar yerleştirerek her iki tarafa da dönmeyi teşvik edin.",
                "Dönerken bacağını hafifçe çaprazlamasına nazikçe rehberlik edebilirsiniz."
            ),
            safetyWarnings = listOf(
                "Bu dönemden itibaren bebeği alt değiştirme masası, yatak veya koltukta asla bir saniye bile yalnız bırakmayın.",
                "Zemindeki küçük nesneleri ve sert oyuncakları kaldırın."
            ),
            icon = MovementStageIcon.ROLLING
        ),
        MovementStageGuide(
            id = "stage_sitting",
            orderIndex = 4,
            title = "Destekli ve desteksiz oturma",
            generalAgeRange = "Yaklaşık 5–8 ay (kesin sınır değildir)",
            minMonthHint = 5,
            maxMonthHint = 8,
            description = "Gövde kaslarının güçlenmesiyle önce ellerinden destek alarak (tripod duruş), ardından ellerini serbest bırakarak dengeli oturmaya geçiş aşamasıdır.",
            observableBehaviors = listOf(
                "Önce öne eğilip ellerini yere dayayarak kısa süre oturur.",
                "Gövdesini dikleştirip iki eliyle oyuncak tutmaya başlar.",
                "Otururken yana uzanan oyuncağı alıp dengesini koruyabilir."
            ),
            parentTips = listOf(
                "Otururken arkasına ve yanlarına yumuşak minderler koyarak güvenli bir çevre oluşturun.",
                "Önüne geniş ve hafif oyuncaklar yerleştirin."
            ),
            safetyWarnings = listOf(
                "Bebek henüz kendi başına dik duramıyorsa uzun süre oturma koltuklarında tutmayın.",
                "Düşme olasılığına karşı arkada sert duvar veya masa köşesi olmamasına dikkat edin."
            ),
            icon = MovementStageIcon.SITTING
        ),
        MovementStageGuide(
            id = "stage_pre_crawl",
            orderIndex = 5,
            title = "Emeklemeye hazırlık",
            generalAgeRange = "Yaklaşık 6–8 ay (kesin sınır değildir)",
            minMonthHint = 6,
            maxMonthHint = 8,
            description = "Karın üstünde eksen etrafında dönme (pivot), sürünme (komando hareketi) ve ağırlığını kollar ile bacaklar arasında aktarma dönemidir.",
            observableBehaviors = listOf(
                "Yüzüstü pozisyonda kendi etrafında daire çizerek döner.",
                "Kollarıyla kendini çekerek veya geriye doğru kayarak yer değiştirir.",
                "Bir eline yaslanıp diğer eliyle oyuncağı almaya çalışır."
            ),
            parentTips = listOf(
                "Kaygan olmayan bir oyun matında çıplak ayakla veya kaymaz çorapla hareket etmesine izin verin.",
                "Oyuncağı elinin hemen birkaç santimetre ötesine koyarak uzanma motivasyonu verin."
            ),
            safetyWarnings = listOf(
                "Zemini elektrik kabloları, priz kapakları ve küçük parçalara karşı kontrol edin.",
                "Çıplak ayak daha iyi tutuş sağladığı için kaygan çoraplardan kaçının."
            ),
            icon = MovementStageIcon.PRE_CRAWL
        ),
        MovementStageGuide(
            id = "stage_four_point",
            orderIndex = 6,
            title = "Dört ayak üzerinde durma",
            generalAgeRange = "Yaklaşık 6–9 ay (kesin sınır değildir)",
            minMonthHint = 6,
            maxMonthHint = 9,
            description = "Bebeğin elleri ve dizleri üzerinde karnını yerden kaldırarak ağırlığını dört noktaya dengelediği önemli hazırlık aşamasıdır.",
            observableBehaviors = listOf(
                "Elleri ve dizleri üzerinde karnını yerden kaldırıp birkaç saniye bekler.",
                "Dört ayak pozisyonundayken ileri ve geri hafifçe sallanır.",
                "Dizlerini büküp karın altına toplamaya çalışır."
            ),
            parentTips = listOf(
                "Bebekle yan yana dört ayak pozisyonuna geçip oyunlaştırarak taklit etmesini sağlayın.",
                "Dizlerinin rahat etmesi için ince, kaymayan bir halı veya mat kullanın."
            ),
            safetyWarnings = listOf(
                "Çok kalın veya çok kaygan örtüler ellerinin kaymasına neden olabilir; sabit mat seçin.",
                "Yanında masa veya sehpa ayağı gibi sert yüzeyleri yumuşak koruyucuyla kapatın."
            ),
            icon = MovementStageIcon.FOUR_POINT,
            linkedMilestone = MovementMilestoneType.FOUR_POINT_STANCE
        ),
        MovementStageGuide(
            id = "stage_rocking_shift",
            orderIndex = 7,
            title = "İleri ve geri hareket etme",
            generalAgeRange = "Yaklaşık 7–9 ay (kesin sınır değildir)",
            minMonthHint = 7,
            maxMonthHint = 9,
            description = "Bebek dört ayak pozisyonunda denge kurmayı öğrenirken önce kollarıyla iterek geriye doğru kayabilir; ardından ağırlığını öne vererek ileri hamleleri dener.",
            observableBehaviors = listOf(
                "Dört ayak duruşunda öne-arkaya ritmik şekilde yaylanır.",
                "İleri gitmek isterken yanlışlıkla geri geri kayabilir.",
                "Karın üstünde sürünme ile dört ayak hareketini dönüşümlü kullanabilir."
            ),
            parentTips = listOf(
                "Geri geri gittiğinde koltuk altına veya arkasına sıkışmaması için açık alan bırakın.",
                "Önüne sevdiği bir oyuncağı yerleştirip seslenerek ileri yönelmesini destekleyin."
            ),
            safetyWarnings = listOf(
                "Merdiven başları, balkon kapıları ve alçak cam sehpa çevreleri güvenlik kapısı/bariyeri ile korunmalıdır.",
                "Geri kayarken başını sert objelere çarpmaması için etrafı sadeleştirin."
            ),
            icon = MovementStageIcon.ROCKING_SHIFT
        ),
        MovementStageGuide(
            id = "stage_crawling",
            orderIndex = 8,
            title = "Emekleme",
            generalAgeRange = "Yaklaşık 7–10 ay (kesin sınır değildir)",
            minMonthHint = 7,
            maxMonthHint = 10,
            description = "Sağ kol–sol diz ve sol kol–sağ diz uyumuyla (veya kendi özgün stiliyle) ileri doğru bağımsız yer değiştirme dönemidir. Klasik emekleme her bebekte görülmeyebilir.",
            observableBehaviors = listOf(
                "İleri doğru hedefe odaklanıp odanın içinde hareket eder.",
                "Alçak minderlerin üzerinden tırmanıp geçebilir.",
                "Emeklerken durup oturma pozisyonuna geçebilir."
            ),
            parentTips = listOf(
                "Kumaş tüneller, yumuşak yastıklar ve karşılıklı 'bana gel' oyunlarıyla keyifli parkurlar hazırlayın.",
                "Her bebek klasik çapraz emeklemeyebilir; sürünme veya popo kayması da normal çeşitlilik olabilir."
            ),
            safetyWarnings = listOf(
                "Ev içi güvenlik düzenini bebek göz hizasından kontrol edin (priz, kablo, çekmece kilidi, saksı, deterjan).",
                "Sıcak içecek ve masa örtüsü gibi çekilebilecek riskleri ortadan kaldırın."
            ),
            icon = MovementStageIcon.CRAWLING,
            linkedMilestone = MovementMilestoneType.FIRST_FORWARD_CRAWL
        ),
        MovementStageGuide(
            id = "stage_pull_stand",
            orderIndex = 9,
            title = "Tutunarak ayağa kalkma",
            generalAgeRange = "Yaklaşık 8–11 ay (kesin sınır değildir)",
            minMonthHint = 8,
            maxMonthHint = 11,
            description = "Bebeğin alçak ve sağlam mobilyalardan destek alarak önce dizlerinin üstüne, ardından ayaklarının üzerine yükseldiği aşamadır.",
            observableBehaviors = listOf(
                "Kanepe veya alçak sehpaya tutunup bacak gücüyle yukarı kalkar.",
                "Ayakta iken ellerini bırakmadan dizlerini büküp çömelmeyi dener.",
                "Yerden oturmaya geri inerken zaman zaman poposunun üstüne düşebilir."
            ),
            parentTips = listOf(
                "Sağlam ve devrilmeyecek alçak mobilya üzerine sevdiği oyuncağı koyarak yukarı uzanmasını teşvik edin.",
                "Aşağı nasıl güvenli oturacağını öğretmek için dizlerini bükmesine nazikçe rehberlik edin."
            ),
            safetyWarnings = listOf(
                "Kitaplık, TV ünitesi ve çekmeceli dolapları mutlaka duvara sabitleyin.",
                "Bebek ayaklarının üzerinde dengede durmayı kendisi yönetmelidir; kollarından çekerek kaldırmayın."
            ),
            icon = MovementStageIcon.PULL_STAND,
            linkedMilestone = MovementMilestoneType.PULL_TO_STAND
        ),
        MovementStageGuide(
            id = "stage_cruising",
            orderIndex = 10,
            title = "Mobilyalara tutunarak yan adım atma",
            generalAgeRange = "Yaklaşık 9–12 ay (kesin sınır değildir)",
            minMonthHint = 9,
            maxMonthHint = 12,
            description = "Bebek kanepe veya masa kenarına tutunarak yan yan adımlar atar; kalça yan kasları ve ayak bileği dengesi yürüme için hazırlanır.",
            observableBehaviors = listOf(
                "Kanepe boyunca sağa ve sola yan adımlarla ilerler.",
                "İki mobilya arasındaki kısa boşlukta bir elini uzatarak geçmeyi dener.",
                "Ayakta iken tek elini bırakıp oyuncağı tutabilir."
            ),
            parentTips = listOf(
                "Mobilya üzerine iki adım yana sevdiği oyuncağı koyup her iki yöne de adım atmasını sağlayın.",
                "Ev içinde ayak tabanının zemini hissetmesi için çıplak ayakla veya kaymaz tabanlı çorapla çalışın."
            ),
            safetyWarnings = listOf(
                "Mobilyaların sivri köşelerine koruyucu bant takın.",
                "Tekerlekli sehpa veya hafif tabure gibi kayabilecek eşyalara tutunmasını önleyin."
            ),
            icon = MovementStageIcon.CRUISING,
            linkedMilestone = MovementMilestoneType.CRUISE_FURNITURE
        ),
        MovementStageGuide(
            id = "stage_stand_solo",
            orderIndex = 11,
            title = "Desteksiz ayakta durma",
            generalAgeRange = "Yaklaşık 10–13 ay (kesin sınır değildir)",
            minMonthHint = 10,
            maxMonthHint = 13,
            description = "Bebeğin tutunduğu yerden ellerini kısa süreliğine bırakıp kendi ayakları üzerinde dengede durabildiği heyecan verici aşamadır.",
            observableBehaviors = listOf(
                "İki elinde bir oyuncak tutarken birkaç saniye desteksiz ayakta kalır.",
                "Kollarını yana açarak ağırlık merkezini dengeler.",
                "Dengesi bozulduğunda kontrollü şekilde çömelip oturabilir."
            ),
            parentTips = listOf(
                "İki elini meşgul edecek hafif, yumuşak bir top veya bez vererek farkında olmadan denge kurmasını destekleyin.",
                "Sakin ve gülümseyen bir ses tonuyla güven verin; düşerse panik olmadan rahatlatın."
            ),
            safetyWarnings = listOf(
                "Çevrede sert oyuncak yığınları ve kaygan kilimler olmamalıdır.",
                "Yürüteç (örümcek) veya zıplatıcılar denge gelişimini olumsuz etkileyebileceğinden önerilmez."
            ),
            icon = MovementStageIcon.STAND_SOLO,
            linkedMilestone = MovementMilestoneType.STAND_UNSUPPORTED
        ),
        MovementStageGuide(
            id = "stage_first_steps",
            orderIndex = 12,
            title = "İlk bağımsız adımlar",
            generalAgeRange = "Yaklaşık 11–15 ay (kesin sınır değildir)",
            minMonthHint = 11,
            maxMonthHint = 15,
            description = "Bebeğin kısa bir mesafede desteksiz 1–3 adım atıp ebeveynin kollarına veya güvenli bir hedefe ulaştığı dönemdir.",
            observableBehaviors = listOf(
                "Bacakları hafif açık ve kolları dengede yukarıda 1–3 kısa adım atar.",
                "İki ebeveyn arasında kısa mesafede yürümeyi dener.",
                "Hızlı heyecanla öne doğru adım atıp güvenli oturmaya geçer."
            ),
            parentTips = listOf(
                "Bebekten 1–2 adım uzakta diz çöküp kollarınızı açarak davet edin.",
                "İlk denemeleri heyecanla ama baskı kurmadan kutlayın; yorulunca mola verin."
            ),
            safetyWarnings = listOf(
                "Kollarından yukarı çekerek yürütmeye çalışmayın; omuz ve dirsek eklemlerini zorlayabilirsiniz.",
                "Ev içinde ayakkabı giydirmek yerine çıplak ayak tercih edin."
            ),
            icon = MovementStageIcon.FIRST_STEPS,
            linkedMilestone = MovementMilestoneType.FIRST_INDEPENDENT_STEP
        ),
        MovementStageGuide(
            id = "stage_independent_walk",
            orderIndex = 13,
            title = "Bağımsız yürüme",
            generalAgeRange = "Yaklaşık 12–18 ay (kesin sınır değildir)",
            minMonthHint = 12,
            maxMonthHint = 18,
            description = "Bebeğin oda içinde durup yön değiştirebildiği, yerden oyuncak almak için eğilip tekrar doğrulabildiği olgunlaşan yürüme dönemidir.",
            observableBehaviors = listOf(
                "Oda boyunca durmadan ve düşmeden uzun yürüyüşler yapar.",
                "Yürürken elinde sevdiği küçük bir oyuncağı taşır.",
                "Durup çömelerek yerden nesne alır ve ellerinden destek almadan kalkar."
            ),
            parentTips = listOf(
                "Farklı dokularda (halı, düz zemin, çim) güvenli yürüyüş fırsatları sunun.",
                "Dış mekanda ise ayağı sıkmayan, esnek tabanlı ilk adım ayakkabısı seçin."
            ),
            safetyWarnings = listOf(
                "Artık daha hızlı hareket edebildiği için kapı, mutfak ve balkon güvenliğini her an gözden geçirin.",
                "18 ay civarında hiç adım atma veya belirgin asimetri gözlemlerseniz çocuk doktorunuza danışın."
            ),
            icon = MovementStageIcon.INDEPENDENT_WALK,
            linkedMilestone = MovementMilestoneType.INDEPENDENT_WALKING
        )
    )

    val crawlingGuideTopics: List<CrawlingGuideTopic> = listOf(
        CrawlingGuideTopic(
            id = "crawl_what",
            orderIndex = 1,
            title = "Emekleme nedir?",
            summary = "Bebeğin elleri, kolları, gövdesi ve bacaklarını koordineli kullanarak yerçekimine karşı ilk kez özgürce yer değiştirdiği motor gelişim sürecidir.",
            details = listOf(
                "Genellikle 6–10 ay arasında görülse de başlangıç zamanı bebekten bebeğe geniş bir aralıkta değişebilir.",
                "Sadece fiziksel bir hareket değil; bebeğin dünyayı kendi kararıyla keşfetmeye başladığı ilk bağımsızlık adımıdır."
            )
        ),
        CrawlingGuideTopic(
            id = "crawl_signs",
            orderIndex = 2,
            title = "Emekleme öncesi belirtiler",
            summary = "Bebek emeklemeye hazır olduğunda vücuduyla pek çok küçük ipucu verir.",
            details = listOf(
                "Yüzüstü yatarken kollarıyla göğsünü yerden iyice kaldırması ve ellerine basması.",
                "Karın üstünde kendi etrafında daire çizerek oyuncaklara yönelmesi.",
                "Otururken öne veya yanlara uzanıp yere elleriyle yaslanması.",
                "Sırtüstü ve yüzüstü arasında kolayca yuvarlanabilmesi."
            )
        ),
        CrawlingGuideTopic(
            id = "crawl_four_point",
            orderIndex = 3,
            title = "Dört ayak pozisyonuna geçiş",
            summary = "Oturma veya yüzüstü pozisyondan eller ve dizler üzerine yükselme, emeklemenin en temel köprüsüdür.",
            details = listOf(
                "Bebek önce ellerinin ve dizlerinin üzerinde sabit durmayı deneyimler, ardından ileri-geri sallanarak (rocking) denge merkezini test eder.",
                "Bu sallanma hareketi omuz, el bileği ve kalça eklemlerine proprioseptif (derin duyu) geri bildirim sağlar."
            )
        ),
        CrawlingGuideTopic(
            id = "crawl_backward",
            orderIndex = 4,
            title = "Geri geri emekleme",
            summary = "Birçok bebek ileri gitmeye çalışırken önce geriye doğru hareket eder; bu tamamen normal bir öğrenme aşamasıdır.",
            details = listOf(
                "Kol ve omuz kasları çoğu zaman bacak kaslarından daha önce güçlendiği için bebek ileri hamle yaparken kendini geriye iter.",
                "Geriye kayması hedeften uzaklaşmasına yol açsa da birkaç hafta içinde bacak itişi güçlenince yön ileri döner."
            )
        ),
        CrawlingGuideTopic(
            id = "crawl_belly",
            orderIndex = 5,
            title = "Karın üzerinde sürünme",
            summary = "Komando sürünmesi olarak da bilinen karın yerde iken kollar ve bacaklarla ilerleme biçimidir.",
            details = listOf(
                "Bebek göbeğini henüz yerden kaldırmadan önkollarıyla kendini çekip ayak başparmaklarıyla yeri iterek şaşırtıcı derecede hızlı ilerleyebilir.",
                "Bazı bebekler haftalarca karın üstünde süründükten sonra dört ayak emeklemeye geçer, bazıları doğrudan ayağa kalkmaya yönelir."
            )
        ),
        CrawlingGuideTopic(
            id = "crawl_classic",
            orderIndex = 6,
            title = "Klasik emekleme",
            summary = "Sağ kol ile sol dizin, sol kol ile sağ dizin eşzamanlı ve ritmik biçimde ileri uzatıldığı çapraz emekleme modelidir.",
            details = listOf(
                "Beynin sağ ve sol yarımküreleri arasında yoğun sinirsel iletişim (korpus kallozum aktivasyonu) gerektirir.",
                "Düzgün ağırlık aktarımı, ritmik nefes ve el-göz koordinasyonunu mükemmel şekilde çalıştırır."
            )
        ),
        CrawlingGuideTopic(
            id = "crawl_variations",
            orderIndex = 7,
            title = "Farklı hareket biçimleri",
            summary = "Her bebek kendi vücut yapısına ve mizacına göre farklı hareket yolları seçebilir.",
            details = listOf(
                "Popo üzerinde kayma: Oturma pozisyonunda bir veya iki bacağı büküp elleriyle kendini öne çekerek ilerleme.",
                "Ayı yürüyüşü: Dizleri yerden kaldırıp eller ve ayak tabanları üzerinde yürüme.",
                "Yuvarlanarak ulaşma: Hedefe art arda yuvarlanarak gitme.",
                "Emeklemeden yürüme: Bazı bebekler emekleme aşamasını atlayıp tutunarak kalkmaya ve doğrudan yürümeye geçebilir."
            ),
            highlightNote = CRAWLING_VARIATION_NOTE
        ),
        CrawlingGuideTopic(
            id = "crawl_benefits",
            orderIndex = 8,
            title = "Emeklemenin kas, denge ve koordinasyon gelişimine katkıları",
            summary = "Yerde geçirilen aktif hareket zamanı bebeğin tüm bedenini ve duyularını bütüncül olarak geliştirir.",
            details = listOf(
                "Kas gücü: Omuz kuşağı, sırt, karın (core), kalça ve el bileği kaslarını güçlendirir.",
                "Denge ve derin duyu: Ağırlığı sağdan sola ve önden arkaya aktarmayı öğreterek yürümeye zemin hazırlar.",
                "El-göz koordinasyonu ve görsel algı: Yakın el hareketinden uzak hedefe odaklanmayı (derinlik algısı) geliştirir.",
                "İnce motor hazırlığı: Avuç içlerine yük bindirmek ileride kalem tutma ve kaşık kullanma kaslarını destekler."
            )
        )
    )

    val crawlingGames: List<MovementGameGuide> = listOf(
        MovementGameGuide(
            id = "crawl_1",
            domain = MovementDomain.CRAWLING,
            orderIndex = 1,
            title = "Sevdiğim Oyuncağa Ulaş",
            description = "Bebeğin görüş ve ulaşma sınırının hemen ötesine konulan oyuncakla ileri hamle motivasyonu sağlayan temel oyun.",
            purpose = "Yüzüstü ve emekleme başlangıcında öne uzanma, gövde ağırlığını aktarma ve hedefe doğru ilerleme isteğini destekler.",
            suitableStage = "Emeklemeye hazırlık / Karın üstünde sürünme / Dört ayak",
            minMonth = 5,
            maxMonth = 9,
            materials = listOf("Kaymaz oyun matı", "Bebeğin sevdiği sesli veya parlak bir oyuncak"),
            durationMinutes = 6,
            steps = listOf(
                "Bebeği uyanık ve keyifliyken düz, kaymaz matın üzerine yüzüstü yerleştirin.",
                "Sevdiği oyuncağı elinin yaklaşık 15–25 cm önüne koyun ve seslenerek dikkatini çekin.",
                "Öne doğru hafifçe kaydığında veya elleriyle uzandığında oyuncağa ulaşmasına izin verip başarısını gülümseyerek kutlayın."
            ),
            safetyWarnings = listOf(
                "Yüzüstü etkinlikler yalnızca bebek tamamen uyanıkken ve gözetim altında yapılmalıdır.",
                "Oyuncağı çok uzağa koyup bebeğin yorulmasına veya hevesinin kırılmasına neden olmayın."
            )
        ),
        MovementGameGuide(
            id = "crawl_2",
            domain = MovementDomain.CRAWLING,
            orderIndex = 2,
            title = "Yumuşak Minderlerle Keşif",
            description = "Yerde oluşturulan alçak ve yumuşak yastık basamakları sayesinde diz, kalça ve kol koordinasyonunu güçlendiren mini parkur.",
            purpose = "Farklı yüksekliklerde diz çekme, engel aşma ve derin duyu (denge) gelişimini teşvik eder.",
            suitableStage = "Dört ayak üzerinde durma / İleri emekleme",
            minMonth = 7,
            maxMonth = 11,
            materials = listOf("2–3 adet ince sertlikte koltuk minderi veya katlı battaniye", "Güvenli bir bez top"),
            durationMinutes = 8,
            steps = listOf(
                "Oyun matının üzerine kaymayacak şekilde 1–2 alçak minder yan yana yerleştirin.",
                "Minderlerin öbür ucuna renkli bir oyuncak koyarak bebeği yanından yönlendirin.",
                "Minderin üzerine çıkıp ağırlığını aktarırken ellerini ve dizlerini nasıl kullandığını gözetleyip destekleyici sözlerle eşlik edin."
            ),
            safetyWarnings = listOf(
                "Minderler çok yumuşak veya kabarık olmamalıdır; bebeğin yüzünün gömülme riski olmayan alçak minderler seçin.",
                "Parkur boyunca yakın mesafede gözetimde kalın."
            )
        ),
        MovementGameGuide(
            id = "crawl_3",
            domain = MovementDomain.CRAWLING,
            orderIndex = 3,
            title = "Oyuncağı Takip Et",
            description = "Yavaşça yuvarlanan yumuşak bir topun veya çekmeli oyuncağın peşinden yön değiştirerek emekleme oyunu.",
            purpose = "Baş-göz takibi, yön değiştirme (sağa/sola dönüş) ve ritmik ileri emekleme koordinasyonunu geliştirir.",
            suitableStage = "İleri ve geri hareket / Emekleme",
            minMonth = 7,
            maxMonth = 11,
            materials = listOf("Yumuşak dokulu bez top veya büyük yuvarlak çıngırak"),
            durationMinutes = 7,
            steps = listOf(
                "Bebek dört ayak veya yüzüstü pozisyondayken topu göz hizasında yavaşça 30–40 cm öteye yuvarlayın.",
                "'Bak top gidiyor!' diyerek neşeli bir sesle işaret edin ve bebeğin takip etmesini bekleyin.",
                "Bebek topa yaklaştığında küçük bir duraklama yapıp yakalamasına ve eline almasına fırsat tanıyın."
            ),
            safetyWarnings = listOf(
                "Küçük veya boğazına kaçabilecek boyutta sert toplar yerine bebek elinden büyük yumuşak toplar kullanın.",
                "Topun masa altı veya sert eşya köşesine gitmemesine dikkat edin."
            )
        ),
        MovementGameGuide(
            id = "crawl_4",
            domain = MovementDomain.CRAWLING,
            orderIndex = 4,
            title = "Tünelden Geçiş Oyunu",
            description = "İki sandalye üzerine gerilen nefes alabilen ince örtü ile kurulan ev yapımı mini keşif tüneli.",
            purpose = "Mekân algısı, ileri emekleme dayanıklılığı ve karşı uçta ebeveyni görme heyecanıyla nesne sürekliliğini destekler.",
            suitableStage = "Emekleme",
            minMonth = 8,
            maxMonth = 12,
            materials = listOf("2 sabit sandalye (veya koltuk kenarı)", "Hafif, nefes alabilen pamuklu çarşaf/müslin", "Yumuşak mat"),
            durationMinutes = 8,
            steps = listOf(
                "Kaymaz matın üzerine sağlam sandalyeleri aralıklı yerleştirip üstüne ışığı geçiren ince bir örtü serin.",
                "Siz tünelin karşı ucuna yere oturun ve eğilip 'Ce-ee, buradayım!' diyerek bebeğe seslenin.",
                "Bebek tünelin içinden emekleyerek yanınıza geldiğinde onu neşeli bir sarılışla karşılayın."
            ),
            safetyWarnings = listOf(
                "Sandalyelerin devrilmeyecek kadar dengeli olduğundan ve tünelin hava aldığından emin olun.",
                "Karanlık ve ağır örtüler kullanmayın; bebeğin kaygılanması hâlinde oyunu sonlandırın."
            )
        ),
        MovementGameGuide(
            id = "crawl_5",
            domain = MovementDomain.CRAWLING,
            orderIndex = 5,
            title = "Anneye ve Babaya Ulaş",
            description = "Anne ve babanın (veya iki aile üyesinin) yerde karşılıklı oturarak bebeği sevgiyle çağırdığı bağlanma ve hareket oyunu.",
            purpose = "Sosyal motivasyonla ileri emekleme hızını, yönelme becerisini ve güvenli bağlanmayı güçlendirir.",
            suitableStage = "İleri hareket / Emekleme",
            minMonth = 7,
            maxMonth = 12,
            materials = listOf("Geniş halı veya güvenli oyun matı"),
            durationMinutes = 8,
            steps = listOf(
                "Anne ve baba yerde bebeğin 1–1,5 metre karşısında diz çöküp veya bağdaş kurup oturur.",
                "Sırayla kollarınızı açıp bebeğin adını sevgiyle söyleyerek 'Gel bakalım!' diye davet edin.",
                "Bebek bir ebeveyne ulaştığında kısa bir kucaklaşma ve gülüşme sonrası diğer tarafa yönlendirin."
            ),
            safetyWarnings = listOf(
                "Zemin tamamen düz ve oyuncak kalabalığından arındırılmış olmalıdır.",
                "Bebek yorulduğunda veya durup oturmak istediğinde oyun temposunu hemen yavaşlatın."
            )
        ),
        MovementGameGuide(
            id = "crawl_6",
            domain = MovementDomain.CRAWLING,
            orderIndex = 6,
            title = "Dört Ayak Pozisyonu Oyunu",
            description = "Bebeğin elleri ve dizleri üzerinde dengede kalmasını destekleyen hafif gövde-rulo destekli oyun.",
            purpose = "Karın, sırt ve kalça kaslarını aktive ederek dört ayak üzerinde sallanma (rocking) refleksini destekler.",
            suitableStage = "Emeklemeye hazırlık / Dört ayak üzerinde durma",
            minMonth = 6,
            maxMonth = 9,
            materials = listOf("Yumuşak mat", "İnce rulo yapılmış havlu (isteğe bağlı)", "Renkli halka"),
            durationMinutes = 5,
            steps = listOf(
                "Bebeği dizleri kalça hizasında bükülü, elleri omuz altında açık olacak şekilde matın üzerine nazikçe getirin.",
                "İsterseniz karnının altından elinizle veya ince rulo havluyla çok hafif destek vererek önüne renkli bir halka koyun.",
                "Bebek ileri-geri sallanmaya başladığında 'İleri, geri, hop!' diyerek ritimle teşvik edin."
            ),
            safetyWarnings = listOf(
                "Bebeği zorla pozisyonda tutmayın; ağladığında veya bacaklarını uzattığında hemen dinlenmeye alın.",
                "Daima yumuşak ama kaymayan bir yüzeyde oynayın."
            )
        ),
        MovementGameGuide(
            id = "crawl_7",
            domain = MovementDomain.CRAWLING,
            orderIndex = 7,
            title = "Oyuncaklarla Ağırlık Aktarma",
            description = "Bebek dört ayak veya oturma duruşundayken tek elini kaldırıp yüksekteki ya da yandaki oyuncağa dokunduğu denge oyunu.",
            purpose = "Tek kola ve gövdeye ağırlık aktarabilme becerisini geliştirerek emekleme sırasında adım atmaya zemin hazırlar.",
            suitableStage = "Dört ayak üzerinde durma / Oturma dengesi",
            minMonth = 6,
            maxMonth = 10,
            materials = listOf("Alçak yastık", "2–3 büyük ve hafif küp veya peluş"),
            durationMinutes = 6,
            steps = listOf(
                "Bebek dört ayak veya destekli oturma duruşundayken alçak bir minderin üzerine hafif bir küp yerleştirin.",
                "Önce sağ el tarafında, sonra sol el tarafında oyuncağı göstererek tek eliyle uzanmasını bekleyin.",
                "Bir el yerdeyken diğer elin havaya kalktığı o denge anını alkışlayıp övün."
            ),
            safetyWarnings = listOf(
                "Yana devrilme ihtimaline karşı etrafı yumuşak minderlerle destekleyin.",
                "Sert ve köşeli oyuncaklar kullanmayın."
            )
        ),
        MovementGameGuide(
            id = "crawl_8",
            domain = MovementDomain.CRAWLING,
            orderIndex = 8,
            title = "Yüzüstü Keşif Zamanı",
            description = "Kırılmaz ayna, dokulu bez kitap ve parlak oyuncaklarla zenginleştirilmiş günlük karın üstü güçlenme zamanı.",
            purpose = "Boyun, omuz, kol ve sırt kaslarını güçlendirerek sonraki tüm dönme ve emekleme aşamalarına temel oluşturur.",
            suitableStage = "Baş-gövde kontrolü / Yüzüstü yükselme / Emeklemeye hazırlık",
            minMonth = 1,
            maxMonth = 7,
            materials = listOf("Düz oyun matı", "Kırılmaz bebek aynası", "Hışırtılı bez kitap"),
            durationMinutes = 5,
            steps = listOf(
                "Bebeğin tamamen uyanık olduğu sakin bir zamanda matın üzerine yüzüstü yatırın.",
                "Önüne yaklaşık 25 cm mesafeye kırılmaz ayna veya renkli bez kitap açın, siz de yüz hizasına uzanın.",
                "Kendi görüntüsüne bakıp önkollarına yükselirken sesli anlatım yapın; yorulma sinyali verirse sırtüstüne çevirin."
            ),
            safetyWarnings = listOf(
                "Yüzüstü etkinlik kesinlikle yalnızca bebek uyanıkken ve bir yetişkinin gözü önündeyken uygulanmalıdır.",
                "Uyku zamanı geldiğinde bebeği mutlaka sırtüstü yatırın."
            )
        )
    )

    val walkingStages: List<WalkingStageTopic> = listOf(
        WalkingStageTopic(
            id = "walk_stage_prep",
            orderIndex = 1,
            title = "Yürümeye hazırlık",
            ageContext = "Genellikle 8–11 ay civarı (kesin sınır değildir)",
            description = "Bebeğin gövde dengesini oturma ve emekleme sırasında olgunlaştırdığı, ayak tabanlarını yere basmaktan keyif almaya başladığı hazırlık sürecidir.",
            whatParentsCanDo = listOf(
                "Ev içinde kaymaz düz zeminde çıplak ayakla hareket etmesine olanak tanıyın.",
                "Otururken, diz üstünde dururken ve emeklerken geniş güvenli alan sunun."
            ),
            whatToAvoid = listOf(
                "Bebeği henüz hazır değilken kollarından tutup ayakta zıplatmaktan veya yürütmeye çalışmaktan kaçının.",
                "Yürüteç (örümcek) kullanmayın."
            )
        ),
        WalkingStageTopic(
            id = "walk_stage_pull",
            orderIndex = 2,
            title = "Destekli ayağa kalkma",
            ageContext = "Genellikle 8–11 ay civarı",
            description = "Bebek elleriyle sağlam bir mobilyaya tutunarak bacaklarını sırayla öne getirir ve kendini dik pozisyona taşır.",
            whatParentsCanDo = listOf(
                "Alçak kanepe veya sabit puf üzerine ilgisini çeken büyük bir oyuncak koyun.",
                "Yorulunca dizlerini büküp oturmayı öğrenebilmesi için yanında sakin rehberlik edin."
            ),
            whatToAvoid = listOf(
                "Çekmeceli veya devrilme riski taşıyan sabitlenmemiş mobilyalara tutunmasına izin vermeyin.",
                "Bebeği sürekli siz kucaklayıp ayağa dikmeyin; kendi çabasıyla kalkmayı deneyimlesin."
            )
        ),
        WalkingStageTopic(
            id = "walk_stage_cruise_mob",
            orderIndex = 3,
            title = "Mobilyalara tutunarak ilerleme",
            ageContext = "Genellikle 9–12 ay civarı",
            description = "Tutunduğu mobilya kenarı boyunca bir elini kaydırıp ardından ayaklarını yana doğru hareket ettirerek ilerleme sürecidir.",
            whatParentsCanDo = listOf(
                "Güvenli ve köşeleri yumuşatılmış bir kanepe kenarı oluşturun.",
                "Tutunduğu yüzeyin birkaç adım yanına oturup gülümseyerek çağırın."
            ),
            whatToAvoid = listOf(
                "Hareket etmesini engellemek için bütün gün oyun parkında veya mama sandalyesinde bekletmeyin.",
                "Sivri sehpa ve cam eşya çevrelerini korumasız bırakmayın."
            )
        ),
        WalkingStageTopic(
            id = "walk_stage_sidestep",
            orderIndex = 4,
            title = "Yan adımlama",
            ageContext = "Genellikle 9–12 ay civarı",
            description = "Kalça yan kaslarını ve bacak ağırlık aktarımını güçlendiren sağa ve sola yan yürüme dönemidir.",
            whatParentsCanDo = listOf(
                "Hem sağ tarafa hem sol tarafa oyuncak koyarak her iki yönü eşit çalıştırın.",
                "İki sabit koltuk arası kısa mesafede (el uzatabileceği kadar yakın) geçiş denemelerine alan açın."
            ),
            whatToAvoid = listOf(
                "Bebek tek bir elinden çekilerek hızlı yürütülmemelidir.",
                "Kaygan çorap veya sert tabanlı ev ayakkabısı giydirmeyin."
            )
        ),
        WalkingStageTopic(
            id = "walk_stage_balance",
            orderIndex = 5,
            title = "Dengede durma",
            ageContext = "Genellikle 10–13 ay civarı",
            description = "Bebek tutunurken tek elini bırakır, gövdesini döndürür ve ağırlık merkezini ayak tabanları üzerinde kontrol etmeyi keşfeder.",
            whatParentsCanDo = listOf(
                "Ayakta tutunurken arkadaki veya yandaki oyuncak için başını çevirmesini sağlayan oyunlar oynayın.",
                "Sırtüstü veya oturmaya düşerse sakin bir gülümsemeyle güven verin."
            ),
            whatToAvoid = listOf(
                "Düşme korkusuyla sürekli arkasından koltuk altından tutarak kendi denge refleksini engellemeyin.",
                "Yerde dağınık sert oyuncaklar bırakmayın."
            )
        ),
        WalkingStageTopic(
            id = "walk_stage_squat",
            orderIndex = 6,
            title = "Eğilip tekrar doğrulma",
            ageContext = "Genellikle 10–14 ay civarı",
            description = "Ayakta tutunurken dizlerini büküp yerden oyuncağı alma ve yeniden yukarı kalkma becerisidir; diz ve kalça kontrolünü zirveye taşır.",
            whatParentsCanDo = listOf(
                "Mobilyaya tutunurken ayak ucunun biraz önüne hafif bir oyuncak bırakın.",
                "Çömelip aldığında coşkuyla alkışlayın."
            ),
            whatToAvoid = listOf(
                "Her düşen oyuncağı hemen yerden alıp eline vermeyin; güvenli biçimde çömelip almasına fırsat tanıyın.",
                "Bebeği belinden veya kollarından yukarı doğru çekmeyin."
            )
        ),
        WalkingStageTopic(
            id = "walk_stage_stand_free",
            orderIndex = 7,
            title = "Desteksiz ayakta durma",
            ageContext = "Genellikle 10–14 ay civarı",
            description = "Tutunduğu desteği bırakarak birkaç saniyeden yarım dakikaya uzanan sürede kendi başına dik kalabildiği aşamadır.",
            whatParentsCanDo = listOf(
                "Eline iki eliyle tutabileceği hafif bir peluş veya top verin; tutunma yerine kendi dengesine odaklanır.",
                "Göz hizasında bekleyip sıcak bir gülümsemeyle cesaretlendirin."
            ),
            whatToAvoid = listOf(
                "Başarısız denemelerde hayal kırıklığı ifadesi göstermeyin.",
                "Başka çocuklarla yaş kıyaslaması yapıp bebeği ayakta kalmaya zorlamayın."
            )
        ),
        WalkingStageTopic(
            id = "walk_stage_first",
            orderIndex = 8,
            title = "İlk adımlar",
            ageContext = "Genellikle 11–15 ay civarı",
            description = "Bebek kendi cesaretiyle ellerini bırakıp 1–3 kısa adım atar; kolları genellikle yukarıda denge pozisyonundadır.",
            whatParentsCanDo = listOf(
                "1–2 adım mesafede diz çöküp kollarınızı açarak güvenli varış noktası olun.",
                "Kısa ve keyifli oyunlarla teşvik edin; ayakları çıplak olsun."
            ),
            whatToAvoid = listOf(
                "Kesinlikle kollarından veya bileklerinden yukarı çekerek yürütmeye çalışmayın.",
                "Yürüteç veya askılı yürüme kayışlarına güvenip doğal dengeyi bozmayın."
            )
        ),
        WalkingStageTopic(
            id = "walk_stage_indep",
            orderIndex = 9,
            title = "Bağımsız yürüme",
            ageContext = "Genellikle 12–18 ay civarı",
            description = "Adımlar birbirine bağlanır, kollar yavaşça yanlara iner ve bebek ev içinde istediği yöne güvenle yürümeye başlar.",
            whatParentsCanDo = listOf(
                "Ev içi tehlikeleri yeniden gözden geçirip güvenli yürüyüş alanları oluşturun.",
                "Müzikli dans ve kısa yürü-getir oyunlarıyla dayanıklılığı destekleyin."
            ),
            whatToAvoid = listOf(
                "Ev içinde sert ve dar ayakkabılar giydirmeyin; ayak kasları doğal zemini hissetmelidir.",
                "Yürürken belirgin topallama, tek ayağı sürekli sürükleme veya 18 ay sonrası adım atmama varsa doktor kontrolünü geciktirmeyin."
            )
        )
    )

    val walkingGames: List<MovementGameGuide> = listOf(
        MovementGameGuide(
            id = "walk_1",
            domain = MovementDomain.WALKING,
            orderIndex = 1,
            title = "Anneye Doğru Bir Adım",
            description = "Bebeğin ayakta desteksiz durduğu veya tutunduğu noktadan sadece 1–2 adım mesafede anne kucağına doğru küçük adım denemesi.",
            purpose = "İlk bağımsız adım cesaretini ve güvenli varış noktasına yönelme dengesini destekler.",
            suitableStage = "Desteksiz ayakta durma / İlk adımlar",
            minMonth = 10,
            maxMonth = 16,
            materials = listOf("Kaymaz zemin veya düz halı"),
            durationMinutes = 5,
            steps = listOf(
                "Bebek alçak bir koltuğa tutunurken veya ayakta dik dururken 1–2 adım önüne diz çökün.",
                "Göz hizasında gülümseyerek kollarınızı açın ve 'Hadi annenin kucağına!' diye seslenin.",
                "Attığı her minik adımı ya da öne uzanma denemesini sıcak bir sarılışla kutlayın; kollarından çekmeyin."
            ),
            safetyWarnings = listOf(
                "Bebeği yürümeye zorlamayın; isteksizse hemen oturarak oynanan bir oyuna geçin.",
                "Arkasında ve yanında sert eşya köşeleri olmamalıdır."
            )
        ),
        MovementGameGuide(
            id = "walk_2",
            domain = MovementDomain.WALKING,
            orderIndex = 2,
            title = "Babaya Ulaş",
            description = "Baba ile anne (veya iki aile üyesi) arasında sadece 2 adımlık yakın mesafede oynanan güvenli gidiş-geliş oyunu.",
            purpose = "Adım geçişi, yönelme ve kısa mesafede denge kurma becerilerini eğlenceli hale getirir.",
            suitableStage = "İlk adımlar / Bağımsız yürüme",
            minMonth = 11,
            maxMonth = 16,
            materials = listOf("Düz halı veya geniş oyun matı"),
            durationMinutes = 6,
            steps = listOf(
                "Baba bebeğin sadece 1–2 adım önünde yere oturup kollarını açar; anne de arkasında değil, yanında güven mesafesinde durur.",
                "Baba gülümseyerek bebeği çağırır ve bebek adım atarak kucağına ulaşır.",
                "Başarılı her geçişten sonra mesafeyi zorlamadan aynı yakınlıkta eğlenceli tekrarlar yapın."
            ),
            safetyWarnings = listOf(
                "Kollarından yukarı çekerek yürütmeyin ve yürüteç kullanmayın.",
                "Yorulma veya huzursuzluk belirtisinde oyunu sonlandırın."
            )
        ),
        MovementGameGuide(
            id = "walk_3",
            domain = MovementDomain.WALKING,
            orderIndex = 3,
            title = "Oyuncağı Al ve Getir",
            description = "Bebeğin 2–3 adım ötedeki büyük peluş oyuncağa yürüyüp eğilerek alması ve ebeveyne getirmesi oyunu.",
            purpose = "Yürürken durma, çömelip doğrulma ve elde nesne taşırken denge sağlama becerisini geliştirir.",
            suitableStage = "İlk bağımsız adımlar / Bağımsız yürüme",
            minMonth = 12,
            maxMonth = 18,
            materials = listOf("Hafif ve büyük bir peluş oyuncak veya bez top", "Boş plastik sepet"),
            durationMinutes = 8,
            steps = listOf(
                "Bebeğin 2–3 adım ötesine sevdiği büyük peluş oyuncağı bırakın.",
                "'Ayıcığı alıp sepete getirelim mi?' diyerek sepeti açık tutun.",
                "Bebek yürüyüp eğilerek ayıcığı aldığında ve size doğru geldiğinde birlikte sepete koyup alkışlayın."
            ),
            safetyWarnings = listOf(
                "Çıplak ayakla oynamak ayak tabanı kavrayışını artırır.",
                "Koşturmaya zorlamadan bebeğin kendi hızında ilerlemesini bekleyin."
            )
        ),
        MovementGameGuide(
            id = "walk_4",
            domain = MovementDomain.WALKING,
            orderIndex = 4,
            title = "Tutunarak Yan Adım",
            description = "Alçak ve sabit kanepe kenarına yerleştirilen oyuncaklara doğru sağa ve sola yan adımlarla ilerleme oyunu.",
            purpose = "Kalça yan kaslarını güçlendirir ve mobilyaya tutunarak yürüme (cruising) dengesini geliştirir.",
            suitableStage = "Mobilyalara tutunarak yan adım atma",
            minMonth = 9,
            maxMonth = 13,
            materials = listOf("Sabit kanepe kenarı", "2–3 renkli blok veya küçük peluş"),
            durationMinutes = 7,
            steps = listOf(
                "Bebek kanepe kenarına tutunarak ayakta dururken 2 adım sağına sevdiği bir bloğu koyun.",
                "Bloku gösterip seslenerek yan yan adım atmasına fırsat verin.",
                "Bloğa ulaştıktan sonra bir başka oyuncağı sol tarafa koyarak her iki yönde simetrik yan adımlama yaptırın."
            ),
            safetyWarnings = listOf(
                "Kanepenin veya koltuğun kaymayacağından ve yakınlarda sert köşe olmadığından emin olun.",
                "Bebek ellerinden çekilerek değil, kendi tutuşuyla ilerlemelidir."
            )
        ),
        MovementGameGuide(
            id = "walk_5",
            domain = MovementDomain.WALKING,
            orderIndex = 5,
            title = "Yumuşak Topu Takip Et",
            description = "Oda içinde çok yavaş yuvarlanan büyük, hafif bez topun peşinden yürüyerek takip etme oyunu.",
            purpose = "Yürürken yön değiştirme, göz-ayak koordinasyonu ve kontrollü duruş becerisini pekiştirir.",
            suitableStage = "İlk adımlar / Bağımsız yürüme",
            minMonth = 11,
            maxMonth = 18,
            materials = listOf("Büyük, yumuşak bez veya sünger top"),
            durationMinutes = 8,
            steps = listOf(
                "Geniş bir halı üzerinde yumuşak topu bebeğin önünden çok yavaş şekilde 1 metre yuvarlayın.",
                "'Top gidiyor, yakalayalım!' diyerek sakin bir tempoyla eşlik edin.",
                "Bebek topun yanına yürüyüp eline aldığında ya da ayağıyla dokunduğunda 'Harika!' deyip tekrar yavaşça yuvarlayın."
            ),
            safetyWarnings = listOf(
                "Topu çok hızlı atmayın; koşarken takılıp düşme riskine karşı düz, engelsiz zemin seçin.",
                "Yürüme hızı tamamen bebeğin kontrolünde olmalıdır."
            )
        ),
        MovementGameGuide(
            id = "walk_6",
            domain = MovementDomain.WALKING,
            orderIndex = 6,
            title = "Güvenli Alan Keşfi",
            description = "Eşyaların bebeğin güvenli geçişine uygun aralıklarla düzenlendiği odada kendi temposuyla serbest keşif oyunu.",
            purpose = "Bebeğin kendi kararlarıyla kalkma, yürüme, çömelme ve çevreyi tanıma özgüvenini artırır.",
            suitableStage = "Destekli ve bağımsız yürüme geçişi",
            minMonth = 10,
            maxMonth = 18,
            materials = listOf("Güvenli hale getirilmiş oda alanı", "Birkaç farklı doku (halı, pamuklu örtü)"),
            durationMinutes = 10,
            steps = listOf(
                "Yerden küçük cisimleri, kabloları ve kayabilecek kilimleri kaldırın; köşe koruyucuları kontrol edin.",
                "Bebeği alanın ortasına bırakın ve hiçbir yönlendirme baskısı olmadan keşfetmesini izleyin.",
                "İlgi gösterdiği güvenli nesneyi işaret ettiğinde yanına gidip adını söyleyerek iletişimi sürdürün."
            ),
            safetyWarnings = listOf(
                "Yetişkin gözetimi kesintisiz sürmelidir.",
                "Devrilebilecek saksı, sehpa ve kapı eşiklerine dikkat edin."
            )
        ),
        MovementGameGuide(
            id = "walk_7",
            domain = MovementDomain.WALKING,
            orderIndex = 7,
            title = "Ayakta Oyuncaklara Ulaş",
            description = "Alçak puf veya sabit kanepe üzerinde farklı noktalara koyulan oyuncakları almak için kalkma ve uzanma oyunu.",
            purpose = "Bacak ve gövde kaslarını güçlendirir, tutunarak ayakta ağırlık aktarımını destekler.",
            suitableStage = "Tutunarak ayağa kalkma / Dengede durma",
            minMonth = 8,
            maxMonth = 12,
            materials = listOf("Sabit alçak kanepe veya puf", "Renkli büyük halkalar"),
            durationMinutes = 6,
            steps = listOf(
                "Bebeğin omuz hizasından biraz alçakta olan sabit bir yüzey üzerine 2–3 büyük renkli halka koyun.",
                "Bebek yerde oturur veya emeklerken halkaları göstererek yukarı yönelmesini bekleyin.",
                "Kendi gücüyle tutunup kalkarak halkaları aldığında gülümseyip 'Yukarı çıktın!' deyin."
            ),
            safetyWarnings = listOf(
                "Yüzey kesinlikle kaymamalı veya devrilmemelidir.",
                "Bebeği kollarından çekerek kaldırmayın; kendi bacak gücüyle yükselmesine izin verin."
            )
        ),
        MovementGameGuide(
            id = "walk_8",
            domain = MovementDomain.WALKING,
            orderIndex = 8,
            title = "Desteksiz Durma Oyunu",
            description = "İki eliyle yumuşak bir oyuncak tutarken birkaç saniye boyunca desteksiz ayakta denge kurma oyunu.",
            purpose = "Eller tutunmaktan ayrıldığında ayak tabanı ve iç kulak denge sisteminin birlikte çalışmasını destekler.",
            suitableStage = "Dengede durma / Desteksiz ayakta durma",
            minMonth = 10,
            maxMonth = 14,
            materials = listOf("Hafif bir bez oyuncak veya 2 küçük sünger top"),
            durationMinutes = 5,
            steps = listOf(
                "Bebek güvenli bir yerde tutunarak ayakta dururken ona yumuşak, iki eliyle tutabileceği hafif bir peluş uzatın.",
                "Oyuncağı iki eliyle kavradığında saniyeleri neşeyle sayın: 'Bir, iki, üç... dengedesin!'",
                "Dengesi azaldığında yumuşakça çömelip oturmasına izin verin; hiç zorlamayın."
            ),
            safetyWarnings = listOf(
                "Yumuşak bir halı üzerinde ve kol mesafesinde kalın.",
                "Bebeği zorla ayakta tutmaya çalışmayın."
            )
        ),
        MovementGameGuide(
            id = "walk_9",
            domain = MovementDomain.WALKING,
            orderIndex = 9,
            title = "Müzikle Hareket Et",
            description = "Neşeli ve sakin tempolu çocuk şarkıları eşliğinde çömelme, sallanma ve ritimli adımlama oyunu.",
            purpose = "İşitsel ritim ile bacak-gövde hareket koordinasyonunu ve ayakta esneme dengesini geliştirir.",
            suitableStage = "Tutunma / Dengede durma / Bağımsız yürüme",
            minMonth = 9,
            maxMonth = 18,
            materials = listOf("Sakin sesli çocuk şarkısı veya ebeveynin söylediği ritimli ninni/tekerleme"),
            durationMinutes = 7,
            steps = listOf(
                "Yumuşak bir çocuk melodisi açın veya kendiniz ritimli bir şarkı söyleyin.",
                "Siz de bebeğin hizasında eğilip dizlerinizi hafifçe bükerek sallanın ve alkış yapın.",
                "Bebek tutunurken ya da serbest ayakta dururken dizlerini büküp sallandığında temposuna eşlik edin."
            ),
            safetyWarnings = listOf(
                "Ani ve hızlı döndürme hareketlerinden kaçının.",
                "Çıplak ayakla düz zeminde oynanmalıdır."
            )
        ),
        MovementGameGuide(
            id = "walk_10",
            domain = MovementDomain.WALKING,
            orderIndex = 10,
            title = "İlk Adımlarım Kutlaması",
            description = "Bebeğin yeni kazandığı yürüme adımlarını neşeli alkış, tebessüm ve kısa güvenli rotalarla pekiştirdiği sevgi oyunu.",
            purpose = "Hareket etme sevincini artırır, ebeveyn-bebek bağını güçlendirir ve yürüme özgüvenini pekiştirir.",
            suitableStage = "İlk bağımsız adımlar / Bağımsız yürüme",
            minMonth = 11,
            maxMonth = 18,
            materials = listOf("Geniş kaymaz zemin", "Sevdiği bir bez oyuncak"),
            durationMinutes = 6,
            steps = listOf(
                "Bebeğin iyi dinlenmiş ve keyifli olduğu bir zamanda 2–3 adımlık güvenli bir yol açın.",
                "Her küçük adım denemesini gülümseyerek alkışlayın; düştüğünde ise korkutmadan 'Hop, yere konduk!' diye sakin tutun.",
                "Oyunun ardından Gelişim Kayıtları sekmesinden günü ve hislerinizi yazılı olarak not edebilirsiniz."
            ),
            safetyWarnings = listOf(
                "Yürüme sürecini asla yarışa dönüştürmeyin, kollarından çekmeyin ve yürüteç kullanmayın.",
                "Yetişkin gözetimi altında kalın."
            )
        )
    )
}
