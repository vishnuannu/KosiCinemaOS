# KosiStream Providers

A provider directory and executable plugin repository for KosiCinemaOS.

## Executable providers

- **Wikimedia Commons — Open Video**: searches Commons video files by exact movie title and year and accepts only file-level Public Domain, CC0, CC BY 4.0, or CC BY-SA 4.0 metadata. Movie-only; language may be unknown.
- **Internet Archive — Open Films**: searches Internet Archive movie records and returns MP4 files only when both indexed and item-level metadata declare Public Domain Mark 1.0, CC BY 4.0, or CC BY-SA 4.0.
- Movie-only. It does not promise Hindi audio or series coverage; language is taken from item metadata and may be unknown.
- The licence metadata is a screening signal, not a legal guarantee. Review the item's rights statement before reuse or redistribution.

## Install in KosiCinemaOS

Add this repository manifest in Settings → Plugins → Add Repository:

`https://raw.githubusercontent.com/vishnuannu/KosiCinemaOS/cinemaos/plugins/kosistream-providers/manifest.json`

Then refresh the repository and enable **Wikimedia Commons — Open Video** and/or **Internet Archive — Open Films**.

## Scope and limitations

The 24-entry `catalog.json` remains a discovery directory; those names are not executable providers and are not marked working or rights-cleared. The executable Internet Archive provider is a separate, conservative public/open-licence integration.

This repository does not include third-party site scrapers, DRM circumvention, authentication bypasses, paywall bypasses, or extraction of unlicensed copyrighted streams.

## Files

- `catalog.json`: metadata-only directory of candidate provider names.
- `manifest.json`: executable plugin manifest.
- `providers/internet-archive-open-films.js`: original KosiCinemaOS-compatible provider code.
- `providers/wikimedia-commons-open-video.js`: original Commons MediaWiki API provider code.
