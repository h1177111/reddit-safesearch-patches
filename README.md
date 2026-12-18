# Reddit SafeSearch Patches

Morphe patches for Reddit (`com.reddit.frontpage`) that lock age gate, NSFW and safe search settings on.

## How to use these patches

Click the button below, or add this repo URL to Morphe Manager: https://github.com/h1177111/reddit-safesearch-patches

<a href="https://morphe.software/add-source?github=h1177111/reddit-safesearch-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches

- **Reddit SafeSearch Lock**: locks Reddit age gate, NSFW and safe search settings on, and removes the Google sign-in option. It does not change `Link.getOver18()`, so Reddit feed filtering keeps working.

<!-- PATCHES_START -->
> **[v1.1.1](https://github.com/h1177111/reddit-safesearch-patches/releases/tag/v1.1.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Reddit**](PATCHES.md#reddit-comredditfrontpage) | 1 | `2026.50.0` | [`com.reddit.frontpage`](https://play.google.com/store/apps/details?id=com.reddit.frontpage) |
<!-- PATCHES_END -->

### Building locally

- Run `./gradlew buildAndroid`
- The built patches `.mpp` file is found in `patches/build/libs/patches-*.mpp`
- Patch the `.mpp` file using [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## License

Reddit SafeSearch Patches are licensed under the [GNU General Public License v3.0](LICENSE).
