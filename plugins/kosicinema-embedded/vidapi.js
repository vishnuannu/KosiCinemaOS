/**
 * KosiCinemaOS · VidAPI Embedded Player
 * Uses VidAPI's documented iframe endpoints; playback remains inside app WebView.
 * Service availability, catalog coverage, ads and licensing are controlled by VidAPI.
 */
function getStreams(tmdbId, mediaType, season, episode) {
  var id = String(tmdbId || '').trim().replace(/^tmdb[:/]/i, '');
  if (!/^\d+$/.test(id)) return [];
  var type = String(mediaType || '').toLowerCase();
  var base = 'https://vaplayer.ru/embed/';
  var url;
  if (type === 'movie') {
    url = base + 'movie/' + encodeURIComponent(id) + '?autoplay=1&title=true';
  } else {
    var s = Number(season), e = Number(episode);
    if (!Number.isInteger(s) || s < 1 || !Number.isInteger(e) || e < 1) return [];
    url = base + 'tv/' + encodeURIComponent(id) + '/' + s + '/' + e + '?autoplay=1&title=true';
  }
  return [{
    name: 'VidAPI · Embedded',
    title: 'VidAPI WebView Player',
    url: url,
    provider: 'VidAPI',
    type: 'webview',
    quality: 'Auto'
  }];
}
module.exports = { getStreams: getStreams };
