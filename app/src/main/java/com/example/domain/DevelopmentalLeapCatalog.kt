package com.example.domain

object DevelopmentalLeapCatalog {

    const val SCIENTIFIC_DISCLAIMER_TR: String =
        "Bu takvimde yer alan dönemler kesin tarihler değil, yaklaşık zaman aralıklarıdır. Her bebeğin gelişim hızı ve tepkileri kendine özgüdür; belirtilen davranışların tümünün her bebekte görülmesi beklenmez. İçerikler CDC, American Academy of Pediatrics (AAP) ve NHS bebek gelişimi rehberleri temel alınarak hazırlanmıştır. Ateş, solunum güçlüğü, beslenememe, belirgin halsizlik veya kazanılmış becerilerin kaybı gibi durumlar normal gelişim dönemi olarak yorumlanmamalı ve mutlaka çocuk doktoruna danışılmalıdır."

    val GENERAL_RED_FLAGS_TR: List<String> = listOf(
        "38°C ve üzeri ateş (özellikle ilk 3 ayda acil değerlendirme gerekir)",
        "Hızlı nefes alma, burun kanadı solunumu veya kaburga aralarında çekilme",
        "Art arda öğünlerde beslenememe, belirgin sıvı alımı azalması veya günde 4'ten az ıslak bez",
        "Aşırı halsizlik, uyandırmada güçlük, zayıf/tiz ağlama veya çevreye tepkisizlik",
        "Daha önce kazanılmış motor, göz teması veya ses çıkarma becerilerinin kaybı"
    )

