// The Mediator: the ONLY place that knows how the parts of the page work together.
// Parts call notify(...) with an event name; the switch below decides who reacts.
// To change how the page behaves, you only edit this file.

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
      case "status":        p.status.show(data); break;

      case "openTab":
        p.tabs.go(data);
        if (data === "notifications") p.notifications.load(); // always show fresh ones
        if (data === "myVehicles") p.myVehicles.load();
        break;

      case "loggedIn":
        this.user = data;
        p.login.show(data);
        p.profile.load(data.currentUserId);   // balance
        p.messages.setUser(data);             // sender
        p.myVehicles.setUser(data.currentUserId);
        p.myVehicles.load();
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
        p.tabs.setLocked(true);
        p.tabs.go("login");
        p.bookings.clear();
        say("Signed out.");
        break;

      case "booked":
        p.bookings.add(data);
        p.vehicles.load();       // so the card now shows "Booked"
        p.tabs.go("bookings");
        say("Vehicle booked. You can pay from here.");
        break;

      case "paid":
        p.notifications.load();  // payment creates notifications
        p.profile.load(this.user.currentUserId); // balance changed
        say("Payment of " + money(data.amount) + " completed.");
        break;

      case "returned":
        p.bookings.remove(data);
        p.vehicles.load();
        say("Vehicle returned.");
        break;

      case "profileLoaded": p.forgot.setQuestions(data); break;
      case "vehicleSaved":
        p.myVehicles.load(); p.vehicles.load();
        say(data.editing ? "Vehicle updated." : "Vehicle added.");
        break;
      case "vehicleDeleted":
        p.myVehicles.load(); p.vehicles.load();
        say("Vehicle deleted.");
        break;
      case "passwordChanged": say("Password changed."); break;

      case "requested":     say("Request sent to the owner."); break;
      case "accepted":      p.notifications.load(); say("Request accepted."); break;
      case "watchClicked":  p.watchForm.open(data); break;
      case "watchSaved":    say("You are now watching this vehicle."); break;
      case "messageOwner":  p.tabs.go("messages"); p.messages.open(data); break;
    }
  }
}

// Create the mediator, register every part, then start.
const mediator = new Mediator()
  .register("status",        new Status($("#status")))
  .register("tabs",          new Tabs($("#tabs")))
  .register("login",         new Login($("#login")))
  .register("vehicles",      new Vehicles($("#vehicles")))
  .register("bookings",      new Bookings($("#bookings")))
  .register("notifications", new Notifications($("#notifications")))
  .register("messages",      new Messages($("#messages")))
  .register("profile",       new Profile($("header")))
  .register("myVehicles",    new MyVehicles($("#myVehicles")))
  .register("forgot",        new Forgot($("#forgot")))
  .register("watchForm",     new WatchForm($("#watchDialog")));

mediator.parts.tabs.setLocked(true);
mediator.parts.tabs.go("login");
mediator.parts.login.checkExisting();
