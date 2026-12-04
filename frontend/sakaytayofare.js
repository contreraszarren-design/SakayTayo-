// Fare table for the SakayTayo! route. Every fare is per passenger, between BSU Alangilan and one stop.
// The same fare is used in both directions (stop -> Alangilan and Alangilan -> stop).
// Gas cars (sedan, hatchback) use `gas`; diesel cars (SUV, van, pickup) use `diesel`.
const FARE_HUB = "Batangas State University - Alangilan Campus";
const FARE_STOPS = [
  { name: "SM Lipa",                area: "Lipa, Batangas",      gas: 55, diesel: 40 },
  { name: "Robinsons Lipa",         area: "Lipa, Batangas",      gas: 52, diesel: 38 },
  { name: "Tambo",                  area: "Lipa, Batangas",      gas: 49, diesel: 36 },
  { name: "Banaybanay",             area: "San Jose, Batangas",  gas: 41, diesel: 30 },
  { name: "San Jose (Town Proper)", area: "San Jose, Batangas",  gas: 33, diesel: 25 },
  { name: "Aguila",                 area: "San Jose, Batangas",  gas: 30, diesel: 25 },
  { name: "Calansayan",             area: "San Jose, Batangas",  gas: 25, diesel: 20 },
  { name: "Concepcion",             area: "Batangas City",       gas: 25, diesel: 20 },
  { name: "Mahabang Parang",        area: "Batangas City",       gas: 25, diesel: 20 },
  { name: "Soro Soro",              area: "Batangas City",       gas: 25, diesel: 20 },
  { name: "Balagtas",               area: "Batangas City",       gas: 25, diesel: 20 },
];

// Place list used by every autocomplete: the stops plus the campus.
const FARE_LOCATIONS = [...FARE_STOPS.map(({ name, area }) => ({ name, area })), { name: FARE_HUB, area: "Batangas City" }];
const FARE_PLACE_NAMES = FARE_LOCATIONS.map((p) => p.name);

const fareKey = (s) => String(s || "").trim().toLowerCase();

// Gas = sedan / hatchback. Diesel = SUV / crossover, MPV / van, pickup. Unknown types return null.
function fuelOf(carType) {
  const t = fareKey(carType);
  if (/sedan|hatch/.test(t)) return "gas";
  if (/suv|crossover|mpv|van|pickup|truck/.test(t)) return "diesel";
  return null;
}

// Returns the per-passenger fare in pesos, or null when the route is not Alangilan <-> a listed stop.
function rideFare(from, to, carType) {
  const fuel = fuelOf(carType); if (!fuel) return null;
  const f = fareKey(from), t = fareKey(to), hub = fareKey(FARE_HUB);
  const stopName = f === hub ? t : t === hub ? f : null;
  const stop = stopName && FARE_STOPS.find((s) => fareKey(s.name) === stopName);
  return stop ? stop[fuel] : null;
}
const peso = (n) => "₱" + n;
// Small HTML snippet for ride cards, e.g. "₱55 per passenger".
const fareTag = (ride) => { const t = fareRange(ride); return t ? `<span class="fare-tag">${t}</span>` : ""; };

// ---- Fare depends on WHERE the passenger rides ----
// A ride between a stop and Alangilan passes every cheaper stop on the way, so a passenger can ride from
// (or get off at) any stop whose fare is not higher than the driver's own end stop. They pay for their stop.
const isHub = (p) => fareKey(p) === fareKey(FARE_HUB);
const stopByName = (n) => FARE_STOPS.find((s) => fareKey(s.name) === fareKey(n)) || null;
const stopFare = (name, carType) => { const s = stopByName(name), f = fuelOf(carType); return s && f ? s[f] : null; };
// The driver's end stop (the non-Alangilan end), or null if the ride is not Alangilan <-> a stop.
function rideEndStop(r) { return isHub(r.to) ? stopByName(r.from) : isHub(r.from) ? stopByName(r.to) : null; }
// Stops a passenger may use on this ride, each priced for the driver's car type.
function stopsForRide(r) {
  const end = rideEndStop(r), f = fuelOf(r.carType);
  return end && f ? FARE_STOPS.filter((s) => s[f] <= end[f]) : [];
}
// Does this ride serve the passenger's place on the stop side of the trip?
const rideCoversStop = (r, place) => !!place && stopsForRide(r).some((s) => fareKey(s.name) === fareKey(place));
const stopSideLabel = (r) => (isHub(r.to) ? "Your pick-up stop" : "Your drop-off stop");
// A reservation's fare: the stop the passenger chose, or the driver's end stop for older reservations.
function resvStop(x, r) { return x.stop || (rideEndStop(r) || {}).name || ""; }
function resvFare(x, r) { return stopFare(resvStop(x, r), r.carType); }
// "₱25–₱55 per passenger, depending on stop" for a ride (used on driver-side cards).
function fareRange(r) {
  const o = stopsForRide(r), f = fuelOf(r.carType); if (!o.length) return "";
  const v = o.map((s) => s[f]), lo = Math.min(...v), hi = Math.max(...v);
  return lo === hi ? `${peso(hi)} per passenger` : `${peso(lo)}–${peso(hi)} per passenger, by stop`;
}
