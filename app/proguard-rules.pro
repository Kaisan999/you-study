# Keep rules for ApexStudy (Ka17aan Apps)
-keepattributes *Annotation*
-keepattributes JavascriptInterface

-keepclassmembers class com.ka17aan.youstudy.ui.screens.PlayerBridge {
    @android.webkit.JavascriptInterface <methods>;
}

-dontwarn kotlin.reflect.**
