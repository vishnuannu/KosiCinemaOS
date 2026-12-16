# Asian Drama SDK Feasibility — KosiCinemaOS

Checked: 2026-12-16

## Decision

Do not add an iQIYI scraper or a guessed HLS/MP4 resolver. The only official playback path found so far is an iQIYI-controlled SDK/player integration, subject to partner approval and technical confirmation. This is not the same as adding a normal KosiCinemaOS JS scraper.

## What the official documentation establishes

1. The iQIYI Developer Platform lists Video, Channel, Album, Query APIs and Player SDK. Its getting-started instructions require developer-account application and approval, then APP ID and application for access to the desired API. API key/access token are also required.
   - https://www.iqiyi.com/kszt/GetStarted_Overview.html
   - https://www.iqiyi.com/kszt/Developer_Documentation.html

2. iQIYI publishes a separate Android TV playback SDK reference. It describes a native player API with initialization, player creation, media data source, display surface, async prepare, playback controls and next-episode data source. This confirms that an in-app SDK-owned player is technically a documented model; it does not establish that the SDK is freely distributable or approved for this app.
   - https://dev.tv.iqiyi.com/sdk/sdk-api.html

3. iQIYI's SDK integration material describes integrating its SDK into a third-party playback app, but the related FAQ is labelled for operator-specific integrations and includes packaging/ABI caveats. This is a strong signal that commercial/partner onboarding and exact device compatibility must be checked before implementation.
   - https://developer.vip.iqiyi.com/custom/openPlatform/other/methodDescription.html
   - https://dev.tv.iqiyi.com/faq/Integrate/

## KosiCinemaOS codebase implications

- KosiCinemaOS is a Kotlin Multiplatform project with an Android application module (androidApp) consuming :composeApp.
- The Android app has full and playstore product flavors; the CI APK workflow builds fullRelease.
- The plugin runtime is a JS scraper interface that returns stream URLs for the app's existing playback path. It cannot safely represent a proprietary SDK-owned playback session as a normal URL result.
- Therefore, an iQIYI SDK integration, if approved, belongs in the Android-only application layer (or an Android-specific source set), not in the common JS provider runtime.
- Keep the existing Media3 player unchanged for other providers. Add a separate provider-owned player route only if iQIYI explicitly authorizes SDK embedding and the license permits the target distribution.

## Proposed implementation after written approval

### A. Provider/catalogue adapter
- Query only documented API endpoints.
- Normalize approved titles into KosiCinemaOS title metadata: provider ID, original title, localized title, origin country, language, poster, synopsis, release year, series/season/episode identifiers.
- Never persist access tokens in source control or ship a server secret in the APK. Use the provider's prescribed client authentication model.

### B. Playback adapter
- Add an Android-only interface such as LicensedProviderPlayback.
- Implement IqiyiPlaybackAdapter against the exact approved SDK artifact and documented initialization/player lifecycle.
- Pass only provider-issued media identifiers/tokens to the SDK; do not reverse-engineer private playback URLs.
- Surface SDK login, membership, region and playback errors to the app without attempting to bypass them.
- Keep the playback session inside the app, while acknowledging it is the provider's SDK player view rather than the existing Media3 engine.

### C. Validation gates
- Written permission for third-party app embedding and distribution.
- Approved API/SDK access and redistributable Android SDK artifact.
- Confirm supported Android versions, CPU ABIs, phones/tablets versus Android TV, target SDK compatibility, signing/obfuscation requirements and release-store policy.
- Confirm territory restrictions for India, catalogue rights, free/VIP entitlements, ads, subtitles and audio-track access.
- Build a small Android-only spike and verify initialization, title lookup, episode launch, next episode, seek, audio/subtitle controls and lifecycle release on an actual device.
- Only then register a visible executable provider and ship an APK.

## Alternative provider status

WeTV/Tencent Video has not yielded a public partner API or a documented third-party consumer-stream playback SDK in the sources checked. Do not treat generic Tencent Cloud VOD SDK documentation as authorization to play WeTV catalogue content.

## Current status

- Feasibility and architecture assessed.
- No unauthorized endpoints, stream extraction or placeholder provider added.
- No Android source/dependency change made because the required approved SDK artifact and integration terms are not available.
- Next external dependency: iQIYI partner approval and written confirmation of the SDK distribution/playback terms for KosiCinemaOS.