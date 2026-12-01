package main;
import controller.EventController;
import facade.EventRegistrationFacade;
import model.Event;
import model.Participant;
import model.ParticipantType;
import view.ConsoleView;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {

        // ---------- wiring (MVC + Facade) ----------
        ConsoleView view = new ConsoleView();
        EventRegistrationFacade facade = new EventRegistrationFacade(view::showNotification);
        EventController c = new EventController(facade, view);

        // ---------- sample data ----------
        facade.addEvent(new Event("E1", "Java Workshop", "2026-12-20", 2, true));
        facade.addEvent(new Event("E2", "AI Seminar",    "2026-12-21", 5, true));
        facade.addEvent(new Event("E3", "Robotics Talk", "2026-12-22", 5, true));
        facade.addEvent(new Event("E4", "Design Meetup", "2026-12-23", 5, true));
        facade.addEvent(new Event("E5", "Quiet Lab",     "2026-12-24", 1, false)); // no waiting list
        facade.addParticipant(new Participant("P1", "Ali",      ParticipantType.STUDENT));
        facade.addParticipant(new Participant("P2", "Dr. Sara", ParticipantType.STAFF));
        facade.addParticipant(new Participant("P3", "Omar",     ParticipantType.STUDENT));
        facade.addParticipant(new Participant("P4", "Mona",     ParticipantType.STUDENT));

        // ---------- demo ----------
        view.showHeader("Initial events");
        c.showEvents();

        view.showHeader("1. Register + duplicate (invalid case)");
        c.register("P1", "E1");          // Ali gets a seat
        c.register("P1", "E1");          // duplicate -> rejected

        view.showHeader("2. Event becomes FULL (State: OPEN -> FULL)");
        c.register("P3", "E1");          // Omar takes the last seat
        c.showEvents();

        view.showHeader("3. Waiting list: student joins last, staff jumps first (Strategy)");
        c.register("P4", "E1");          // Mona (student) -> end of the list
        c.register("P2", "E1");          // Dr. Sara (staff) -> front of the list
        c.showWaitlist("E1");

        view.showHeader("4. Student limit of 3 events (Strategy)");
        c.register("P1", "E2");
        c.register("P1", "E3");          // Ali now has E1, E2, E3
        c.register("P1", "E4");          // rejected: student limit

        view.showHeader("5. Cancel -> first waitlisted is promoted (State + Observer)");
        c.cancel("P1", "E1");            // seat freed, Dr. Sara promoted
        c.cancel("P1", "E1");            // invalid: no longer registered
        c.showWaitlist("E1");
        c.showEvents();

        view.showHeader("6. Closed event and event without a waiting list");
        c.closeEvent("E4");
        c.register("P3", "E4");          // rejected: closed
        c.register("P3", "E5");          // Omar takes the only seat
        c.register("P4", "E5");          // rejected: full and no waiting list

        view.showHeader("7. Unknown ids (invalid case)");
        c.register("P9", "E1");
        c.register("P1", "E9");

        view.showHeader("Final state");
        c.showEvents();
        c.showRegistrations("P1");
        c.showCommandHistory();          // Command pattern

    }
}