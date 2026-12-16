/*
 * KosiStream — Wikimedia Commons Open Video
 * Uses the official MediaWiki API and only returns files whose own
 * metadata declares Public Domain, CC0, CC BY, or CC BY-SA.
 * Verify item-level rights before reuse; metadata is not legal advice.
 */

function clean(value) {
  return String(value || "").replace(/[\u0000-\u001f]/g, " ").trim();
}

function norm(value) {
  return clean(value).replace(/^File:/i, "").toLowerCase()
    .replace(/\.[a-z0-9]{2,5}$/i, "")
    .replace(/[^a-z0-9]+/g, " ")
    .replace(/\s+/g, " ")
    .trim();
}

function allowedLicense(meta) {
  const shortName = clean(meta && meta.LicenseShortName && meta.LicenseShortName.value).toLowerCase();
  const url = clean(meta && meta.LicenseUrl && meta.LicenseUrl.value).toLowerCase();
  const terms = clean(meta && meta.UsageTerms && meta.UsageTerms.value).toLowerCase();
  return shortName.indexOf("public domain") >= 0 ||
    shortName === "cc0" ||
    /creativecommons\.org\/publicdomain\/zero\//.test(url) ||
    /creativecommons\.org\/licenses\/by\/4\.0/.test(url) ||
    /creativecommons\.org\/licenses\/by-sa\/4\.0/.test(url) ||
    terms === "public domain" || terms === "cc0" ||
    terms.indexOf("creative commons attribution 4.0") >= 0 ||
    terms.indexOf("creative commons attribution-sharealike 4.0") >= 0;
}

async function getMovieDetails(tmdbId) {
  if (typeof TMDB_API_KEY === "undefined" || !TMDB_API_KEY) return null;
  const url = "https://api.themoviedb.org/3/movie/" +
    encodeURIComponent(String(tmdbId)) + "?api_key=" + encodeURIComponent(TMDB_API_KEY);
  const response = await fetch(url);
  if (!response.ok) return null;
  const data = await response.json();
  const title = clean(data && (data.title || data.original_title));
  const date = clean(data && data.release_date);
  const year = date.slice(0, 4);
  if (!title || !/^\d{4}$/.test(year)) return null;
  return { title: title, year: year };
}

function exactFileTitle(fileTitle, title, year) {
  const actual = norm(fileTitle);
  const expected = norm(title + " " + year);
  const base = norm(title);
  return actual === expected || actual === base;
}

async function searchCommons(movie) {
  const terms = '"' + movie.title + '" ' + movie.year + " filemime:video";
  const url = "https://commons.wikimedia.org/w/api.php?action=query&format=json" +
    "&generator=search&gsrsearch=" + encodeURIComponent(terms) +
    "&gsrnamespace=6&gsrlimit=30&prop=imageinfo&iiprop=url%7Csize%7Cmime%7Cextmetadata";
  const response = await fetch(url, {
    headers: { "Accept": "application/json" }
  });
  if (!response.ok) return [];
  const data = await response.json();
  const pages = data && data.query && data.query.pages ? data.query.pages : {};
  return Object.keys(pages).map(function (key) {
    const page = pages[key];
    const info = page && page.imageinfo && page.imageinfo[0] ? page.imageinfo[0] : null;
    return { page: page, info: info };
  }).filter(function (entry) {
    const page = entry.page;
    const info = entry.info;
    if (!page || !info || !info.url || !info.mime) return false;
    if (["video/webm", "video/mp4", "video/ogg"].indexOf(clean(info.mime).toLowerCase()) < 0) return false;
    if (!exactFileTitle(page.title, movie.title, movie.year)) return false;
    if (!allowedLicense(info.extmetadata || {})) return false;
    return true;
  });
}

async function getStreams(tmdbId, mediaType) {
  try {
    if (String(mediaType || "").toLowerCase() !== "movie") return [];
    const movie = await getMovieDetails(tmdbId);
    if (!movie) return [];
    const matches = await searchCommons(movie);
    const seen = {};
    const output = [];
    matches.sort(function (a, b) {
      return Number(b.info.width || 0) * Number(b.info.height || 0) -
        Number(a.info.width || 0) * Number(a.info.height || 0);
    });
    for (let i = 0; i < matches.length && output.length < 5; i++) {
      const entry = matches[i];
      const info = entry.info;
      const meta = info.extmetadata || {};
      const streamUrl = clean(info.url);
      if (!streamUrl || seen[streamUrl]) continue;
      seen[streamUrl] = true;
      const height = Number(info.height || 0);
      const quality = height ? String(height) + "p" : "Unknown";
      const license = clean(meta.LicenseShortName && meta.LicenseShortName.value) || "Open licence";
      output.push({
        title: movie.title + " (" + movie.year + ")",
        name: clean(entry.page.title).replace(/^File:/, ""),
        url: streamUrl,
        quality: quality,
        language: "Unknown",
        provider: "Wikimedia Commons",
        type: "movie",
        subtitles: [],
        headers: {},
        pageUrl: clean(entry.page.fullurl),
        license: license
      });
    }
    return output;
  } catch (_) {
    return [];
  }
}

module.exports.getStreams = getStreams;
