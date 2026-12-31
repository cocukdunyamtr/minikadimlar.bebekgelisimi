# ==============================================================================
# Minik Adımlar - R8 / ProGuard Kuralları (Release Optimizasyon & Karartma)
# ==============================================================================

# 1. Play Console hata ayıklama (mapping.txt ile sembolleştirme) için satır numaralarını koru,
# orijinal dosya yollarını gizle.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Kotlin, Coroutines, Annotation, Reflection ve Generic imzalar için gerekli öznitelikler
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,Exceptions

# 2. @Keep ile işaretli sınıflar ve üyeler (Firestore toObject ve reflection modelleri)
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# 3. Cloud Firestore & Domain Modelleri (UserProfile, BabyProfile vb.)
-keep class com.example.domain.UserProfile { *; }
-keep class com.example.domain.BabyProfile { *; }
-keep @com.google.firebase.firestore.IgnoreExtraProperties class * { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId *;
    @com.google.firebase.firestore.PropertyName *;
    @com.google.firebase.firestore.ServerTimestamp *;
    @com.google.firebase.firestore.Exclude *;
}
-keepclassmembers class com.example.BuildConfig { *; }

# 4. Firebase Core, Auth ve Firestore
-keep class com.google.firebase.provider.FirebaseInitProvider { *; }
-keepclassmembers class * implements com.google.firebase.components.ComponentRegistrar { *; }
-keepclassmembers class com.google.firebase.firestore.** { *; }
-keepclassmembers class com.google.firebase.auth.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn io.grpc.**
-dontwarn io.perfmark.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn javax.annotation.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.conscrypt.**

# 5. Google Giriş (Credential Manager & Google Identity Services)
-keep class androidx.credentials.** { *; }
-keep class * extends androidx.credentials.CredentialProvider { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keepnames class com.google.android.gms.auth.** { *; }
-dontwarn androidx.credentials.**
-dontwarn com.google.android.libraries.identity.googleid.**

# 6. Room Veritabanı & KSP Üretilen Sınıflar
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class com.example.data.local.**_Impl { *; }
-dontwarn androidx.room.**

# 7. DataStore Preferences (Protobuf Lite)
-keep class androidx.datastore.preferences.protobuf.** { *; }
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite { *; }

# 8. Kotlin Coroutines & Compose
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**
-dontwarn kotlin.Metadata

# 9. Coil Görsel Yükleme & OkHttp/Okio
-dontwarn coil.**
-dontwarn okhttp3.**
-dontwarn okio.**

# 10. Android Bileşenleri (Receiver'lar, FileProvider vb.)
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider

# 11. Google AdMob & UMP (User Messaging Platform)
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.ads.mediation.** { *; }
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.gms.ads.**
-dontwarn com.google.ads.mediation.**
-dontwarn com.google.android.ump.**
-dontwarn org.apache.http.**

# 12. Google Play Billing Library
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.**
-dontwarn com.google.android.apps.play.billingtestcompanion.**

# 13. Harici kütüphanelerin opsiyonel JVM/SLF4J uyarılarını bastır
-dontwarn java.lang.invoke.StringConcatFactory
-dontwarn org.slf4j.**
