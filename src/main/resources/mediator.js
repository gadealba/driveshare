// The Mediator: the ONLY place that knows how the parts of the page work together.
// Parts call notify(...) with an event name; the switch below decides who reacts.

// If this message appears, the browser (or Spring Boot) is serving an OLD components.js.
if (typeof Register === "undefined" || typeof BookDialog === "undefined") {
  document.body.insertAdjacentHTML("afterbegin",
    '<p class="error-text" style="padding:1rem">An old components.js is being loaded. Replace every file in the static folder, restart the Spring Boot app, then hard refresh (Ctrl+Shift+R).</p>');
  throw new Error("Old components.js loaded");
}

class Mediator {
  constructor() { this.parts = {}; this.user = null; } // user = who is signed in

  register(name, part) {
    this.parts[name] = part;
    part.mediator = this;
    return this;
  }

  notify(sender, event, data) {
    const p = this.parts;
    const say = (text) => p.status.show({ text });

    switch (event) {
      case "status": p.status.show(data); break;

      case "openTab":
        p.tabs.go(data);
        if (data === "notifications") p.notifications.load();
        if (data === "myVehicles") p.myVehicles.load();
        if (data === "bookings") p.bookings.load();
        if (data === "watching") p.watchList.load();
        break;

      // ----- signing in / out / registering -----
      case "showRegister": p.status.show({ text: "" }); p.tabs.go("register"); break;
      case "showSignIn":   p.status.show({ text: "" }); p.tabs.go("login"); break;
      case "registered":
        say("Account created! Signing you in...");
        p.login.signInWith(data.email, data.password); // success -> loggedIn -> home page
        break;

      case "loggedIn":
        this.user = data;
        p.login.show(data);
        p.profile.load(data.currentUserId);   // balance + security questions
        p.messages.setUser(data);
        p.myVehicles.setUser(data.currentUserId);
        p.myVehicles.load();
        p.bookings.load();                    // bookings now come from the server
        p.watchList.load();
        p.tabs.setLocked(false);
        p.tabs.go("vehicles");
        p.vehicles.load();
        p.notifications.load();
        say("Signed in as " + data.Username + ".");
        break;

      case "loggedOut":
        this.user = null;
        p.login.show(null);
        p.profile.clear();
        p.forgot.clear();
        p.messages.setUser(null);
        p.myVehicles.setUser(null);
        p.bookings.clear();
        p.watchList.clear();
        p.tabs.setLocked(true);
        p.tabs.go("login");
        say("Signed out.");
        break;

      // ----- account -----
      case "profileLoaded":   p.forgot.setQuestions(data); break;
      case "balanceAdded":    p.profile.load(this.user.currentUserId); say("Added " + money(data) + " to your balance."); break;
      case "passwordChanged": say("Password changed."); break;

      // ----- booking flow -----
      case "bookClicked": p.bookDialog.open(data); break;
      case "booked":
        p.bookings.load();
        p.vehicles.load();
        p.watchList.load();
        p.tabs.go("bookings");
        say("Request sent. You can pay once the owner accepts it.");
        break;
      case "notificationsLoaded": // the owners' replies tell Bookings which ones can be paid
        p.bookings.setReplies(data.filter((n) => n.status === "ACCEPTED" || n.status === "REJECTED"));
        break;
      case "accepted":  p.notifications.load(); p.bookings.load(); say("Request accepted."); break;
      case "rejected":  p.notifications.load(); p.bookings.load(); p.vehicles.load(); say("Request rejected."); break;
      case "paid":
        p.notifications.load();
        p.profile.load(this.user.currentUserId);
        say("Payment of " + money(data.amount) + " completed.");
        break;
      case "returned":
        p.bookings.load();
        p.vehicles.load();
        say("Vehicle returned.");
        break;

      // ----- owner tools, watching, messaging -----
      case "vehicleSaved":
        p.myVehicles.load(); p.vehicles.load();
        say(data.editing ? "Vehicle updated." : "Vehicle added.");
        break;
      case "vehicleDeleted": p.myVehicles.load(); p.vehicles.load(); say("Vehicle deleted."); break;
      case "watchClicked":   p.watchForm.open(data); break;
      case "watchSaved":     p.watchList.load(); say("You are now watching this vehicle."); break;
      case "messageOwner":   p.tabs.go("messages"); p.messages.open(data); break;
    }
  }
}

// Create the mediator, register every part, then start.
const mediator = new Mediator()
  .register("status",        new Status($("#status")))
  .register("tabs",          new Tabs($("#tabs")))
  .register("login",         new Login($("#login")))
  .register("register",      new Register($("#register")))
  .register("profile",       new Profile($("header")))
  .register("funds",         new Funds($("#fundsForm")))
  .register("forgot",        new Forgot($("#recovery")))
  .register("vehicles",      new Vehicles($("#vehicles")))
  .register("myVehicles",    new MyVehicles($("#myVehicles")))
  .register("bookings",      new Bookings($("#bookings")))
  .register("notifications", new Notifications($("#notifications")))
  .register("messages",      new Messages($("#messages")))
  .register("watchList",     new WatchList($("#watching")))
  .register("bookDialog",    new BookDialog($("#bookDialog")))
  .register("watchForm",     new WatchForm($("#watchDialog")));

mediator.parts.tabs.setLocked(true);
mediator.parts.tabs.go("login");
mediator.parts.login.checkExisting();
