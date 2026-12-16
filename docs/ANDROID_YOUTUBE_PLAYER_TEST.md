# Official YouTube Player — Android test entry point

The Android player is registered as a non-exported in-app Activity and is launched through the app's existing deep-link handoff.

## Deep link

Use this URI after the app is installed:

`cinemaos://youtube?id=VIDEO_ID&title=Episode%201`

- `id` must be an 11-character YouTube video ID.
- `title` is optional and is display-only.
- The app opens the official YouTube IFrame player inside Android WebView.
- YouTube's own player controls and branding remain visible.
- YouTube playback is not converted to an MP4/HLS URL and is not sent to Media3.

## Current implementation boundary

Implemented:
- Android WebView player Activity.
- Manifest registration.
- MainActivity deep-link dispatch.

Not implemented yet:
- In-app Asian Drama discovery/catalogue screen.
- Verified official channel/playlist catalogue.
- Episode selection that passes the selected video ID to this deep link.
- Fullscreen custom-view handling and Android TV remote/device validation.

## Policy and playback notes

YouTube's embedded player requires an identifying Referer in WebView integrations. The player uses `loadDataWithBaseURL` with the app package identity as the base URL. The embedded player must retain its native controls and meet YouTube's minimum viewport requirements.

References:
- https://developers.google.com/youtube/iframe_api_reference
- https://developers.google.com/youtube/terms/required-minimum-functionality
