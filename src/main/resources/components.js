// The "colleagues" of the Mediator pattern.
// Each part only knows its own piece of the page. It never calls another part directly.
// When something happens it calls this.say("eventName", data) and the mediator decides what else to update.

class Component {
  constructor(root) { this.root = root; this.mediator = null; }
  say(event, data) { this.mediator.notify(this, event, data); }
  // Runs an API call; on failure shows the error in the status bar and returns undefined.
  async run(fn) {
    try { return await fn(); }
    catch (e) { this.say("status", { text: e.message, error: true }); }
  }
}

class Status extends Component {
  show({ text, error }) { this.root.textContent = text; this.root.className = error ? "error" : "ok"; }
}

class Tabs extends Component {
  constructor(root) {
    super(root);
    root.addEventListener("click", (e) => {
      const b = e.target.closest("button");
      if (b && !b.disabled) this.say("openTab", b.dataset.tab);
    });
  }
  go(name) {
    this.root.querySelectorAll("button").forEach((b) => b.classList.toggle("active", b.dataset.tab === name));
    document.querySelectorAll("main section").forEach((s) => (s.hidden = s.id !== name));
  }
  setLocked(locked) { this.root.hidden = locked; } // the tab bar stays hidden until someone signs in
}

class Login extends Component {
  constructor(root) {
    super(root);
    $("#loginForm", root).addEventListener("submit", (e) => { e.preventDefault(); this.signIn(); });
    $("#logout", root).addEventListener("click", () => this.signOut());
    $("#goSignUp", root).addEventListener("click", () => this.say("showRegister"));
  }
  signIn() { return this.signInWith($("#email").value, $("#password").value); }
  async signInWith(email, password) {
    const user = await this.run(() => api("POST", "/api/session/login", { email, password }));
    if (user) this.say("loggedIn", user);
  }
  async signOut() {
    await this.run(() => api("POST", "/api/session/logout"));
    this.say("loggedOut");
  }
  async checkExisting() { // the server remembers who is logged in, so ask on page load
    try { this.say("loggedIn", await api("GET", "/api/session")); } catch { /* not logged in */ }
  }
  show(user) {
    $("#loginForm", this.root).hidden = !!user;
    $("#loggedIn", this.root).hidden = !user;
    if (user) $("#who", this.root).textContent = "Signed in as " + user.Username; // your record names it "Username"
  }
}

// Shared by the Vehicles tab and the Watch list tab so both show the same card.
function vehicleCard(v, { watch = true } = {}) {
  const title = esc(v.make + " " + v.model);
  return `
    <article class="card">
      <h3>${esc(v.year)} ${title}</h3>
      <p>${esc(v.city)}, ${esc(v.state)}<br>${money(v.price)} &middot; ${esc(v.mileage)} miles<br>
         <span class="badge ${v.isAvailable ? "" : "off"}">${v.isAvailable ? "Available" : "Booked"}</span></p>
      <div class="row">
        <button data-action="book" data-id="${v.vehicleId}" data-title="${title}" ${v.isAvailable ? "" : "disabled"}>Book</button>
        ${watch ? `<button data-action="watch" data-id="${v.vehicleId}" data-title="${title}" class="plain">Watch</button>` : ""}
        <button data-action="message" data-owner="${v.ownerId}" class="plain">Message</button>
      </div>
    </article>`;
}

function vehicleAction(part, e) { // what the card buttons do: just tell the mediator
  const b = e.target.closest("button");
  if (!b) return;
  const { action, id, owner, title } = b.dataset;
  if (action === "book") part.say("bookClicked", { id, title });
  else if (action === "watch") part.say("watchClicked", { id, title });
  else if (action === "message") part.say("messageOwner", owner);
}

