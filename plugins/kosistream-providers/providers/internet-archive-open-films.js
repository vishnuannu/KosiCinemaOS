/*
 * KosiStream — Internet Archive Open Films
 * Original KosiCinemaOS integration.
 *
 * Uses the public Internet Archive search and metadata APIs. It returns MP4
 * files only when both indexed and item-level metadata declare an allowed
 * Public Domain / Creative Commons licence. Metadata is a screening signal,
 * not a legal guarantee; review each item's rights statement before reuse.
 */

const ALLOWED_LICENSES = [
  "https://creativecommons.org/publicdomain/mark/1.0/",
  "https://creativecommons.org/licenses/by/4.0/",
  "https://creativecommons.org/licenses/by-sa/4.0/"
];

function cleanText(value) {
  return String(value || "").replace(/[\u0000-\u001f]/g, " ").trim();
}

function safeTitle(value) {
  return cleanText(value).replace(/[^a-zA-Z0-9 ]/g, " ").replace(/\s+/g, " ").trim();
}

function normalizeTitle(value) {
  return safeTitle(value).toLowerCase().replace(/\s+/g, " ").trim();
}

function isExactTitleMatch(archiveTitle, requestedTitle, requestedYear) {
  const actual = normalizeTitle(archiveTitle);
  const expected = normalizeTitle(requestedTitle);
  if (!actual || !expected) return false;
  return actual === expected || actual === expected + " " + String(requestedYear);
}

async function getMovieDetails(tmdbId) {
  if (typeof TMDB_API_KEY === "undefined" || !TMDB_API_KEY) return null;
  const endpoint = "https://api.themoviedb.org/3/movie/" +
    encodeURIComponent(String(tmdbId)) + "?api_key=" + encodeURIComponent(TMDB_API_KEY);
  const response = await fetch(endpoint);
  if (!response.ok) return null;
  const data = await response.json();
  const title = safeTitle(data && (data.title || data.original_title));
  const releaseDate = cleanText(data && data.release_date);
  const year = releaseDate.length >= 4 ? releaseDate.slice(0, 4) : "";
  if (!title || !/^\d{4}$/.test(year)) return null;
  return { title: title, year: year };
}

async function searchArchive(title, year) {
  const titleQuery = 'title:"' + title + '"';
  const licenseQuery = ALLOWED_LICENSES.map(function (license) {
    return 'licenseurl:"' + license + '"';
  }).join(" OR ");
  const query = "mediatype:movies AND (" + licenseQuery + ") AND " +
    titleQuery + " AND year:" + year;
  const url = "https://archive.org/advancedsearch.php?q=" +
    encodeURIComponent(query) +
    "&fl[]=identifier&fl[]=title&fl[]=licenseurl&fl[]=year&fl[]=language&rows=20&page=1&output=json";
  const response = await fetch(url, { headers: { "Accept": "application/json" } });
  if (!response.ok) return [];
  const data = await response.json();
  const docs = data && data.response && Array.isArray(data.response.docs)
    ? data.response.docs : [];
  return docs.filter(function (item) {
    const itemYear = cleanText(item && item.year).slice(0, 4);
    return itemYear === year && isExactTitleMatch(item && item.title, title, year);
  });
}

async function getPlayableFiles(item, requestedTitle, requestedYear) {
  const identifier = cleanText(item && item.identifier);
  if (!identifier) return [];
  const response = await fetch("https://archive.org/metadata/" + encodeURIComponent(identifier), {
    headers: { "Accept": "application/json" }
  });
  if (!response.ok) return [];
  const record = await response.json();
  const metadata = record && record.metadata ? record.metadata : {};
  const itemLicense = cleanText(metadata.licenseurl).replace(/\/$/, "") + "/";
  if (ALLOWED_LICENSES.indexOf(itemLicense) < 0) return [];

  const metadataYear = cleanText(metadata.year || item.year).slice(0, 4);
  const metadataTitle = cleanText(metadata.title || item.title);
  if (metadataYear !== requestedYear ||
      !isExactTitleMatch(metadataTitle, requestedTitle, requestedYear)) return [];

  const files = Array.isArray(record.files) ? record.files : [];
  const expectedFilePrefix = normalizeTitle(requestedTitle + " " + requestedYear);
  return files.filter(function (file) {
    const name = cleanText(file && file.name);
    const normalizedName = normalizeTitle(name.replace(/\\.[^.]+$/, ""));
    const format = cleanText(file && file.format).toLowerCase();
    const filenameMatches = normalizedName.indexOf(expectedFilePrefix) === 0;
    return filenameMatches && /\.mp4$/i.test(name) &&
      (format.indexOf("mpeg4") >= 0 || format.indexOf("h.264") >= 0 || format.indexOf("mp4") >= 0) &&
      file.source !== "metadata";
  }).slice(0, 3).map(function (file) {
    const name = cleanText(file.name);
    const filenameQuality = (name.match(/(2160|1440|1080|720|480)p/i) || [])[0];
    const quality = filenameQuality || (cleanText(file.height) ? String(file.height) + "p" : "MP4");
    return {
      title: metadataTitle,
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
    const movie = await getMovieDetails(tmdbId);
    if (!movie) return [];
    const items = await searchArchive(movie.title, movie.year);
    const output = [];
    const seen = {};
    for (let i = 0; i < items.length && output.length < 5; i++) {
      const streams = await getPlayableFiles(items[i], movie.title, movie.year);
      for (let j = 0; j < streams.length && output.length < 5; j++) {
        const key = streams[j].url;
        if (!seen[key]) {
          seen[key] = true;
          output.push(streams[j]);
        }
      }
    }
    return output;
  } catch (_) {
    return [];
  }
}

module.exports.getStreams = getStreams;
