# ==============================================================================
# SixQs - ProGuard / R8 Configuration Rules
# ==============================================================================

# ------------------------------------------------------------------------------
# 1. Crashlytics & Stack Trace Deobfuscation
# ------------------------------------------------------------------------------
# Preserve file names, line numbers, annotations, generic signatures, and
# enclosing method metadata for accurate Firebase Crashlytics crash reports
# and reflection-based serialization.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,Exceptions

# ------------------------------------------------------------------------------
# 2. Exception Class Names (Required for UiError.kt runtime inspection)
# ------------------------------------------------------------------------------
# UiError.kt maps exceptions by inspecting `cause::class.simpleName` across the
# throwable cause chain. Keep the class names of these exceptions from being
# obfuscated while still allowing R8 to shrink unused classes.
-keep,allowshrinking,allowoptimization class com.barakah354.sixqs.features.app.exceptions.** { *; }
-keep,allowshrinking,allowoptimization class com.barakah354.sixqs.features.auth.exceptions.** { *; }
-keep,allowshrinking,allowoptimization class com.google.firebase.FirebaseException
-keep,allowshrinking,allowoptimization class com.google.firebase.FirebaseNetworkException
-keep,allowshrinking,allowoptimization class com.google.firebase.FirebaseTooManyRequestsException
-keep,allowshrinking,allowoptimization class com.google.firebase.**.*Exception
-keep,allowshrinking,allowoptimization class kotlinx.coroutines.TimeoutCancellationException
-keep,allowshrinking,allowoptimization class io.ktor.client.**.*Exception

# ------------------------------------------------------------------------------
# 3. Kotlinx Serialization (AI DTOs, Sync Models, Entities, Navigation Routes)
# ------------------------------------------------------------------------------
# Ensure @Serializable classes in the app, their Companion objects, and
# generated $serializer implementations remain intact under R8 full mode.
-keepclassmembers class com.barakah354.sixqs.** {
    @kotlinx.serialization.Serializable <fields>;
}

-if @kotlinx.serialization.Serializable class com.barakah354.sixqs.**
-keepclassmembers class <1> {
    static <1>$Companion Companion;
    <fields>;
}

-if @kotlinx.serialization.Serializable class com.barakah354.sixqs.** {
    static **$* *;
}
-keepclassmembers class <2>$<3> {
    kotlinx.serialization.KSerializer serializer(...);
}

-if @kotlinx.serialization.Serializable class com.barakah354.sixqs.**
-keep class <1>$$serializer {
    *;
}

# Preserve enum values() / valueOf() for serializable and Room-persisted enums
-keepclassmembers enum com.barakah354.sixqs.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ------------------------------------------------------------------------------
# 4. Navigation 3 (NavKey Route Serialization)
# ------------------------------------------------------------------------------
-keepclassmembers class com.barakah354.sixqs.navigation.Route** {
    *;
}

# ------------------------------------------------------------------------------
# 5. Room KMP & Bundled SQLite
# ------------------------------------------------------------------------------
-keep class com.barakah354.sixqs.data.database.AppDatabase** {
    *;
}
-keep class com.barakah354.sixqs.data.database.DataConverter** {
    *;
}
-keep class com.barakah354.sixqs.features.analysis.data.entities.** {
    *;
}
-keep class com.barakah354.sixqs.features.auth.data.entities.** {
    *;
}

# ------------------------------------------------------------------------------
# 6. Firebase (Firestore, Auth, AI Logic, On-Device AI, AppCheck, Config)
# ------------------------------------------------------------------------------
# Keep Firestore model serialization constructors/getters if custom POJOs are used
-keepclassmembers class com.barakah354.sixqs.features.analysis.data.models.** {
    <init>(...);
    <fields>;
}
-keepclassmembers class com.barakah354.sixqs.features.analysis.domain.models.** {
    <init>(...);
    <fields>;
}

# Suppress benign warnings from optional/platform-specific transitive classes
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn sun.misc.Unsafe
