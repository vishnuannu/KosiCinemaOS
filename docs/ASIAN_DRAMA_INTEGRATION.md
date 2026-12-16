# Asian Drama Integration — Verified Implementation Plan

## Scope

KosiCinemaOS Asian Drama coverage is limited to Korean, Chinese, Japanese, and Thai drama content. Anime is out of scope. Playback must remain inside the app; do not expose an unlicensed third-party stream URL as an executable provider.

## Findings (checked 2026-12-16)

### iQIYI official developer platform — first candidate

- Official getting-started page: https://www.iqiyi.com/kszt/GetStarted_Overview.html
- Official developer documentation: https://www.iqiyi.com/kszt/Developer_Documentation.html
- The platform documents Video, Channel, Album, Query APIs and a Player SDK.
- API/SDK access is not anonymous: a developer account must be applied for and approved; an APP ID, API access, API key and access token are required.
- The separately documented Android TV Player SDK exposes its own player lifecycle and media interfaces. This is an SDK-hosted player, not proof that iQIYI playback URLs can be passed into KosiCinemaOS's existing Media3/ExoPlayer.
- Therefore, do not implement an ExoPlayer resolver or mark iQIYI as executable until the provider grants access and its integration terms explicitly permit the intended in-app playback model.

## Integration gates

1. Obtain approved developer access and the relevant API/Player SDK documentation and credentials from iQIYI.
2. Confirm permitted content territories, catalogue access, playback rights, attribution, authentication, ads, and whether the SDK may be embedded in this app.
3. Confirm Android compatibility and whether playback must use the iQIYI SDK player or can use the existing internal Media3 player.
4. Only after those checks, implement:
   - country/language catalogue metadata (Korean, Chinese, Japanese, Thai);
   - title search and series/season/episode mapping;
   - approved playback hand-off using the provider's documented player method;
   - subtitle/audio metadata only when returned and licensed by the provider;
   - graceful unavailable/region-restricted states.
5. Add the provider to the executable manifest only after a real end-to-end playback test on a device.

## Rejected shortcuts

- Third-party aggregation APIs that claim to return HLS/MP4 from multiple commercial services are not accepted as a source until their rights, provider authorization, terms, and redistribution/playback permissions are independently verified.
- Do not scrape consumer streaming sites, extract private playback endpoints, bypass login/paywalls/DRM, or disguise an external web player as internal playback.
- Official YouTube catalogues can be linked or played with the official YouTube player where permitted; their streams must not be extracted for Media3/ExoPlayer.

## Current status

- Research and implementation gates documented.
- No Asian drama provider is yet executable or verified for internal playback.
- No APK change is made by this planning document.
- Next technical milestone: confirm approved iQIYI developer/Player SDK access and its Android playback contract; then implement against the actual documented API rather than guessing endpoints.
