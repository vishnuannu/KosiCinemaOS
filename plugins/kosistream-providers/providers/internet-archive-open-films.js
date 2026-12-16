/*
 * KosiStream — Internet Archive Open Films
 * Original integration code for KosiCinemaOS.
 *
 * Searches only Internet Archive movie items whose indexed and item-level
 * licence URL is Public Domain Mark 1.0, CC BY 4.0, or CC BY-SA 4.0.
 * This is a conservative metadata filter, not a legal guarantee: verify
 * each item's rights statement before redistribution or commercial use.
 *
 * This provider does not scrape third-party streaming sites, defeat DRM,
 * bypass authentication, or resolve paywalled/copyright-infringing streams.
 */

const ALLOWED_LICENSES = [
  "https://creativecommons.org/publicdomain/mark/1.0/",
  "https://creativecommons.org/licenses/by/4.0/",
  "https://creativecommons.org/licenses/by-sa/4.0/"
];

function cleanText(value) {
  return String(value || "").replace(/[\\u0000-\\u001f]/g, " ").trim();
}

function escapeSolr(value) {
  return String(value || "").replace(/([+\\-!(){}\\[\\]^"~*?:\\\\/]|&&|\\|\\|)/g, "\\\\$1");
}

async function getMovieTitle(tmdbId) {
  if (typeof TMDB_API_KEY === "undefined" || !TMDB_API_KEY) return null;
  const endpoint = "https://api.themoviedb.org/3/movie/" +
    encodeURIComponent(String(tmdbId)) + "?api_key=" + encodeURIComponent(TMDB_API_KEY);
  const response = await fetch(endpoint);
  if (!response.ok) return null;
  const data = await response.json();
  return cleanText(data && (data.title || data.original_title));
}

async function searchArchive(title) {
  const titleQuery = 'title:"' + escapeSolr(title) + '"';
  const licenseQuery = ALLOWED_LICENSES.map(function (license) {
    return 'licenseurl:"' + license + '"';
  }).join(" OR ");
  const query = "mediatype:movies AND (" + licenseQuery + ") AND " + titleQuery;
  const url = "https://archive.org/advancedsearch.php?q=" +
    encodeURIComponent(query) +
    "&fl[]=identifier&fl[]=title&fl[]=licenseurl&fl[]=year&fl[]=language&rows=8&page=1&output=json";
  const response = await fetch(url, { headers: { "Accept": "application/json" } });
  if (!response.ok) return [];
  const data = await response.json();
  return data && data.response && Array.isArray(data.response.docs)
    ? data.response.docs : [];
}

async function getPlayableFiles(item) {
  const identifier = cleanText(item && item.identifier);
  if (!identifier) return [];
  const response = await fetch("https://archive.org/metadata/" + encodeURIComponent(identifier), {
    headers: { "Accept": "application/json" }
  });
  if (!response.ok) return [];
  const record = await response.json();
  const metadata = record && record.metadata ? record.metadata : {};
  const itemLicense = cleanText(metadata.licenseurl).replace(/\\/$/, "") + "/";
  if (ALLOWED_LICENSES.indexOf(itemLicense) < 0) return [];

  const files = Array.isArray(record.files) ? record.files : [];
  return files.filter(function (file) {
    const name = cleanText(file && file.name);
    const format = cleanText(file && file.format).toLowerCase();
    return /\\.mp4$/i.test(name) &&
      (format.indexOf("mpeg4") >= 0 || format.indexOf("h.264") >= 0 || format.indexOf("mp4") >= 0) &&
      file.source !== "metadata";
  }).slice(0, 3).map(function (file) {
    const name = cleanText(file.name);
    const quality = cleanText(file.height) ? String(file.height) + "p" :
      (name.match(/(2160|1440|1080|720|480)p/i) || [])[0] || "MP4";
    return {
      title: cleanText(metadata.title || item.title || identifier),
      name: name,
      url: "https://archive.org/download/" + encodeURIComponent(identifier) + "/" +
        name.split("/").map(encodeURIComponent).join("/"),
      quality: quality,
      language: cleanText(metadata.language || item.language || "Unknown"),
      provider: "Internet Archive (Open Licence)",
      type: "movie"
    };
  });
}

async function getStreams(tmdbId, mediaType) {
  try {
    if (String(mediaType || "").toLowerCase() !== "movie") return [];
    const title = await getMovieTitle(tmdbId);
    if (!title) return [];
    const items = await searchArchive(title);
    const output = [];
    for (let i = 0; i < items.length && output.length < 5; i++) {
      const streams = await getPlayableFiles(items[i]);
      for (let j = 0; j < streams.length && output.length < 5; j++) {
        output.push(streams[j]);
      }
    }
    return output;
  } catch (_) {
    return [];
  }
}

module.exports.getStreams = getStreams;
