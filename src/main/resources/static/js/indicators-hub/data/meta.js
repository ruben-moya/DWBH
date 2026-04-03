export function getLocations() {
  return fetch("/api/data/locations", { credentials: "same-origin" })
    .then((response) => response.json())
    .then((data) => data.data);
}

export function getCountries() {
  return fetch("/api/metadata/countries", { credentials: "same-origin" })
    .then((response) => response.json())
    .then((data) => data.data);
}


