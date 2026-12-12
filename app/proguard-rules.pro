# ProGuard / R8 rules for Distribuidora Pollo Rey - Vendedor Foráneo

# Keep Room entities and DAOs
-keep class hn.pollorey.vendedorforaneo.data.local.** { *; }

# Keep Zebra Link-OS SDK classes if ZSDK_ANDROID_API.jar is added to app/libs/
-keep class com.zebra.sdk.** { *; }
-dontwarn com.zebra.sdk.**
