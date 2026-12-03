# Keep JavascriptInterface methods for WebView editor bridge
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
