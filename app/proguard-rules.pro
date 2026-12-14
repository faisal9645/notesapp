# Standalone Notes - R8 configuration
-dontoptimize

-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

-dontwarn kotlinx.coroutines.**
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn androidx.compose.**
-dontwarn coil.**
-dontwarn androidx.room.**
-dontwarn com.squareup.moshi.**
-dontwarn okio.**

# Room entities and DAOs
-keep class com.faisal.notes.data.local.** { *; }
-keepclassmembers class com.faisal.notes.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-keepclassmembers class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Dao interface * { *; }
-keep @androidx.room.Entity class * { *; }

# Moshi generated adapters
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
    @com.squareup.moshi.Json <methods>;
}
-keepnames @com.squareup.moshi.JsonClass class **
-keep class **JsonAdapter { <init>(...); }

# Firestore reflection annotations
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
    @com.google.firebase.firestore.Exclude <fields>;
    @com.google.firebase.firestore.Exclude <methods>;
    @com.google.firebase.firestore.IgnoreExtraProperties <fields>;
    @com.google.firebase.firestore.IgnoreExtraProperties <methods>;
}

# Credential Manager & Google Sign-In
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep class androidx.biometric.** { *; }

# BroadcastReceivers
-keep class com.faisal.notes.notifications.NoteReminderReceiver { *; }
-keep class com.faisal.notes.notifications.BootReceiver { *; }

# Compose icons
-keep class androidx.compose.material.icons.** { *; }
