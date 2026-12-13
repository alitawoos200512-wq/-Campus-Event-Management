import controller.EventController;
import facade.EventRegistrationFacade;
import model.Event;
import model.Participant;
import model.ParticipantType;
import view.ConsoleView;

    public static void main(String[] args) {

        // ---------- wiring: MVC + Facade ----------
        ConsoleView view = new ConsoleView();
        EventRegistrationFacade facade = new EventRegistrationFacade(view::showNotification);
        EventController c = new EventController(facade, view);

        // ---------- sample data ----------
        facade.addEvent(new Event("E1", "Java Workshop", "2026-12-20", 2, true));
        facade.addEvent(new Event("E2", "AI Seminar",    "2026-12-21", 5, true));
        facade.addEvent(new Event("E3", "Robotics Talk", "2026-12-22", 5, true));
        facade.addEvent(new Event("E4", "Design Meetup", "2026-12-23", 5, true));
        facade.addEvent(new Event("E5", "Quiet Lab",     "2026-12-24", 1, false)); // NO waiting list

        facade.addParticipant(new Participant("P1", "Ali",      ParticipantType.STUDENT));
        facade.addParticipant(new Participant("P2", "Dr. Sara", ParticipantType.STAFF));
        facade.addParticipant(new Participant("P3", "Omar",     ParticipantType.STUDENT));
        facade.addParticipant(new Participant("P4", "Mona",     ParticipantType.STUDENT));

        // ---------- demo ----------
        view.showHeader("0. Initial events (all OPEN)");
        c.showEvents();

        view.showHeader("1. Register + duplicate registration (invalid case)");
        c.register("P1", "E1");          // Ali gets a seat      -> REGISTERED
        c.register("P1", "E1");          // same again           -> rejected: duplicate

        view.showHeader("2. Event becomes FULL (State: OPEN -> FULL)");
        c.register("P3", "E1");          // Omar takes last seat -> E1 is FULL
        c.showEvents();

        view.showHeader("3. Waiting list (State) with different priority (Strategy)");
        c.register("P4", "E1");          // Mona (student) -> end of the waiting list
        c.register("P4", "E1");          // Mona again     -> rejected: already waitlisted
        c.register("P2", "E1");          // Dr. Sara (staff) -> jumps to the FRONT
        c.showWaitlist("E1");            // expected: Dr. Sara, Mona

        view.showHeader("4. Two policies: student limit of 3 vs staff unlimited (Strategy)");
        c.register("P1", "E2");          // Ali: 2nd event
        c.register("P1", "E3");          // Ali: 3rd event
        c.register("P1", "E4");          // Ali: 4th event -> rejected: student limit
        c.register("P2", "E2");          // Dr. Sara: 1
        c.register("P2", "E3");          // Dr. Sara: 2
        c.register("P2", "E4");          // Dr. Sara: 3
        c.register("P2", "E5");          // Dr. Sara: 4 -> allowed, no limit for staff
        c.showRegistrations("P1");
        c.showRegistrations("P2");

        view.showHeader("5. Cancel -> seat released, first waiting participant promoted");
        c.cancel("P1", "E1");            // Ali cancels -> Dr. Sara promoted (front of the list)
        c.cancel("P1", "E1");            // Ali again   -> rejected: not registered
        c.showWaitlist("E1");            // expected: Mona
        c.showEvents();
        c.cancel("P3", "E1");            // Omar cancels -> Mona promoted
        c.register("P1", "E1");          // Ali joins the waiting list again
        c.cancel("P1", "E1");            // Ali leaves the waiting list
        c.cancel("P2", "E1");            // Dr. Sara cancels, nobody waiting -> E1 back to OPEN
        c.showEvents();

        view.showHeader("6. Closed event (State: CLOSED) and reopening");
        c.closeEvent("E4");
        c.register("P3", "E4");          // rejected: closed
        c.cancel("P2", "E4");            // rejected: closed
        c.reopenEvent("E4");
        c.register("P3", "E4");          // works again

        view.showHeader("7. Full event WITHOUT a waiting list");
        c.register("P3", "E5");          // E5 is full (Dr. Sara) -> rejected, no waiting list
        c.showWaitlist("E5");            // empty

        view.showHeader("8. Unknown ids (invalid case)");
        c.register("P9", "E1");
        c.register("P1", "E9");
        c.cancel("P9", "E1");

        view.showHeader("Final state");
        c.showEvents();
        c.showRegistrations("P1");
        c.showRegistrations("P3");

        view.showHeader("Command pattern: command history (successes and failures)");
        c.showCommandHistory();

        view.showHeader("Observer pattern: audit log (second independent observer)");
        c.showAuditLog();
    }