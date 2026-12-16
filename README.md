# 🧩 ddmitv Morphe Patches

Morphe patches for Android apps I use.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/ddmitv/my-morphe-patches

<a href="https://morphe.software/add-source?github=ddmitv/my-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/ddmitv/my-morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Bustime**](PATCHES.md#bustime-comindiebustime) | 1 | `1.1.6` | [`com.indie.bustime`](https://play.google.com/store/apps/details?id=com.indie.bustime) |
<!-- PATCHES_END -->

## 🛠️ Development

- Build patches: `./gradlew buildAndroid`
- Output: `patches/build/libs/patches-*.mpp`
- Test locally in Morphe Manager by copying the `.mpp` to the device and adding it as a local patch source.
- Each app has its own package under `patches/src/main/kotlin/app/<appname>/patches/` (with a `shared/` package for app-wide constants and fingerprints).

Releases are created automatically from conventional commits (`feat:`, `fix:`, ...) on the `main` and `dev` branches by the GitHub Actions workflow.

## 📜 License

ddmitv Morphe Patches are licensed under the [GNU General Public License v3.0](LICENSE)