class Vehicles extends Component {
  constructor(root) {
    super(root);
    $("#searchForm", root).addEventListener("submit", (e) => { e.preventDefault(); this.load(); });
    $("#list", root).addEventListener("click", (e) => vehicleAction(this, e));
  }
  async load() {
    const q = new URLSearchParams();
    if ($("#city").value.trim()) q.set("city", $("#city").value.trim());
    if ($("#state").value.trim()) q.set("state", $("#state").value.trim());
    if ($("#onlyAvailable").checked) q.set("available", "true");
    const data = await this.run(() => api("GET", "/api/vehicles/search?" + q));
    const list = Array.isArray(data) ? data : []; // the API sends text when nothing matches
    $("#list", this.root).innerHTML = list.length ? list.map((v) => vehicleCard(v)).join("") : "<p>No vehicles found.</p>";
  }
}

class Bookings extends Component {
  constructor(root) {
    super(root);
    this.items = [];    // loaded from the server (GET /api/booking/getAll)
    this.replies = [];  // ACCEPTED / REJECTED notifications the renter received from owners
    root.addEventListener("click", (e) => this.onClick(e));
    this.render();
  }
  async load() {
    const list = await this.run(() => api("GET", "/api/booking/getAll"));
    if (Array.isArray(list)) { this.items = list; this.render(); }
  }
  setReplies(list) { this.replies = list; this.render(); }
  clear() { this.items = []; this.replies = []; this.render(); }

  // "pending", "accepted", "rejected" or "paid".
  // If the backend sends a status on the booking itself, trust that. Otherwise use the owner's reply notification.
  stateOf(b) {
    if (b.status) return String(b.status).toLowerCase();
    const v = b.vehicle;
    const mine = this.replies.filter((n) => n.vehicle
      ? String(n.vehicle.vehicleId) === String(v.vehicleId)
      : n.sender && String(n.sender.userId) === String(v.ownerId)); // fallback when the notification has no vehicle
    if (!mine.length) return "pending";
    return String(mine.reduce((x, y) => (y.notificationId > x.notificationId ? y : x)).status).toLowerCase();
  }
  render() {
    const fmt = (d) => new Date(d).toLocaleString();
    const label = { pending: "Waiting for the owner to accept", accepted: "Accepted - ready to pay",
                    rejected: "The owner rejected this request", paid: "Paid" };
    $("#bookingList", this.root).innerHTML = this.items.length ? this.items.map((b) => {
      const state = this.stateOf(b);
      return `
      <div class="card">
        <h3>${esc(b.vehicle.year)} ${esc(b.vehicle.make)} ${esc(b.vehicle.model)}</h3>
        <p>Booking #${b.bookingId} &middot; ${money(b.vehicle.price)}<br>
           ${b.startTime ? fmt(b.startTime) + " to " + fmt(b.endTime) : "No dates saved"}<br>
           <span class="badge ${state === "accepted" || state === "paid" ? "" : "off"}">${label[state] || esc(state)}</span></p>
        <div class="row">
          <button data-action="pay" data-id="${b.bookingId}" ${state === "accepted" ? "" : "disabled"}>Pay</button>
          <button data-action="return" data-id="${b.bookingId}" class="plain">Return vehicle</button>
        </div>
      </div>`;
    }).join("") : "<p>No bookings yet. Find a vehicle and press Book.</p>";
  }
  async onClick(e) {
    const b = e.target.closest("button");
    if (!b) return;
    const id = b.dataset.id;
    if (b.dataset.action === "pay") {
      const payment = await this.run(() => api("POST", "/api/payment/pay/" + id));
      if (payment) this.say("paid", payment);
    } else if (b.dataset.action === "return") {
      const ok = await this.run(() => api("DELETE", "/api/booking/deleteById/" + id));
      if (ok !== undefined) this.say("returned", id);
    }
  }
}