    val stages: List<DevelopmentalLeapStage> = listOf(
        DevelopmentalLeapStage(
            id = "leap_w5",
            orderIndex = 1,
            titleTr = "Duyusal Uyum ve İlk Tepkiler",
            approxAgeLabelTr = "Yaklaşık 4–6. Hafta",
            startDayInclusive = 28,
            endDayInclusive = 42,
            iconType = LeapIconType.SENSORY,
            developmentalExplanationTr = "Bebeğinizin görme keskinliği, işitsel dikkati ve otonom sinir sistemi dış dünyaya uyum sağlamaya başlar. Yakın mesafedeki yüzleri ve kontrastlı şekilleri daha net seçebilir; bu yoğun duyusal farkındalık kısa süreli hassasiyet yaratabilir.",
            newSkillsTr = listOf(
                "20–30 cm mesafeden yüzlere odaklanma ve kısa süreli göz teması kurma",
                "Tanıdık seslere doğru başı hafifçe çevirme veya duraksama",
                "İlk sosyal gülümseme denemeleri (yaklaşık 6. haftaya doğru)"
            ),
            behaviorChangesTr = listOf(
                "Ebeveyne veya tanıdık kokuya daha sık temas arayışı",
                "Akşam saatlerinde daha kolay uyarılma ve kucak isteme",
                "Çevredeki ışığa ve sese karşı kısa süreli irkilme veya dikkat kesilme"
            ),
            sleepChangesTr = "Gün içi kısa şekerlemeler ile uyanıklık döngüleri daha belirgin hale gelirken akşamüstü saatlerinde uykuya geçiş biraz daha uzun sürebilir.",
            feedingChangesTr = "Büyüme hızlanmasına paralel olarak daha sık ve kısa aralıklı emme veya biberon isteği görülebilir; bu durum geçici olabilir.",
            cryingAndFussinessTr = "Özellikle gün sonunda yorgunluk ve aşırı uyarılma nedeniyle ağlama nöbetleri artabilir; sakinleştirildikten sonra rahatlama beklenir.",
            parentActionsTr = listOf(
                "Yüzünüzü bebeğinize 20–30 cm yaklaştırarak yavaş ve yumuşak ses tonuyla konuşun.",
                "Aynı anda çok fazla oyuncak, ışık ve ses sunmaktan kaçının.",
                "Sırtüstü güvenli uyku kuralını her uykuda koruyun."
            ),
            soothingMethodsTr = listOf(
                "Ten tene temas ve ritmik, yumuşak kucak salınımı",
                "Ilık banyo sonrası loş ve sessiz ortamda kundaksız güvenli dinlenme",
                "Kısık beyaz gürültü veya sakin ninni"
            ),
            activitiesTr = listOf(
                "Göz hizasında siyah-beyaz yüksek kontrastlı kartları yavaşça sağa sola hareket ettirme",
                "Uyanık ve keyifli anlarda günde birkaç kez 1–2 dakikalık karın üstü zamanı (tummy time)",
                "Yumuşak sesli mimik ve gülümseme oyunu"
            ),
            whenToConsultDoctorTr = listOf(
                "38°C ve üzeri ateş ölçülmesi",
                "Emme veya biberonu reddetme, idrarlı bez sayısında belirgin azalma",
                "Susturulamayan, tiz ve sürekli ağlama ya da belirgin gevşeklik/halsizlik"
            ),
            sourceReferenceTr = "CDC (2 Ay Gelişim Basamakları), AAP & NHS Yenidoğan Rehberi"
        ),
        DevelopmentalLeapStage(
            id = "leap_w8",
            orderIndex = 2,
            titleTr = "Desenler, Yüzler ve Hareket Farkındalığı",
            approxAgeLabelTr = "Yaklaşık 7–9. Hafta",
            startDayInclusive = 49,
            endDayInclusive = 63,
            iconType = LeapIconType.PATTERNS,
            developmentalExplanationTr = "Bebek artık yalnızca parlak ışıkları değil, yüz hatlarını, ellerinin hareketlerini ve tekrara dayalı ses/ışık düzenlerini fark etmeye başlar. Kendi elini keşfetmesi ve başını kısa süre dik tutmaya çalışması bu dönemin heyecan verici adımlarındandır.",
            newSkillsTr = listOf(
                "Karın üstündeyken başını 45 dereceye kadar kaldırabilme",
                "Kendi ellerini ve parmaklarını seyretme, ağza götürme",
                "Sesli harflere benzer agulama ('agu', 'ooo') sesleri çıkarma"
            ),
            behaviorChangesTr = listOf(
                "Konuşulduğunda karşılık verircesine mimik ve ses üretme",
                "Kalabalık ortamlarda çabuk yorulma ve kucak arama",
                "Ebeveyni görsel olarak kısa süreli takip etme"
            ),
            sleepChangesTr = "Gece uykularında ilk uzun blok oluşmaya başlayabilir ancak gündüz uykuları 30–45 dakikalık kısa döngülere bölünebilir.",
            feedingChangesTr = "Beslenme sırasında etrafa bakma veya memeden/biberondan kısa süreli kopma başlayabilir; sakin ortam beslenmeyi kolaylaştırır.",
            cryingAndFussinessTr = "Yabancı uyaranlar karşısında hafif çekingenlik ve uykuya dalmadan önce mızıldanma görülebilir.",
            parentActionsTr = listOf(
                "Bebeğinizin çıkardığı agulama seslerini tekrar ederek 'karşılıklı sohbet' başlatın.",
                "Beslenme öncesi aşırı acıkma ve aşırı yorgunluk sinyallerini erken yakalayın.",
                "Başını iki yöne de eşit çevirebilmesi için yatış ve kucak pozisyonlarını değiştirin."
            ),
            soothingMethodsTr = listOf(
                "Dikey pozisyonda omuza yaslayarak hafif sırt sıvazlama",
                "Ritmik bebek masajı (bacak ve kolları nazikçe okşama)",
                "Loş oda ışığında kısa uyku öncesi rutini"
            ),
            activitiesTr = listOf(
                "Ayna karşısında yüz ifadelerini birlikte izleme",
                "Bebeğin bileğine takılmayan, hafif sesli yumuşak çıngırağı 25 cm mesafeden gösterme",
                "Bebeğin bacaklarını nazikçe bisiklet çevirir gibi hareket ettirme"
            ),
            whenToConsultDoctorTr = listOf(
                "Ateş, hırıltılı veya zorlu solunum",
                "Göz teması kuramama veya yüksek sese hiç tepki vermeme",
                "Sürekli fışkırır tarzda kusma veya kilo alımında duraksama"
            ),
            sourceReferenceTr = "CDC (2 Ay Basamakları), AAP HealthyChildren & NHS"
        ),
        DevelopmentalLeapStage(
            id = "leap_w12",
            orderIndex = 3,
            titleTr = "Akıcı Hareketler ve Çevreyi İzleme",
            approxAgeLabelTr = "Yaklaşık 11–13. Hafta (3. Ay)",
            startDayInclusive = 77,
            endDayInclusive = 94,
            iconType = LeapIconType.TRANSITIONS,
            developmentalExplanationTr = "Yenidoğan refleksleri yerini daha istemli ve akıcı hareketlere bırakmaya başlar. Bebeğiniz başını çok daha dengeli tutar, nesnelere elleriyle vurabilir ve çevresindeki ses tonu değişikliklerini ayırt eder.",
            newSkillsTr = listOf(
                "Baş ve göğsü ön kollardan destek alarak yukarı kaldırma",
                "Sallanan oyuncaklara elleriyle uzanma veya vurma",
                "Kıkırdama ve farklı tonlarda ses denemeleri yapma"
            ),
            behaviorChangesTr = listOf(
                "Çevreye artan merak nedeniyle kucakta dışa dönük bakma isteği",
                "Ellerini sık sık ağzına götürme (normal duyusal keşif)",
                "Bazı günlerde her zamankinden daha fazla ilgi veya kucak talep etme"
            ),
            sleepChangesTr = "Sirkadiyen ritim olgunlaştıkça gündüz uykuları kısalabilir; uykuya dalarken daha fazla yardıma ihtiyaç duyabilir.",
            feedingChangesTr = "Beslenme süresi kısalabilir çünkü bebek artık daha etkili emer; bazen dikkati kolay dağıldığı için loş ortam tercih edilebilir.",
            cryingAndFussinessTr = "Etrafı izlemek istediği halde fiziksel olarak istediği yere ulaşamamak kısa süreli sabırsızlığa yol açabilir.",
            parentActionsTr = listOf(
                "Gün içinde güvenli oyun halısında serbest hareket için bol zaman tanıyın.",
                "Aşırı uyarılmayı önlemek için uyanıklık penceresini (yaklaşık 75–105 dk) takip edin.",
                "Nesneleri orta hatta (göğüs hizasında) tutarak iki elini birden kullanmasını destekleyin."
            ),
            soothingMethodsTr = listOf(
                "Puset veya bebek taşıyıcıda (ergonomik M-pozisyonu ile) sakin yürüyüş",
                "Tanıdık bir ninni eşliğinde göğüste hafif pışpışlama",
                "Uyaranı azaltılmış sessiz dinlenme alanı"
            ),
            activitiesTr = listOf(
                "Oyun halısı üzerinde başının üstüne asılı yumuşak oyuncağa dokunma oyunu",
                "Karın üstü pozisyonda önüne kırılmaz ayna veya parlak kumaş koyma",
                "İsimle seslenip farklı yönlerden yumuşak çıngırak çalma"
            ),
            whenToConsultDoctorTr = listOf(
                "Ateş, döküntü veya kulak çekiştirmeyle birlikte şiddetli ağlama",
                "Baş kontrolünde belirgin zayıflık veya tek tarafı hiç kullanmama",
                "Günlük bez ıslaklığında azalma veya beslenmeyi reddetme"
            ),
            sourceReferenceTr = "AAP 3-4 Ay Gelişimi & CDC Learn the Signs"
        ),
        DevelopmentalLeapStage(
            id = "leap_m4_5",
            orderIndex = 4,
            titleTr = "Neden-Sonuç Keşfi ve 4. Ay Uyku Geçişi",
            approxAgeLabelTr = "Yaklaşık 4–5. Ay",
            startDayInclusive = 119,
            endDayInclusive = 147,
            iconType = LeapIconType.EVENTS,
            developmentalExplanationTr = "Bu dönemde bebeğinizin uyku mimarisi yetişkin benzeri uyku döngülerine dönüşmeye başlar. Aynı zamanda elleriyle nesneleri kavrayıp salladığında ses çıktığını fark eder; sırtüstünden yanlara veya yüzüstüne dönme denemeleri hızlanır.",
            newSkillsTr = listOf(
                "Oyuncağa uzanıp kavrama ve ağzına götürerek inceleme",
                "Yüzüstünden sırtüstüne veya sırtüstünden yana dönme denemeleri",
                "Sesli gülme ve ebeveynin mimiklerine neşeyle karşılık verme"
            ),
            behaviorChangesTr = listOf(
                "Dünyayı keşfetme heyecanıyla gündüzleri etrafa aşırı odaklanma",
                "Dönme hareketini uykuda bile deneme eğilimi",
                "Yeni sesler ve nesne hareketleri karşısında şaşkınlık veya heyecan"
            ),
            sleepChangesTr = "Uyku döngüleri arasındaki mikro uyanmalar sıklaşabilir (sıkça '4. ay uyku gerilemesi' olarak bilinir); gece daha sık uyanma yaşanabilir.",
            feedingChangesTr = "Gündüz dikkati kolay dağıldığı için kısa beslenip gece daha sık emmek/beslenmek isteyebilir. Ek gıdaya başlama zamanı çocuk doktoruyla değerlendirilmelidir.",
            cryingAndFussinessTr = "Yetersiz gündüz uykusu veya dönme pratiği yaparken pozisyonda takılı kalma nedeniyle mızıldanma görülebilir.",
            parentActionsTr = listOf(
                "Yatakta ve alt değiştirme masasında düşme güvenliğini artırın; artık bebek dönebilir.",
                "Uyku ortamını karartıp tutarlı, kısa bir uyku öncesi rutini oluşturun.",
                "Dönmeye başladıysa kundağı tamamen bırakın; uykuya hep sırtüstü yatırın."
            ),
            soothingMethodsTr = listOf(
                "Gece uyanmalarında hemen kucağa almak yerine önce yumuşak ses ve el temasıyla sakinleştirmeyi deneme",
                "Ilık banyo ve düzenli uyku saati",
                "Diş kaşıma hassasiyeti varsa temiz, soğutulmuş silikon diş kaşıyıcı (buzlukta dondurulmamış)"
            ),
            activitiesTr = listOf(
                "Yanına sevdiği yumuşak bir top koyarak dönme yönünü cesaretlendirme",
                "Farklı dokularda (pelüş, pamuklu, hışırtılı) kumaşları eline vererek inceletme",
                "Basit 'Ce-ee' (peek-a-boo) başlangıç oyunları"
            ),
            whenToConsultDoctorTr = listOf(
                "Yüksek ateş, nefes darlığı, öksürük veya hırıltı",
                "Seslere ve gülümsemelere tepki vermeme veya başını hala tutamama",
                "Belirgin kusma, ishal veya sıvı kaybı belirtileri"
            ),
            sourceReferenceTr = "CDC (4-6 Ay Basamakları), AAP Sleep & NHS"
        ),
        DevelopmentalLeapStage(
            id = "leap_m6",
            orderIndex = 5,
            titleTr = "Uzaklık Algısı ve Sosyal Bağlanma",
            approxAgeLabelTr = "Yaklaşık 6. Ay",
            startDayInclusive = 168,
            endDayInclusive = 196,
            iconType = LeapIconType.RELATIONSHIPS,
            developmentalExplanationTr = "Bebeğiniz bakımveren ile kendisi arasındaki mesafeyi daha iyi algılar; siz odadan uzaklaştığınızda bunu fark edebilir. Destekli veya kısa süreli desteksiz oturma becerisi gelişirken iki el arasında nesne aktarımı başlar.",
            newSkillsTr = listOf(
                "Destekle oturma veya ellerinden destek alarak kısa süreli dik oturma",
                "Oyuncağı bir elden diğer ele geçirme",
                "'ba-ba', 'ma-ma' gibi sessiz-sesli hece tekrarlarına başlama"
            ),
            behaviorChangesTr = listOf(
                "Anneye/babaya daha fazla yapışma ve yabancı yüzlere karşı temkinlilik",
                "Nesneleri yere atıp sesini ve hareketini izleme merakı",
                "Aile sofrasını ve kaşıkları ilgiyle takip etme"
            ),
            sleepChangesTr = "Gündüz uykuları genellikle 2–3 ana uykuya oturmaya çalışırken ayrılık farkındalığı nedeniyle yatarken ebeveyn arayışı artabilir.",
            feedingChangesTr = "Çocuk doktorunun onayı ve oturma/baş kontrolü hazırbulunuşluğu ile ek gıdaya geçiş dönemi başlayabilir; iştah günlere göre dalgalanabilir.",
            cryingAndFussinessTr = "Ebeveynin görüş alanından çıkmasına tepki olarak ağlama sıklaşabilir; bu sağlıklı bağlanma gelişiminin normal bir parçasıdır.",
            parentActionsTr = listOf(
                "Odadan çıkarken gizlice kaybolmak yerine gülümseyerek 'Şimdi geliyorum' deyin.",
                "Oturma denemelerinde etrafını yastıklarla güvenli biçimde destekleyin; ancak uyku alanında yastık bulundurmayın.",
                "Bebeğinizin baktığı nesnelerin adını söyleyerek dil gelişimini destekleyin."
            ),
            soothingMethodsTr = listOf(
                "Kısa süreli kucak teması ve güven veren ses tonu",
                "Sevdiği bir uyku rutini şarkısını her uykuda tekrarlama",
                "Açık havada sakin bebek arabası gezintisi"
            ),
            activitiesTr = listOf(
                "Örtü altına yarısı gizlenmiş oyuncağı bulma oyunu",
                "Otururken önüne güvenli, büyük boyutlu ahşap/silikon bloklar koyma",
                "Birlikte kalın karton kitap sayfalarına bakıp resimleri isimlendirme"
            ),
            whenToConsultDoctorTr = listOf(
                "Ateş, döküntü, kulak ağrısı şüphesi veya solunum sıkıntısı",
                "6. ayda iki yöne de dönememe, nesnelere uzanmama veya hiç ses çıkarmama",
                "Yeni gıdalara karşı döküntü, şişlik veya nefes değişimi gibi alerjik bulgular"
            ),
            sourceReferenceTr = "CDC (6 Ay Basamakları), AAP & NHS"
        ),
        DevelopmentalLeapStage(
            id = "leap_m8_9",
            orderIndex = 6,
            titleTr = "Nesne Sürekliliği, Emekleme ve Ayrılık Hassasiyeti",
            approxAgeLabelTr = "Yaklaşık 8–9. Ay",
            startDayInclusive = 231,
            endDayInclusive = 266,
            iconType = LeapIconType.CATEGORIES,
            developmentalExplanationTr = "Bebeğiniz artık görmediği nesnelerin ve kişilerin var olmaya devam ettiğini (nesne sürekliliği) kavrar. Emekleme, sürünme veya popo üstü ilerleme gibi hareketlilik artışı ile ayrılık kaygısı aynı döneme denk gelebilir.",
            newSkillsTr = listOf(
                "Desteksiz oturma ve oturur pozisyondan öne uzanma",
                "Sürünme, dört ayak sallanma veya emekleme (bazı bebekler doğrudan tutunmaya geçebilir)",
                "İsmine dönme, 'hayır' tonlamasını anlama ve hece zincirleri kurma"
            ),
            behaviorChangesTr = listOf(
                "Tanımadığı kişilere karşı çekingenlik ve bakımveren uzaklaşınca ağlama",
                "Çekmece, kapak ve küçük nesneleri kategorilere ayırırcasına inceleme",
                "Hareket özgürlüğü ile sürekli bir yere ulaşma çabası"
            ),
            sleepChangesTr = "Gece uyanıp oturma veya emekleme pozisyonuna geçebilir; tekrar yatmakta zorlanabilir ve ebeveynin odada olduğunu bilmek isteyebilir.",
            feedingChangesTr = "Kendi parmaklarıyla yumuşak parçaları tutma isteği artar; yemekle oynamak ve etrafa atmak duyusal keşfin parçasıdır.",
            cryingAndFussinessTr = "Özellikle uyku öncesi ayrılık kaygısı yükseldiğinde ve diş çıkarma dönemlerinde huzursuzluk artabilir.",
            parentActionsTr = listOf(
                "Evde priz, kablo, küçük yutulabilir nesne ve köşe güvenliğini mutlaka tamamlayın.",
                "Ayrılık kaygısında sakin ve kararlı olun; kısa süreli vedalarda geri döneceğinizi yaşatarak güven pekiştirin.",
                "Her bebeğin emekleme stilinin farklı olabileceğini unutmayın."
            ),
            soothingMethodsTr = listOf(
                "Yatağın yanında kısa süre oturup sırtına hafif dokunuşla güven verme",
                "Diş eti hassasiyetinde temiz parmakla nazik masaj",
                "Gündüz yeterli fiziksel hareket imkanı sağlama"
            ),
            activitiesTr = listOf(
                "Saklanan oyuncağı tamamen örtü altından bulma ('Ce-ee' ileri seviye)",
                "Geniş bir kaba büyük nesneleri koyup boşaltma oyunu",
                "Yumuşak yastık engellerinin üzerinden geçme veya top yuvarlama"
            ),
            whenToConsultDoctorTr = listOf(
                "Ateş, iştahsızlıkla birlikte belirgin halsizlik veya hızlı solunum",
                "Desteksiz oturamama, ismine veya tanıdık seslere hiç yönelmeme",
                "Kazanılmış ses veya hareket becerilerinin gerilemesi"
            ),
            sourceReferenceTr = "CDC (9 Ay Basamakları), AAP & NHS"
        ),
        DevelopmentalLeapStage(
            id = "leap_m10_11",
            orderIndex = 7,
            titleTr = "Sıralama, Kıskaç Kavraması ve Jestler",
            approxAgeLabelTr = "Yaklaşık 10–11. Ay",
            startDayInclusive = 294,
            endDayInclusive = 329,
            iconType = LeapIconType.SEQUENCES,
            developmentalExplanationTr = "İnce motor beceriler incelir; başparmak ve işaret parmağıyla küçük nesneleri alma (kıskaç kavraması) gelişir. Olayların sırasını anlamaya başlar ve el sallama, işaret etme gibi iletişim jestlerini aktif kullanır.",
            newSkillsTr = listOf(
                "Başparmak ve işaret parmağıyla küçük parçaları kavrama",
                "Mobilyalara tutunarak ayağa kalkma ve yan yan adım (sıralama) atma",
                "El sallama ('bay bay'), alkış yapma ve istediği nesneyi işaret etme"
            ),
            behaviorChangesTr = listOf(
                "İstediğini işaret ederek veya seslenerek belirtme",
                "Kutuları açıp kapatma, düğmelere basma ve sıralı eylemleri tekrarlama",
                "Yapmak istediği şeye izin verilmediğinde kısa öfke/itiraz tepkileri"
            ),
            sleepChangesTr = "Gün içi iki uyku arasında geçiş sinyalleri veya akşam uykusunu reddetme görülebilir; ayakta dikilme pratiği uyku saatini geciktirebilir.",
            feedingChangesTr = "Kaşığı elinden almak veya kendi kendine parmak besin yemek isteyebilir; bazen seçicilik başlayabilir.",
            cryingAndFussinessTr = "İsteklerini henüz kelimelerle anlatamadığı için anlaşılmadığında hayal kırıklığı ve ağlama görülebilir.",
            parentActionsTr = listOf(
                "İşaret ettiği her şeyi sözlü olarak adlandırın ('Evet, o sarı top!').",
                "Tutunarak kalkabileceği mobilyaların devrilmeye karşı duvara sabitlendiğinden emin olun.",
                "Yürüteç kullanımından kaçının; serbest yer hareketi ve güvenli tutunma çok daha sağlıklıdır."
            ),
            soothingMethodsTr = listOf(
                "Duygusunu kısa cümleyle yansıtma ('Topu almak istedin, anlıyorum.')",
                "Dikkatini güvenli bir alternatife nazikçe yönlendirme",
                "Sarılarak nefes düzenini sakinleştirme"
            ),
            activitiesTr = listOf(
                "Halkaları büyük çubuğa geçirme veya kapaklı kaplara blok yerleştirme",
                "El sallama, alkış, baş-omuz-diz gibi şarkılı jest oyunları",
                "Güvenli alçak koltuk kenarından sevdiği oyuncağa doğru yan adım atma"
            ),
            whenToConsultDoctorTr = listOf(
                "Yüksek ateş, nefes darlığı veya beslenememe",
                "İşaret etme, el sallama gibi iletişim jestlerinin hiç gelişmemesi veya göz teması kaybı",
                "Bacaklarına hiç ağırlık vermeme veya tek taraflı belirgin hareket kısıtlılığı"
            ),
            sourceReferenceTr = "AAP 10-12 Ay Gelişimi, CDC & NHS"
        ),
        DevelopmentalLeapStage(
            id = "leap_m12_13",
            orderIndex = 8,
            titleTr = "İlk Adımlar ve Anlamlı Kelimeler",
            approxAgeLabelTr = "Yaklaşık 12–13. Ay (1 Yaş)",
            startDayInclusive = 357,
            endDayInclusive = 399,
            iconType = LeapIconType.PROGRAMS,
            developmentalExplanationTr = "Bir yaş civarında iletişim ve hareket dünyası hızla genişler. İlk anlamlı kelimeler ('anne', 'baba', 'su', 'mama') belirebilir ve birçok bebek bağımsız ayakta durma veya ilk adımlarını atma aşamasına yaklaşır (18 aya kadar normal aralıkta yürüyüş beklenir).",
            newSkillsTr = listOf(
                "1–3 anlamlı kelime veya tutarlı ses ifadesi kullanma",
                "Basit tek adımlı sözel yönergeleri anlama ('Topu ver')",
                "Kısa süre desteksiz ayakta durma veya ilk bağımsız adımlar"
            ),
            behaviorChangesTr = listOf(
                "Bağımsız keşfetme isteğiyle sürekli hareket halinde olma",
                "Sevdiği rutini (örneğin ayakkabı giyince dışarı çıkma) önceden tahmin etme",
                "Hem bağımsız olmak isteme hem de hızla anne-babaya geri sığınma"
            ),
            sleepChangesTr = "Hareket becerisi zihni meşgul ettiğinden uykuya geçişte direnç artabilir; gece tek tük kısa kontrol uyanmaları normaldir.",
            feedingChangesTr = "Büyüme hızı ilk yıla göre yavaşladığı için iştah miktarında doğal bir azalma ve günlere göre değişkenlik görülebilir.",
            cryingAndFussinessTr = "Sınır konulduğunda veya yürümeye çalışırken düştüğünde yoğun duygusal tepkiler verebilir.",
            parentActionsTr = listOf(
                "Ev içinde yalınayak veya kaymaz çorapla yürüme pratiğine fırsat verin.",
                "Bebeğinizle gün boyu net ve kısa cümlelerle konuşun, kitap okuyun.",
                "Zorlamadan, tutarlı ve sakin sınırlar koymaya başlayın."
            ),
            soothingMethodsTr = listOf(
                "Düştüğünde paniklemek yerine sakin bir sesle güven vererek sarılma",
                "Uyku öncesi kitap okuma ve loş ışık ritüeli",
                "Açık havada enerjisini güvenli biçimde atma"
            ),
            activitiesTr = listOf(
                "İtmeli oyuncak araba veya sağlam sepetle yürüme oyunu",
                "Büyük küplerden 2'li kule yapıp yıkma",
                "Hayvan seslerini taklit eden resimli kitaplarla soru-cevap oyunu"
            ),
            whenToConsultDoctorTr = listOf(
                "Ateş, solunum sıkıntısı, kusma/ishal kaynaklı sıvı kaybı",
                "12. ayda hiç heceleme olmaması, ismine bakmaması veya jest kullanmaması",
                "Daha önce yaptığı kelimeleri veya motor becerileri kaybetmesi"
            ),
            sourceReferenceTr = "CDC (12 Ay Basamakları), AAP Bright Futures & NHS"
        ),
        DevelopmentalLeapStage(
            id = "leap_m15",
            orderIndex = 9,
            titleTr = "Bağımsızlık Adımları ve Seçim Yapma",
            approxAgeLabelTr = "Yaklaşık 14–16. Ay",
            startDayInclusive = 430,
            endDayInclusive = 470,
            iconType = LeapIconType.PRINCIPLES,
            developmentalExplanationTr = "Yürüyüş becerisinin pekiştiği ve 'ben yapacağım' duygusunun güçlendiği dönemdir. Bebek nesnelerin ne işe yaradığını (tarakla saç tarama, bardaktan içme) taklit yoluyla öğrenir ve kendi tercihlerini göstermek ister.",
            newSkillsTr = listOf(
                "Bağımsız yürüme, eğilip yerden oyuncak alma ve tekrar doğrulma",
                "Günlük eşyaları amacına uygun taklit etme (telefonu kulağa götürme)",
                "Birkaç kelimeyi tutarlı kullanma ve vücut bölümlerini gösterme"
            ),
            behaviorChangesTr = listOf(
                "Bazı durumlara baş sallayarak veya sesle net biçimde 'hayır' deme",
                "Küçük seçimlerde ısrarcı olma ve çabuk sabırsızlanma",
                "Ebeveynin yaptığı ev işlerini taklit etmeye çalışma"
            ),
            sleepChangesTr = "Pek çok bebekte gündüz uykusu iki uykudan tek öğle uykusuna geçiş sürecine girebilir; bu süreçte akşam erken yatma ihtiyacı doğabilir.",
            feedingChangesTr = "Kendi kaşığıyla yemeye çalışırken döküp saçabilir; yiyeceklere dokunmak istemesi normaldir. Sofrada baskı kurmaktan kaçının.",
            cryingAndFussinessTr = "İstediği olmadığında kendini geriye atma veya kısa süreli ağlama krizleri (erken öfke nöbetleri) başlayabilir.",
            parentActionsTr = listOf(
                "İki güvenli seçenek sunun: 'Kırmızı kazağı mı mavi kazağı mı giyelim?'",
                "Tehlikeli durumlarda kısa ve net 'Dur, tehlikeli' ifadesi kullanın.",
                "Sadece yürümesi için değil, tırmanma/eğilme/düşme deneyimleri için güvenli minderli alanlar oluşturun."
            ),
            soothingMethodsTr = listOf(
                "Öfke anında güvenli bir alanda yanında sakin kalarak fiziksel güvenliği sağlama",
                "Sakinleştikten sonra kısa sarılma ve dikkati yeni bir oyuna geçirme",
                "Düzenli uyku ve öğün saatlerini koruma"
            ),
            activitiesTr = listOf(
                "Büyük boy kalın pastel boyayla karalama yapma",
                "3–4 parçalı büyük şekil yerleştirme kutuları",
                "Yumuşak topu ayağıyla itme veya sepete atma"
            ),
            whenToConsultDoctorTr = listOf(
                "Ateş, nefes darlığı, yutkunamama veya aşırı halsizlik",
                "15–18 aya yaklaşırken bağımsız adım atmaya yönelik hiç çaba olmaması",
                "Göz teması kurmama veya konuşulan basit kelimeleri anlamama"
            ),
            sourceReferenceTr = "CDC (15 Ay Basamakları), AAP & NHS Toddler Guide"
        ),
        DevelopmentalLeapStage(
            id = "leap_m18",
            orderIndex = 10,
            titleTr = "Duygu Yoğunluğu ve Sembolik Oyun",
            approxAgeLabelTr = "Yaklaşık 17–19. Ay (18. Ay Geçişi)",
            startDayInclusive = 510,
            endDayInclusive = 560,
            iconType = LeapIconType.SYSTEMS,
            developmentalExplanationTr = "18. ay civarı önemli bir bilişsel ve duygusal sıçrama dönemidir. Bebek 'mış gibi' (sembolik) oyunlara başlar, benlik farkındalığı artar ve yoğun duygularını yönetmeyi henüz öğrenemediği için zaman zaman zorlanabilir.",
            newSkillsTr = listOf(
                "Oyuncak bebeği besleme veya uyutma gibi hayali/sembolik oyunlar",
                "Kelime dağarcığında hızlı artış ve vücut parçalarını tanıma",
                "Yardımsız yürüme, hızlı adımlama ve küçük basamak denemeleri"
            ),
            behaviorChangesTr = listOf(
                "Özerklik isteği ile ayrılık hassasiyetinin aynı gün içinde gidip gelmesi",
                "Rutin değişikliklerine karşı daha yüksek hassasiyet",
                "İstekleri engellendiğinde yoğun ağlama veya inatlaşma"
            ),
            sleepChangesTr = "18. ay uyku direnci görülebilir; karanlıktan veya yalnız kalmaktan çekinme başlayabilir. Tutarlı gece rutini en büyük destektir.",
            feedingChangesTr = "Neofobi (yeni yiyeceklere şüpheyle yaklaşma) başlayabilir; bir besini reddettiğinde zorlamadan farklı günlerde tekrar sunmak faydalıdır.",
            cryingAndFussinessTr = "Duygusal taşmalar daha gürültülü olabilir; çocuğun sinir sistemi henüz öz-düzenleme becerisini geliştirmektedir.",
            parentActionsTr = listOf(
                "Öfke nöbetlerinde sesinizi yükseltmeden sakin bir liman olun.",
                "Geçişlerden 2 dakika önce haber verin ('Az sonra parktan eve gideceğiz').",
                "Günde en az 15 dakika kesintisiz, ekransız birebir oyun zamanı ayırın."
            ),
            soothingMethodsTr = listOf(
                "Duyguyu adlandırma ('Üzüldün çünkü oyun bitti, yanındayım.')",
                "Sakin nefes alma oyunu veya sevdiği yumuşak battaniye ile kucaklaşma",
                "Açık havada serbest yürüyüş"
            ),
            activitiesTr = listOf(
                "Mutfak kaplarıyla 'mış gibi' çay/yemek hazırlama oyunu",
                "Büyük bloklarla 4'lü kule yapma",
                "Kitapta sorulan nesneyi parmağıyla bulup gösterme"
            ),
            whenToConsultDoctorTr = listOf(
                "Ateş, solunum sıkıntısı, ciddi iştahsızlık veya sıvı alımında azalma",
                "18. ayda bağımsız yürüyememe veya en az birkaç anlamlı kelime kullanmama",
                "Ortak dikkat (bir şeyi gösterip sizinle paylaşma) eksikliği veya beceri kaybı"
            ),
            sourceReferenceTr = "CDC (18 Ay Basamakları), AAP & NHS"
        ),
        DevelopmentalLeapStage(
            id = "leap_m21",
            orderIndex = 11,
            titleTr = "İki Kelimelik İfadeler ve Hayal Gücü",
            approxAgeLabelTr = "Yaklaşık 20–22. Ay",
            startDayInclusive = 600,
            endDayInclusive = 655,
            iconType = LeapIconType.SPEECH_PLAY,
            developmentalExplanationTr = "Dil gelişimi hızlanır; iki kelimeyi yan yana getirme ('anne gel', 'su ver') denemeleri başlar. Çocuğunuz olaylar arasında bağlantı kurar, koşmaya ve zıplamaya çalışır, sınırları test ederek dünyayı anlamlandırır.",
            newSkillsTr = listOf(
                "İki kelimelik anlamlı birleşimler kurmaya başlama",
                "Koşma denemeleri, topa ayağıyla vurma ve tutunarak merdiven çıkma",
                "Basit iki aşamalı yönergeleri anlama ('Ayakkabını al ve kapıya getir')"
            ),
            behaviorChangesTr = listOf(
                "Soru sorma ve her nesneyi/kişiyi isimlendirme merakı",
                "Oyuncaklarını sahiplenme ve paylaşmada zorlanma (bu yaşta normaldir)",
                "Günlük düzen bozulduğunda huzursuzluk"
            ),
            sleepChangesTr = "Rüya ve hayal gücü geliştiği için gece kısa korku uyanmaları olabilir; gündüz uyku süresi 1–2 saate dengelenebilir.",
            feedingChangesTr = "Tabaktaki yiyeceklerin birbirine değmemesini isteme gibi küçük düzen hassasiyetleri görülebilir; baskısız sofra düzeni korunmalıdır.",
            cryingAndFussinessTr = "Yorgunluk, açlık ve aşırı uyaran biriktiğinde hızlı ağlama geçişleri yaşanabilir.",
            parentActionsTr = listOf(
                "Çocuğunuzun tek kelimelik cümlelerini genişleterek tekrarlayın ('Araba!' -> 'Evet, büyük kırmızı araba gidiyor!').",
                "Paylaşmaya zorlamak yerine sıra alma kavramını oyunla modelleyin.",
                "Ekran süresini sınırlı tutarak yüz yüze iletişime öncelik verin."
            ),
            soothingMethodsTr = listOf(
                "Sakin bir köşede kitap veya sessiz puzzle ile soğuma süresi",
                "Sarılmak isteyip istemediğini sorarak fiziksel sınırına saygı gösterme",
                "Ilık su içme veya sakin müzik dinleme"
            ),
            activitiesTr = listOf(
                "Büyük parçalı 2–4 parçalı yapbozlar ve renk eşleştirme",
                "Parkta koşma, alçak basamaktan el tutarak inme-çıkma",
                "Pelüş oyuncaklarla doktorculuk veya evcilik oyunu"
            ),
            whenToConsultDoctorTr = listOf(
                "Ateş, solunum güçlüğü, uyuklama hali veya beslenme reddi",
                "Konuşulanları anlamada güçlük veya ilerleyen kelime dağarcığında gerileme",
                "Sürekli parmak ucunda yürüme veya dengede belirgin asimetri"
            ),
            sourceReferenceTr = "AAP 21 Ay Gelişimi, CDC & NHS"
        ),
        DevelopmentalLeapStage(
            id = "leap_m24",
            orderIndex = 12,
            titleTr = "Benlik Algısı, Sosyal Oyun ve 2 Yaş Geçişi",
            approxAgeLabelTr = "Yaklaşık 23–24. Ay (2 Yaş)",
            startDayInclusive = 685,
            endDayInclusive = 730,
            iconType = LeapIconType.AUTONOMY,
            developmentalExplanationTr = "İkinci yılın sonunda çocuğunuz kendi benliğini, duygularını ve diğer çocukların varlığını çok daha net fark eder. Paralel oyundan etkileşimli oyuna ilk adımlar atılır; kısa cümleler ve hayal gücü zenginleşir.",
            newSkillsTr = listOf(
                "2–3 kelimelik kısa cümleler kurma ve en az 50+ kelime anlama/kullanma",
                "Çift ayakla zıplama denemeleri, top fırlatma ve sayfa tek tek çevirme",
                "Başka çocukların yanında oynama ve onların duygularını fark etme"
            ),
            behaviorChangesTr = listOf(
                "'Benim', 'ben yapacağım' ifadelerinin artması",
                "Hem kuralları test etme hem de övgü ve onay bekleme",
                "Gündüz rutinlerinde kendi sırasını bilmek isteme"
            ),
            sleepChangesTr = "Bazı çocuklar tek öğle uykusunu kısaltabilir veya akşam uyku saati direnci gösterebilir; tutarlı sınır ve sakin akşam rutini önemlidir.",
            feedingChangesTr = "Çatal-kaşık kullanımı gelişir; yemek hazırlama sürecine küçük görevlerle katılmak (örneğin sebze yıkamak) iştahı ve uyumu artırabilir.",
            cryingAndFussinessTr = "Duyguları büyük, kelime dağarcığı hala gelişmekte olduğu için sabırsızlık veya ağlama nöbetleri görülebilir.",
            parentActionsTr = listOf(
                "İstenmeyen davranışı değil, duyguyu kabul edip net sınır çizin ('Kızabilirsin ama vurmak yok').",
                "Olumlu davranışları hemen somut biçimde takdir edin ('Oyuncağı kutuya koyman harikaydı!').",
                "24. ay rutin çocuk doktoru ve gelişim kontrolünü planlayın."
            ),
            soothingMethodsTr = listOf(
                "Büyük duygudan sonra güvenli kucaklama ve kısa açıklama",
                "Basit nefes üfleme oyunu ('Çiçeği kokla, mumu üfle')",
                "Sessiz hikaye saati"
            ),
            activitiesTr = listOf(
                "Oyun hamuruyla şekiller yapma ve kapak açıp kapama oyunları",
                "Renk ve boyut gruplama oyunları",
                "Hayvan yürüyüşleri taklidi (zıplayan kurbağa, ağır yürüyen ayı)"
            ),
            whenToConsultDoctorTr = listOf(
                "Ateş, nefes darlığı, beslenememe veya belirgin halsizlik",
                "24. ayda iki kelimelik anlamlı ifade kuramama veya basit yönergeleri izleyememe",
                "Denge, yürüme veya iletişim becerilerinde gerileme görülmesi"
            ),
            sourceReferenceTr = "CDC (2 Yaş / 24 Ay Basamakları), AAP & NHS"
        )
    )

    fun findById(stageId: String?): DevelopmentalLeapStage? =
        stages.firstOrNull { it.id == stageId }
}
