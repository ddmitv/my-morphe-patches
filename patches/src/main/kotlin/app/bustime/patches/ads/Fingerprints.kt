package app.bustime.patches.ads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

private const val RESULT_TYPE = "Lc83;"

/**
 * Google Mobile Ads Flutter plugin method call handler.
 *
 * The class is obfuscated, so it is matched by the ad method channel names it handles.
 * The signature is `onMethodCall(MethodCall, Result)` where both types are obfuscated.
 */
object GoogleMobileAdsOnMethodCallFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L"),
    strings = listOf(
        "loadInterstitialAd",
        "loadBannerAd",
        "loadNativeAd",
        "loadRewardedAd",
        "MobileAds#initialize"
    )
)

object YandexLoadBannerCommandHandlerFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mobile/ads/flutter/banner/command/LoadBannerCommandHandler;",
    name = "handleCommand",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Object;", RESULT_TYPE)
)

object YandexLoadNativeCommandHandlerFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mobile/ads/flutter/nativead/command/LoadNativeCommandHandler;",
    name = "handleCommand",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Object;", RESULT_TYPE)
)

object YandexInterstitialLoadAdFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mobile/ads/flutter/interstitial/InterstitialAdLoaderCommandHandlerProvider;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;", RESULT_TYPE)
)

object YandexRewardedLoadAdFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mobile/ads/flutter/rewarded/RewardedAdLoaderCommandHandlerProvider;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;", RESULT_TYPE)
)

object YandexAppOpenLoadAdFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mobile/ads/flutter/appopenad/AppOpenAdLoaderCommandHandlerProvider;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;", RESULT_TYPE)
)

/**
 * Native bridge that builds the app integrity / install-source trust report.
 */
object PlatformConfigTrustReportFingerprint : Fingerprint(
    definingClass = "Lcom/indie/bustime/PlatformConfigBridge\$Companion;",
    name = "computeTrustReport",
    returnType = "Ljava/util/Map;",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("sigHashBase64", "signatureHashesBase64", "deviceRooted")
)

/**
 * Handler of the `com.indie.bustime/store_detector` channel's
 * `getInstallerPackage` method.
 */
object StoreDetectorInstallerFingerprint : Fingerprint(
    definingClass = "Lcom/indie/bustime/MainActivity;",
    name = "J",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Lcom/indie/bustime/MainActivity;", "L", "L"),
    strings = listOf("getInstallerPackage")
)