class Notifications extends Component {
  constructor(root) {
    super(root);
    root.addEventListener("click", async (e) => {
      const b = e.target.closest("button");
      if (!b) return;
      const { action, id } = b.dataset;
      const res = await this.run(() => api("POST", "/api/notification/" + action + "/" + id)); // accept or reject
      if (res !== undefined) this.say(action === "accept" ? "accepted" : "rejected");
    });
  }
  async load() {
    const list = await this.run(() => api("GET", "/api/notification/myNotifications"));
    if (!Array.isArray(list)) return;
    $("#notificationList", this.root).innerHTML = list.length ? [...list].reverse().map((n) => `
      <li>${esc(n.content)}
        <small>${n.sender ? "From " + esc(n.sender.username) : "System"}${n.status ? " - " + esc(n.status) : ""}</small>
        ${n.status === "PENDING" ? `<div class="row">
          <button data-action="accept" data-id="${n.notificationId}">Accept</button>
          <button data-action="reject" data-id="${n.notificationId}" class="plain">Reject</button></div>` : ""}
      </li>`).join("") : "<li>No notifications.</li>";
    this.say("notificationsLoaded", list); // lets the mediator tell Bookings which requests were accepted
  }
}

class Profile extends Component { // loads the signed-in user's details and shows their balance
  async load(userId) {
    const u = await this.run(() => api("GET", "/api/users/getById/" + userId));
    if (!u) return;
    const text = "Balance: " + (u.balance == null ? "not set" : money(u.balance));
    document.querySelectorAll(".balance").forEach((el) => (el.textContent = text));
    this.say("profileLoaded", u);
  }
  clear() { document.querySelectorAll(".balance").forEach((el) => (el.textContent = "")); }
}

class MyVehicles extends Component { // owners add, edit and delete their own vehicles
  constructor(root) {
    super(root);
    this.userId = null; this.editingId = null; this.mine = [];
    $("#vehicleForm", root).addEventListener("submit", (e) => { e.preventDefault(); this.save(); });
    $("#vCancel", root).addEventListener("click", () => this.resetForm());
    $("#myList", root).addEventListener("click", (e) => this.onClick(e));
  }
  setUser(id) {
    this.userId = id; this.resetForm();
    if (!id) { this.mine = []; this.render(); }
  }
  async load() { // the API has no "vehicles by owner" endpoint, so we filter the full list
    const all = await this.run(() => api("GET", "/api/vehicles/getAll"));
    if (!Array.isArray(all)) return;
    this.mine = all.filter((v) => Number(v.ownerId) === Number(this.userId));
    this.render();
  }
  render() {
    $("#myList", this.root).innerHTML = this.mine.length ? this.mine.map((v) => `
      <article class="card">
        <h3>${esc(v.year)} ${esc(v.make)} ${esc(v.model)}</h3>
        <p>${esc(v.city)}, ${esc(v.state)}<br>${money(v.price)}<br>
           <span class="badge ${v.isAvailable ? "" : "off"}">${v.isAvailable ? "Available" : "Booked"}</span></p>
        <div class="row">
          <button data-action="edit" data-id="${v.vehicleId}">Edit</button>
          <button data-action="delete" data-id="${v.vehicleId}" class="plain">Delete</button>
        </div>
      </article>`).join("") : "<p>You haven't listed any vehicles yet.</p>";
  }
  async save() {
    const val = (id) => $(id, this.root).value.trim();
    const body = {
      make: val("#vMake"), model: val("#vModel"), year: Number(val("#vYear")), mileage: Number(val("#vMileage")),
      price: Number(val("#vPrice")), isAvailable: $("#vAvail", this.root).checked,
      addressLine1: val("#vAddr1"), addressLine2: val("#vAddr2") || null,
      city: val("#vCity"), state: val("#vState"), country: val("#vCountry"), zipcode: Number(val("#vZip")),
      ownerId: this.userId, // always the signed-in user
    };
    const editing = this.editingId !== null;
    const saved = await this.run(() => editing
      ? api("PUT", "/api/vehicles/updateById/" + this.editingId, body)
      : api("POST", "/api/vehicles/create", body));
    if (saved) { this.resetForm(); this.say("vehicleSaved", { editing }); }
  }
  async onClick(e) {
    const b = e.target.closest("button");
    if (!b) return;
    const v = this.mine.find((x) => String(x.vehicleId) === b.dataset.id);
    if (b.dataset.action === "edit" && v) this.startEdit(v);
    if (b.dataset.action === "delete" && confirm("Delete this vehicle?")) {
      const ok = await this.run(() => api("DELETE", "/api/vehicles/deleteById/" + b.dataset.id));
      if (ok) this.say("vehicleDeleted");
    }
  }
  startEdit(v) {
    this.editingId = v.vehicleId;
    const set = (id, x) => ($(id, this.root).value = x ?? "");
    set("#vMake", v.make); set("#vModel", v.model); set("#vYear", v.year); set("#vMileage", v.mileage);
    set("#vPrice", v.price); set("#vAddr1", v.addressLine1); set("#vAddr2", v.addressLine2);
    set("#vCity", v.city); set("#vState", v.state); set("#vCountry", v.country); set("#vZip", v.zipcode);
    $("#vAvail", this.root).checked = !!v.isAvailable;
    $("#vfTitle", this.root).textContent = "Edit vehicle";
    $("#vSave", this.root).textContent = "Save changes";
    $("#vCancel", this.root).hidden = false;
    $("#vehicleForm", this.root).scrollIntoView();
  }
  resetForm() {
    this.editingId = null;
    $("#vehicleForm", this.root).reset();
    $("#vfTitle", this.root).textContent = "Add a vehicle";
    $("#vSave", this.root).textContent = "Add vehicle";
    $("#vCancel", this.root).hidden = true;
  }
}

