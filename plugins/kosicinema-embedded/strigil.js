/**
 * KosiCinemaOS · Strigil Embedded Player
 * Emits a player URL only; playback is handled by the app's isolated WebView surface.
 * Strigil is a third-party embed service. Availability, catalog coverage and licensing
 * are controlled by that service, not by KosiCinemaOS.
 */
function getStreams(tmdbId, mediaType, season, episode) {
  var id = String(tmdbId || '').trim().replace(/^tmdb[:/]/i, '');
  if (!/^\d+$/.test(id)) return [];
  var type = String(mediaType || '').toLowerCase();
  var url;
  if (type === 'movie') {
    url = 'https://strigil.cc/embed/movie/' + encodeURIComponent(id) + '?autoPlay=true&sub=hi';
  } else {
    var s = Number(season), e = Number(episode);
    if (!Number.isInteger(s) || s < 1 || !Number.isInteger(e) || e < 1) return [];
    url = 'https://strigil.cc/embed/tv/' + encodeURIComponent(id) + '/' + s + '/' + e + '?autoPlay=true&sub=hi';
  }
  return [{
    name: 'Strigil · Embedded',
    title: 'Strigil WebView Player',
    url: url,
    provider: 'Strigil',
    type: 'webview',
    quality: 'Auto',
    language: 'Hindi preferred'
  }];
}
module.exports = { getStreams: getStreams };
