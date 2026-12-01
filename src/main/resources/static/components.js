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
  setLocked(locked) {
    this.root.querySelectorAll("button").forEach((b) => { if (b.dataset.tab !== "login") b.disabled = locked; });
  }
}

class Login extends Component {
  constructor(root) {
    super(root);
    $("#loginForm", root).addEventListener("submit", (e) => { e.preventDefault(); this.signIn(); });
    $("#logout", root).addEventListener("click", () => this.signOut());
  }
  async signIn() {
    const user = await this.run(() => api("POST", "/api/session/login",
      { email: $("#email").value, password: $("#password").value }));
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

class Vehicles extends Component {
  constructor(root) {
    super(root);
    $("#searchForm", root).addEventListener("submit", (e) => { e.preventDefault(); this.load(); });
    $("#list", root).addEventListener("click", (e) => this.onClick(e));
  }
  async load() {
    const q = new URLSearchParams();
    if ($("#city").value.trim()) q.set("city", $("#city").value.trim());
    if ($("#state").value.trim()) q.set("state", $("#state").value.trim());
    if ($("#onlyAvailable").checked) q.set("available", "true");
    const data = await this.run(() => api("GET", "/api/vehicles/search?" + q));
    this.render(Array.isArray(data) ? data : []); // the API sends text when nothing matches
  }
  render(list) {
    $("#list", this.root).innerHTML = list.length ? list.map((v) => `
      <article class="card">
        <h3>${esc(v.year)} ${esc(v.make)} ${esc(v.model)}</h3>
        <p>${esc(v.city)}, ${esc(v.state)}<br>${money(v.price)} &middot; ${esc(v.mileage)} miles<br>
           <span class="badge ${v.isAvailable ? "" : "off"}">${v.isAvailable ? "Available" : "Booked"}</span></p>
        <div class="row">
          <button data-action="book" data-id="${v.vehicleId}">Book</button>
          <button data-action="request" data-id="${v.vehicleId}" class="plain">Ask owner</button>
          <button data-action="watch" data-id="${v.vehicleId}" data-title="${esc(v.make + " " + v.model)}" class="plain">Watch</button>
          <button data-action="message" data-owner="${v.ownerId}" class="plain">Message</button>
        </div>
      </article>`).join("") : "<p>No vehicles found.</p>";
  }
  async onClick(e) {
    const b = e.target.closest("button");
    if (!b) return;
    const { action, id, owner } = b.dataset;
    if (action === "book") {
      const booking = await this.run(() => api("POST", "/api/booking/book/" + id));
      if (booking) this.say("booked", booking);
    } else if (action === "request") {
      const n = await this.run(() => api("POST", "/api/notification/request/" + id));
      if (n) this.say("requested");
    } else if (action === "watch") this.say("watchClicked", { id, title: b.dataset.title });
    else if (action === "message") this.say("messageOwner", owner);
  }
}

class Bookings extends Component {
  constructor(root) {
    super(root);
    this.items = []; // the API has no "list my bookings" endpoint, so we remember them for this visit
    root.addEventListener("click", (e) => this.onClick(e));
    this.render();
  }
  add(b) { this.items.push(b); this.render(); }
  remove(id) { this.items = this.items.filter((b) => String(b.bookingId) !== String(id)); this.render(); }
  clear() { this.items = []; this.render(); }
  render() {
    $("#bookingList", this.root).innerHTML = this.items.length ? this.items.map((b) => `
      <div class="card">
        <h3>${esc(b.vehicle.year)} ${esc(b.vehicle.make)} ${esc(b.vehicle.model)}</h3>
        <p>Booking #${b.bookingId} &middot; ${money(b.vehicle.price)}</p>
        <div class="row">
          <button data-action="pay" data-id="${b.bookingId}">Pay</button>
          <button data-action="return" data-id="${b.bookingId}" class="plain">Return vehicle</button>
        </div>
      </div>`).join("") : "<p>Nothing booked yet. Find a vehicle and press Book.</p>";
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
      if (ok) this.say("returned", id);
    }
  }
}

class Notifications extends Component {
  constructor(root) {
    super(root);
    root.addEventListener("click", async (e) => {
      const b = e.target.closest("button");
      if (!b) return;
      const ok = await this.run(() => api("POST", "/api/notification/accept/" + b.dataset.id));
      if (ok) this.say("accepted");
    });
  }
  async load() {
    const list = await this.run(() => api("GET", "/api/notification/myNotifications"));
    if (!Array.isArray(list)) return;
    $("#notificationList", this.root).innerHTML = list.length ? [...list].reverse().map((n) => `
      <li>${esc(n.content)}
        <small>${n.sender ? "From " + esc(n.sender.username) : "System"}${n.status ? " - " + esc(n.status) : ""}</small>
        ${n.status === "PENDING" ? `<button data-id="${n.notificationId}">Accept request</button>` : ""}
      </li>`).join("") : "<li>No notifications.</li>";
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
