/*
 * SakayTayo! shared account + session layer (front-end side).
 *
 * The real work (accounts, password hashing, sessions) now lives in the Java backend.
 * This file keeps the same SakayAuth functions the pages already use, but each one now calls
 * the server (see /api/auth and /api/account). The only things still kept in the browser are
 * form drafts for people who have not made an account yet.
 */
(function () {
  const ANON_DRAFT_KEY = "sakaytayo_draft_";

  const PAGES = {
    home: "sakaytayolandingpage.html",
    driverSignup: "driververification.html",
    passengerSignup: "passengeraccount.html",
    driverDash: "sakaytayodriverdash.html",
    findRide: "sakaytayorides.html",
  };

  // ---------- talking to the server ----------
  let state = { account: null, role: "passenger" }; // who is logged in, as last reported by the server

  /** Sends a request. Always resolves to the JSON answer ({ ok: false, code, message } on errors). */
  async function api(method, url, body) {
    const res = await fetch(url, { method, headers: { "Content-Type": "application/json" }, body: body === undefined ? undefined : JSON.stringify(body) });
    const data = await res.json();
    if (data && "role" in data) state = { account: data.account || null, role: data.role }; // login-type answers carry the session
    return data;
  }

  let ready;
  /** Call once per page (and await it) before using current() / activeRole() / user(). */
  const init = () => ready || (ready = api("GET", "/api/auth/session"));

  // ---------- validation (same rules the sign-up pages already used) ----------
  function looksLikeSpamText(value) {
    const cleaned = value.toLowerCase().replace(/[^a-z]/g, "");
    if (cleaned.length < 2) return true;
    if (/(.)\1{3,}/.test(cleaned)) return true;
    if (["asdf", "qwerty", "zxcv", "hjkl", "fdsa", "ytrewq", "abcd"].some((p) => cleaned.includes(p))) return true;
    if (cleaned.length >= 6 && !/[aeiou]/.test(cleaned)) return true;
    return false;
  }
  const validate = {
    name(name) {
      const t = name.trim();
      const parts = t.split(/\s+/);
      if (t.length < 3 || parts.length < 2) return false;
      if (!/^[A-Za-zÀ-ÿ\s.'-]+$/.test(t)) return false;
      return parts.every((p) => p.replace(/[^A-Za-z]/g, "").length >= 2 && !looksLikeSpamText(p));
    },
    email(email) {
      const m = /^([a-z0-9._+-]+)@([a-z0-9-]+(?:\.[a-z0-9-]+)*)\.com$/i.exec(email.trim().toLowerCase());
      if (!m) return false;
      if (m[1].length < 2 || m[2].length < 2) return false;
      return !looksLikeSpamText(m[1]) && !looksLikeSpamText(m[2]);
    },
    phone(contact) {
      const d = contact.replace(/\D/g, "");
      if (!/^09\d{9,}$/.test(d)) return false;
      return !/^(\d)\1+$/.test(d.slice(2));
    },
    password(pw) {
      if (pw.length < 8) return false;
      if (["password", "password123", "12345678", "qwertyui", "qwerty123", "abcdefgh"].includes(pw.toLowerCase())) return false;
      return !/^(.)\1{7,}$/.test(pw);
    },
  };

  /** Checks the four account fields. Returns an error message, or "" when everything is fine. */
  function checkAccountFields({ fullName, email, contactNumber, password }, { needPassword = true } = {}) {
    const missing = [];
    if (!fullName.trim()) missing.push("full name");
    if (!email.trim()) missing.push("email");
    if (!contactNumber.trim()) missing.push("contact number");
    if (needPassword && !password) missing.push("password");
    if (missing.length) return `Please fill in the required fields: ${missing.join(", ")}.`;
    if (!validate.name(fullName)) return "Please enter your real full name (first and last name).";
    if (!validate.email(email)) return "Please enter a valid email address ending in .com (e.g. name@gmail.com).";
    if (!validate.phone(contactNumber)) return "Contact number must start with 09 and have at least 11 digits.";
    if (needPassword && !validate.password(password)) return "Password must be at least 8 characters and not a common/spam password.";
    return "";
  }

  /** Legacy single-object view of the session. The rides + dashboard pages read this key. */
  function legacyUser(account, role) {
    const base = { role, fullName: account.fullName, email: account.email, contactNumber: account.contactNumber, createdAt: account.createdAt };
    if (role === "driver") {
      const { licenseImage, ...profile } = account.driverProfile || {};
      Object.assign(base, profile);
      if (account.driverStatus === "verified") base.verificationStatus = "Verified";
    } else {
      Object.assign(base, account.passengerProfile || {});
      base.accountStatus = "ACTIVE";
    }
    return base;
  }

  // ---------- session ----------
  const current = () => state.account;
  const activeRole = () => state.role;
  const user = () => (state.account ? legacyUser(state.account, state.role) : {});

  /** Where should this person go after logging in with the given button? */
  function routeFor(role, account) {
    if (role === "driver") return account.driverStatus === "verified" ? PAGES.driverDash : PAGES.driverSignup;
    return PAGES.findRide;
  }

  // ---------- accounts (each one is a server endpoint) ----------
  const register = (fields, role, passengerProfile) => api("POST", "/api/auth/register", { ...fields, role, passengerProfile });
  const login = (email, password, role) => api("POST", "/api/auth/login", { email, password, role });
  const switchRole = (role) => api("POST", "/api/auth/role", { role }).then(() => state.account);
  const logout = () => api("POST", "/api/auth/logout");
  const save = (changes) => api("PUT", "/api/account", changes);
  const verifyDriver = (profile) => api("POST", "/api/account/verify-driver", { profile });

  /** Page gate: hides the page, asks the server who is logged in, then shows it or sends the person elsewhere. */
  function guard(kind) {
    document.documentElement.style.visibility = "hidden";
    const show = () => { document.documentElement.style.visibility = ""; };
    init().then(() => {
      const u = user();
      const go = kind === "driver"
        ? (u.role === "passenger" ? PAGES.findRide : u.role !== "driver" ? PAGES.home : !u.verificationStatus ? PAGES.driverSignup : "")
        : (u.role === "driver" && u.verificationStatus ? PAGES.driverDash : u.role !== "passenger" ? PAGES.home : "");
      if (go) location.replace(go); else show();
    }).catch(show);
  }

  // ---------- progress saved before an account exists ----------
  const anonDraft = {
    get(role) { try { return JSON.parse(localStorage.getItem(ANON_DRAFT_KEY + role) || "null"); } catch (e) { return null; } },
    set(role, data) { localStorage.setItem(ANON_DRAFT_KEY + role, JSON.stringify(data)); },
    clear(role) { localStorage.removeItem(ANON_DRAFT_KEY + role); },
  };

  /** Shrinks a picture so it fits comfortably in browser storage. Resolves to a data URL. */
  function compressImage(file, maxSide = 900) {
    return new Promise((resolve) => {
      const reader = new FileReader();
      reader.onerror = () => resolve("");
      reader.onload = () => {
        const img = new Image();
        img.onerror = () => resolve("");
        img.onload = () => {
          const scale = Math.min(1, maxSide / Math.max(img.width, img.height));
          const canvas = document.createElement("canvas");
          canvas.width = Math.round(img.width * scale);
          canvas.height = Math.round(img.height * scale);
          canvas.getContext("2d").drawImage(img, 0, 0, canvas.width, canvas.height);
          resolve(canvas.toDataURL("image/jpeg", 0.7));
        };
        img.src = reader.result;
      };
      reader.readAsDataURL(file);
    });
  }

  window.SakayAuth = {
    PAGES, validate, checkAccountFields, init, api, current, activeRole, user, register, login, switchRole, startSession: switchRole,
    logout, routeFor, save, verifyDriver, guard, anonDraft, compressImage,
    loginUrl: (role, email) => `${PAGES.home}?login=${role}${email ? "&email=" + encodeURIComponent(email) : ""}`,
  };
})();
