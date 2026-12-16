/*
 * CinemaOS DASH Lab — test-only provider.
 * Uses public demo assets for player validation; it is not a commercial
 * movie/TV catalogue and must not be presented as the requested title.
 */
var TEST_STREAMS = [
  {
    title: "DASH TEST ONLY — Big Buck Bunny (Akamai)",
    name: "DASH Lab · Big Buck Bunny · Adaptive",
    url: "https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd",
    quality: "Adaptive",
    language: "English",
    provider: "CinemaOS DASH Lab",
    type: "dash"
  },
  {
    title: "DASH TEST ONLY — Tears of Steel (Unified Streaming)",
    name: "DASH Lab · Tears of Steel · Audio/Subtitles",
    url: "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.mpd",
    quality: "Adaptive",
    language: "Multi-audio / subtitles (asset dependent)",
    provider: "CinemaOS DASH Lab",
    type: "dash"
  },
  {
    title: "DASH TEST ONLY — Angel One (Shaka Demo)",
    name: "DASH Lab · Angel One · Multi-audio",
    url: "https://storage.googleapis.com/shaka-demo-assets/angel-one/dash.mpd",
    quality: "Adaptive",
    language: "Multi-audio (asset dependent)",
    provider: "CinemaOS DASH Lab",
    type: "dash"
  }
];

async function getStreams(tmdbId, mediaType, season, episode) {
  // Deliberately returns only clearly-labelled public test assets.
  // It does not claim to resolve the selected movie or episode.
  return TEST_STREAMS.map(function (item) {
    return {
      title: item.title,
      name: item.name,
      url: item.url,
      quality: item.quality,
      language: item.language,
      provider: item.provider,
      type: item.type
    };
  });
}

module.exports = { getStreams: getStreams };
