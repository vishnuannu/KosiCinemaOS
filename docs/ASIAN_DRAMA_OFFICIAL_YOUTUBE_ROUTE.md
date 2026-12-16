# Official Asian Drama Sources — KosiCinemaOS

Checked: 2026-12-16

## Direction

Proceed without iQIYI partner access. Do not wait for iQIYI approval and do not build a scraper for commercial streaming sites.

The first practical source route is **official studio / broadcaster YouTube uploads**. This is a discovery-and-official-embed integration, not a direct stream URL provider.

## What is technically supported

- Official studios and broadcasters publish some complete Asian drama episodes on their own YouTube channels. Availability varies by title and territory; every result must be checked against the official channel and episode/playlist.
- The YouTube IFrame Player API supports embedded playback and JavaScript playback controls.
- Android's official Media3/ExoPlayer documentation explicitly says YouTube watch URLs cannot be played directly by ExoPlayer; use the YouTube IFrame Player API instead.
- YouTube embedded-player policies require the official player UI and branding to remain unobscured, an adequately sized player viewport, and app identity / Referer handling in WebView integrations.

References:
- https://developers.google.com/youtube/iframe_api_reference
- https://developers.google.com/youtube/terms/required-minimum-functionality
- https://developer.android.com/media/media3/exoplayer/troubleshooting
- https://www.saymei.app/guides/where-to-watch-chinese-dramas (third-party research guide; use only as a lead, verify each channel directly)

## Proposed implementation

### 1. Discovery provider
- Add a provider that searches only verified official studio/broadcaster channels and their public playlists.
- Prefer full-episode playlists; exclude trailers, clips, fan uploads, unofficial reuploads and unrelated title matches.
- Store source channel ID, video ID, playlist ID, title, episode number, original language, available subtitle tracks (when exposed), region notes, and official channel URL.
- Do not claim Hindi audio/subtitles unless the video metadata/player actually exposes them.
- Use YouTube Data API only within its published terms and quota. Keep API credentials out of source control and the APK.

### 2. Playback route
- Add a separate Android YouTube embed playback screen using the official IFrame Player API in Android WebView.
- Do not pass YouTube watch URLs to Media3/ExoPlayer and do not extract hidden media URLs.
- Keep YouTube player controls, branding and required playback behavior intact. Do not overlay KosiCinemaOS controls over the player.
- If a video is unavailable in India, age-restricted, private, removed, or embedding-disabled, show the official YouTube open action / unavailable state; never attempt a bypass.

### 3. Country and catalogue scope
- Initial focus: Korean, Chinese, Japanese and Thai drama.
- No anime.
- Hindi dubbed is a preference, not a promise: show it only when an official audio track is confirmed. Otherwise label original audio and the subtitles actually available.
- Region availability must be checked per video; rights vary by territory.

## Explicit non-goals

- No iQIYI SDK, API or partner approval dependency.
- No scraping of iQIYI, WeTV, Viki, Viu, Youku or other paid-platform private endpoints.
- No DRM, login, paywall, geo-restriction or embedding restriction bypass.
- No direct YouTube media URL extraction or playback through Media3.

## Codebase integration gates

Before changing app source, inspect the current navigation/player architecture and implement a distinct YouTube embed destination. The existing JS scraper contract returns ordinary stream URLs and is not sufficient to represent a YouTube IFrame player session. Do not register a YouTube provider as an ordinary MP4/HLS stream scraper.

## Current status

This document records the chosen implementation route only. It does not claim the provider or player has been implemented or tested yet.