class Forgot extends Component { // calls PATCH /api/users/forgotPassword
  constructor(root) {
    super(root);
    $("#forgotForm", root).addEventListener("submit", async (e) => {
      e.preventDefault();
      const done = await this.run(() => api("PATCH", "/api/users/forgotPassword",
        { answer: $("#fAnswer").value, newPassword: $("#fNew").value }));
      if (done) { $("#forgotForm", root).reset(); this.say("passwordChanged"); }
    });
  }
  setQuestions(u) {
    $("#questions", this.root).innerHTML = [u.question1, u.question2, u.question3]
      .map((q) => `<li>${esc(q)}</li>`).join("");
  }
  clear() { $("#questions", this.root).innerHTML = ""; $("#forgotForm", this.root).reset(); }
}

class Messages extends Component {
  constructor(root) {
    super(root);
    this.userId = null;
    $("#msgForm", root).addEventListener("submit", (e) => { e.preventDefault(); this.send(); });
    $("#loadMsgs", root).addEventListener("click", () => this.load());
  }
  setUser(user) { // the mediator tells us who is signed in; that person is the sender
    this.userId = user ? user.currentUserId : null;
    $("#senderLabel").value = user ? "You (ID " + user.currentUserId + ")" : "";
    $("#msgList", this.root).innerHTML = "";
  }
  open(userId) { $("#otherId").value = userId; this.load(); }
  async load() {
    const id = $("#otherId").value;
    if (!id) return;
    const list = await this.run(() => api("GET", "/api/message/conversation/" + id));
    $("#msgList", this.root).innerHTML = Array.isArray(list) ? list.map((m) => `
      <li><strong>${Number(m.senderId) === Number(this.userId) ? "You" : "User " + esc(m.senderId)}</strong>: ${esc(m.content)}
        <small>${new Date(m.sentby).toLocaleString()}</small></li>`).join("") : "";
  }
  async send() {
    if (!this.userId) { this.say("status", { text: "Sign in before sending a message.", error: true }); return; }
    const sent = await this.run(() => api("POST", "/api/message/send", {
      senderId: this.userId, // required: the signed-in user
      recipientId: Number($("#otherId").value),
      content: $("#msgText").value,
    }));
    if (sent) { $("#msgText").value = ""; this.load(); }
  }
}

