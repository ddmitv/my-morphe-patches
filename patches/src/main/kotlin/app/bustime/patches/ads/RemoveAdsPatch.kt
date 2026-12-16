package app.bustime.patches.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.bustime.patches.shared.Constants.COMPATIBILITY_BUSTIME

// SHA-256 (Base64) of the official signing certificate DER.
private const val OFFICIAL_SIGNATURE_SHA256 = "b1ilxmo53DDWv9sQr830AMV0I4H11rtHoCif34SX1RM="

// apkEntryDigest of the official 1.1.6 base APK.
private const val OFFICIAL_APK_ENTRY_DIGEST = "jZBoPygqW8V61VMcpEH5RQ0xgKZtCvGOFHyLsb5soqo="

private const val PLAY_STORE_PACKAGE = "com.android.vending"

/**
 * Blocks every ad load request made through the Flutter ad plugins
 * (`google_mobile_ads` and `yandex_mobileads`) while returning the failure
 * responses the Dart side expects, and reports an official Google Play install
 * with the official signing certificate so the app's anti-tamper check does not
 * show its "unofficial source" dialog.
 *
 * The app is a Flutter app, so the ad UI and trust logic live in Dart (libapp.so).
 * Both read their data from the native bridges patched here.
 */
@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Blocks AdMob and Yandex ad load requests and bypasses the install-source check.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BUSTIME)

    execute {
        // Native trust report ("com.indie.bustime/platform_config" channel):
        // Replace the whole computed report with the official Google Play values.
        PlatformConfigTrustReportFingerprint.method.addInstructions(
            0,
            trustReportBlock()
        )

        // "com.indie.bustime/store_detector" channel: report the Play Store package.
        StoreDetectorInstallerFingerprint.method.addInstructions(
            0,
            """
                const-string t0, "$PLAY_STORE_PACKAGE"
                invoke-interface {p2, t0}, Lc83;->success(Ljava/lang/Object;)V
                return-void
            """
        )

        // Google Mobile Ads Flutter plugin:
        // Intercept every "load*" method call (banner, native, interstitial,
        // rewarded, app open, ...) and reply with an error to Dart.
        GoogleMobileAdsOnMethodCallFingerprint.method.addInstructions(
            0,
            """
                iget-object t0, p1, Lv73;->a:Ljava/lang/String;
                if-eqz t0, :morphe_not_ad_load
                const-string t1, "load"
                invoke-virtual {t0, t1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                move-result t0
                if-eqz t0, :morphe_not_ad_load
                const/4 t0, 0x0
                const-string t1, "ad_blocked"
                const-string t2, "Ads disabled by patch"
                invoke-interface {p2, t1, t2, t0}, Lc83;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V
                return-void
                :morphe_not_ad_load
            """
        )

        // Yandex Flutter plugin: banner load command.
        YandexLoadBannerCommandHandlerFingerprint.method.addInstructions(
            0,
            yandexEventListenerBlock(
                listenerField = "Lcom/yandex/mobile/ads/flutter/banner/command/LoadBannerCommandHandler;->listener:Lcom/yandex/mobile/ads/flutter/banner/BannerAdEventListener;"
            )
        )

        // Yandex Flutter plugin: native ad load command.
        YandexLoadNativeCommandHandlerFingerprint.method.addInstructions(
            0,
            yandexEventListenerBlock(
                listenerField = "Lcom/yandex/mobile/ads/flutter/nativead/command/LoadNativeCommandHandler;->listener:Lcom/yandex/mobile/ads/flutter/nativead/NativeAdEventListener;"
            )
        )

        // Yandex Flutter plugin: interstitial ad loader.
        YandexInterstitialLoadAdFingerprint.method.addInstructions(
            0,
            yandexFullscreenLoaderBlock()
        )

        // Yandex Flutter plugin: rewarded ad loader.
        YandexRewardedLoadAdFingerprint.method.addInstructions(
            0,
            yandexFullscreenLoaderBlock()
        )

        // Yandex Flutter plugin: app open ad loader.
        YandexAppOpenLoadAdFingerprint.method.addInstructions(
            0,
            yandexFullscreenLoaderBlock()
        )
    }
}

/**
 * Builds the trust report map that `PlatformConfigBridge$Companion.computeTrustReport`
 * normally computes from the package manager, the APK signing block and root/tamper checks.
 */
