// Shared data + seat logic for the passenger page (sakaytayorides) and the driver dashboard.
// Rides and reservations now live on the Java server. loadData() downloads them into RIDES and resv,
// and send() makes a change on the server and then downloads them again, so both pages always show the database.
// Needs sakaytayoauth.js loaded first.
let RIDES = [];
let resv = [];
let CURRENT = {};
let ME_ID = "You";

async function loadData() {
  await SakayAuth.init();
  CURRENT = SakayAuth.user();
  ME_ID = CURRENT.email || "You";
  [RIDES, resv] = await Promise.all([SakayAuth.api("GET", "/api/rides"), SakayAuth.api("GET", "/api/reservations")]);
  if (!Array.isArray(RIDES)) { location.href = "sakaytayolandingpage.html"; return; } // session ended
  RIDES.forEach((r) => { if (r.date) r.off = offFromDate(r.date); });
}

async function send(method, url, body) {
  const result = await SakayAuth.api(method, url, body);
  await loadData();
  return result;
}

async function signOut() {
  await SakayAuth.logout();
  location.href = "sakaytayolandingpage.html";
}

const dateOf = (off) => { const d = new Date(); d.setDate(d.getDate() + off); return d; };
const iso = (d) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`; // local date, not UTC
// Posted rides keep their real date; "off" (days from today) is recomputed so the date never drifts.
const offFromDate = (s) => { const [y, m, d] = s.split("-").map(Number); const t = new Date(); return Math.round((new Date(y, m - 1, d) - new Date(t.getFullYear(), t.getMonth(), t.getDate())) / 86400000); };
const nice = (d) => d.toLocaleDateString("en-PH", { weekday: "short", month: "short", day: "numeric" });
const clock = (t) => { const [h, m] = t.split(":").map(Number); return `${h % 12 || 12}:${String(m).padStart(2, "0")} ${h < 12 ? "AM" : "PM"}`; };
const mins = (t) => { const [h, m] = t.split(":").map(Number); return h * 60 + m; };
const rideById = (id) => RIDES.find((r) => r.id === id);
const mineFor = (id) => resv.find((r) => r.rideId === id && r.passenger === ME_ID && (r.status === "Pending" || r.status === "Approved"));

// Only approved reservations take a seat. Pending requests do not hold one.
const approvedFor = (r) => resv.filter((x) => x.rideId === r.id && x.status === "Approved");
const taken = (r) => r.booked.length + approvedFor(r).length;
const openSeats = (r) => r.seats - taken(r);
const seatsLeft = (r) => (r.closed ? 0 : Math.max(openSeats(r), 0));