class WatchForm extends Component { // a pop-up; the Vehicles part has no idea it exists
  constructor(root) {
    super(root);
    $("#watchForm", root).addEventListener("submit", async (e) => {
      e.preventDefault();
      const price = $("#wPrice").value;
      const watch = await this.run(() => api("POST", "/api/watch/add/", {
        vehicleId: Number(this.vehicleId),
        watchAvailability: $("#wAvail").checked,
        targetPrice: price ? Number(price) : null,
      }));
      if (watch) { root.close(); this.say("watchSaved"); }
    });
    $("#wCancel", root).addEventListener("click", () => root.close());
  }
  open({ id, title }) {
    this.vehicleId = id;
    $("#watchTitle").textContent = "Watch " + title;
    this.root.showModal();
  }
}

class Register extends Component { // the sign-up page: POST /api/users/add
  constructor(root) {
    super(root);
    $("#registerForm", root).addEventListener("submit", (e) => { e.preventDefault(); this.submit(); });
    $("#goSignIn", root).addEventListener("click", () => this.say("showSignIn"));
  }
  async submit() {
    const v = (id) => $(id, this.root).value.trim();
    const user = {
      username: v("#rName"), email: v("#rEmail"), password: $("#rPass", this.root).value,
      question1: v("#rQ1"), answer1: v("#rA1"), question2: v("#rQ2"), answer2: v("#rA2"),
      question3: v("#rQ3"), answer3: v("#rA3"), balance: Number(v("#rBalance") || 0),
    };
    try {
      await api("POST", "/api/users/add", user);
      $("#registerForm", this.root).reset();
      this.say("registered", { email: user.email, password: user.password });
    } catch (e) {
      if (/already/i.test(e.message)) alert("You already have an account. Please sign in instead.");
      this.say("status", { text: e.message, error: true }); // stay on this page so they can try again
    }
  }
}

class Funds extends Component { // PATCH /api/users/addBalance
  constructor(root) {
    super(root);
    root.addEventListener("submit", async (e) => {
      e.preventDefault();
      const amount = Number($("#fundsAmount").value);
      const user = await this.run(() => api("PATCH", "/api/users/addBalance", { amount }));
      if (user) { root.reset(); this.say("balanceAdded", amount); }
    });
  }
}

class WatchList extends Component { // GET /api/watch/getAll
  constructor(root) {
    super(root);
    $("#watchList", root).addEventListener("click", (e) => vehicleAction(this, e));
  }
  async load() {
    const list = await this.run(() => api("GET", "/api/watch/getAll"));
    if (!Array.isArray(list)) return;
    const vehicles = list.filter(Boolean); // skip vehicles that were deleted
    $("#watchList", this.root).innerHTML = vehicles.length
      ? vehicles.map((v) => vehicleCard(v, { watch: false })).join("")
      : "<p>You aren't watching any vehicles yet. Press Watch on a vehicle.</p>";
  }
  clear() { $("#watchList", this.root).innerHTML = ""; }
}

class BookDialog extends Component { // pop-up with the two date pickers
  constructor(root) {
    super(root);
    $("#bookForm", root).addEventListener("submit", async (e) => {
      e.preventDefault();
      const iso = (id) => $(id).value + ":00"; // "2026-12-01T10:00" -> a LocalDateTime Java understands
      try {
        const booking = await api("POST", "/api/booking/book/" + this.vehicleId,
          { startTime: iso("#bStart"), endTime: iso("#bEnd") });
        root.close();
        this.say("booked", booking);
      } catch (err) { $("#bError").textContent = err.message; } // show it inside the pop-up
    });
    $("#bCancel", root).addEventListener("click", () => root.close());
  }
  open({ id, title }) {
    this.vehicleId = id;
    $("#bookTitle").textContent = "Book " + title;
    $("#bError").textContent = "";
    const now = new Date(); now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
    $("#bStart").min = $("#bEnd").min = now.toISOString().slice(0, 16); // no past dates
    this.root.showModal();
  }
}