private fun trustReportBlock() = """
    new-instance t0, Ljava/util/LinkedHashMap;
    invoke-direct {t0}, Ljava/util/LinkedHashMap;-><init>()V

    const-string t1, "sigHashBase64"
    const-string t2, "$OFFICIAL_SIGNATURE_SHA256"
    invoke-virtual {t0, t1, t2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "signatureHashesBase64"
    invoke-static {t2}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
    move-result-object t3
    invoke-virtual {t0, t1, t3}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "packageName"
    const-string t2, "com.indie.bustime"
    invoke-virtual {t0, t1, t2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "debuggable"
    sget-object t2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    invoke-virtual {t0, t1, t2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "installer"
    const-string t2, "$PLAY_STORE_PACKAGE"
    invoke-virtual {t0, t1, t2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "apkSignatureHashesBase64"
    const-string t2, "$OFFICIAL_SIGNATURE_SHA256"
    invoke-static {t2}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
    move-result-object t3
    invoke-virtual {t0, t1, t3}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "apkSignatureReadOk"
    sget-object t2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    invoke-virtual {t0, t1, t2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "apkSignatureFailureReason"
    const/4 t2, 0x0
    invoke-virtual {t0, t1, t2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "apkEntryDigest"
    const-string t2, "$OFFICIAL_APK_ENTRY_DIGEST"
    invoke-virtual {t0, t1, t2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "apkIntegrityReadOk"
    sget-object t2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    invoke-virtual {t0, t1, t2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "apkIntegrityFailureReason"
    const/4 t2, 0x0
    invoke-virtual {t0, t1, t2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "hasTestKeyFiles"
    sget-object t2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    invoke-virtual {t0, t1, t2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "hasLuckySignatureWrapper"
    sget-object t2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    invoke-virtual {t0, t1, t2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "tamperFlags"
    invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
    move-result-object t3
    invoke-virtual {t0, t1, t3}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "deviceRooted"
    sget-object t2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    invoke-virtual {t0, t1, t2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string t1, "rootDetectionFlags"
    invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
    move-result-object t3
    invoke-virtual {t0, t1, t3}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    return-object t0
"""

/**
 * Emits the Yandex "onAdFailedToLoad" event on the banner/native event listener
 * and acknowledges the load command.
 *
 * The listener field holds a `BannerAdEventListener` or `NativeAdEventListener`,
 * both of which extend `EventListener`.
 */
private fun yandexEventListenerBlock(listenerField: String) = """
    new-instance t0, Lcom/yandex/mobile/ads/common/AdRequestError;
    const/4 t1, 0x0
    const-string t2, "Ads disabled by patch"
    const/4 t3, 0x0
    invoke-direct {t0, t1, t2, t3}, Lcom/yandex/mobile/ads/common/AdRequestError;-><init>(ILjava/lang/String;Ljava/lang/String;)V
    iget-object t4, p0, $listenerField
    invoke-virtual {t4, t0}, Lcom/yandex/mobile/ads/flutter/EventListener;->onAdFailedToLoad(Lcom/yandex/mobile/ads/common/AdRequestError;)V
    invoke-static {p3}, Lcom/yandex/mobile/ads/flutter/util/MethodChannelUtilKt;->success(Lc83;)V
    return-void
"""

/**
 * Emits the Yandex "onAdFailedToLoad" event for the given request id and
 * acknowledges the load command.
 *
 * The Dart fullscreen ad loaders complete their pending request using the
 * `requestId` from the load arguments, so the event carries it back.
 */
private fun yandexFullscreenLoaderBlock() = """
    instance-of t0, p1, Ljava/util/Map;
    if-eqz t0, :morphe_block
    move-object t0, p1
    check-cast t0, Ljava/util/Map;
    const-string t1, "requestId"
    invoke-interface {t0, t1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object t1
    instance-of t2, t1, Ljava/lang/Number;
    if-eqz t2, :morphe_block
    check-cast t1, Ljava/lang/Number;
    invoke-virtual {t1}, Ljava/lang/Number;->intValue()I
    move-result t2
    const-string t3, "adUnitId"
    invoke-interface {t0, t3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object t3
    instance-of t4, t3, Ljava/lang/String;
    if-eqz t4, :morphe_no_adunit
    check-cast t3, Ljava/lang/String;
    goto :morphe_has_adunit
    :morphe_no_adunit
    const/4 t3, 0x0
    :morphe_has_adunit
    new-instance t4, Lcom/yandex/mobile/ads/common/AdRequestError;
    const/4 t5, 0x0
    const-string t6, "Ads disabled by patch"
    invoke-direct {t4, t5, t6, t3}, Lcom/yandex/mobile/ads/common/AdRequestError;-><init>(ILjava/lang/String;Ljava/lang/String;)V
    invoke-virtual {p0, t2, t4}, Lcom/yandex/mobile/ads/flutter/LoadListener;->onAdFailedToLoad(ILcom/yandex/mobile/ads/common/AdRequestError;)V
    :morphe_block
    invoke-static {p2}, Lcom/yandex/mobile/ads/flutter/util/MethodChannelUtilKt;->success(Lc83;)V
    return-void
"""
