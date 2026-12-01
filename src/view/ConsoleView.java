package view;

import model.Event;
import model.Registration;
import java.util.List;

public class ConsoleView {

    public void showHeader(String text)      { System.out.println("\n=== " + text + " ==="); }
    public void showMessage(String message)  { System.out.println("[INFO]   " + message); }
    public void showError(String message)    { System.out.println("[ERROR]  " + message); }
    public void showNotification(String msg) { System.out.println("[NOTIFY] " + msg); }

    public void showEvents(List<Event> events) {
        for (Event e : events) {
            System.out.printf("%s | %-15s | %s | seats %d/%d | %-6s | waitlist %d%n",
                    e.getEvent_id(), e.getEvent_title(), e.getEvent_date(),
                    e.getAvailableseats(), e.getEvent_capacity(),
                    e.getStateName(), e.getWaitlist().size());
        }
    }

    public void showRegistrations(String name, List<Registration> regs) {
        System.out.println("Registrations of " + name + ":");
        if (regs.isEmpty()) {
            System.out.println("  (none)");
        }
        for (Registration r : regs) {
            System.out.println("  " + r.getEvent().getEvent_id() + " | " + r.getEvent().getEvent_title());
        }
    }

    public void showList(String title, List<String> lines) {
        System.out.println(title + ":");
        if (lines.isEmpty()) {
            System.out.println("  (empty)");
        }
        for (String s : lines) {
            System.out.println("  " + s);
        }
    }
}