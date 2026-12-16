# ddmitv Morphe Patches

Personal Morphe patches for Android apps.

## Use in Morphe Manager

Add this repo as a patch source:

**<https://github.com/ddmitv/my-morphe-patches>**

Or use the deep link: <https://morphe.software/add-source?github=ddmitv/my-morphe-patches>

Morphe Manager reads `patches-bundle.json` from the `main` branch and downloads `patches.mpp`.

## Add patches for another app

Create a package for each app under:

```
patches/src/main/kotlin/app/<appname>/patches/
```

Current apps:

- `app/bustime` — Bustime (`com.indie.bustime`)

## Build and publish a new bundle

```bash
./update-bundle.sh          # rebuild, or ./update-bundle.sh 1.0.1 to bump the version
git add .
git commit -m "update patches"
git push
```

The script rebuilds the patches, copies the `.mpp` to the repo root as `patches.mpp`, and updates `patches-bundle.json` with a new timestamp.

## Test locally on phone

Copy `patches.mpp` to the phone and add it in Morphe Manager as a **Local** patch source.

## License

GPLv3
