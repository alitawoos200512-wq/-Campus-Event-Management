package controller;

import exception.RegistrationException;
import facade.EventRegistrationFacade;
import view.ConsoleView;

public class EventController {
    private final EventRegistrationFacade facade;
    private final ConsoleView view;

    public EventController(EventRegistrationFacade facade, ConsoleView view) {
        this.facade = facade;
        this.view = view;
    }

    // ---------- actions ----------
    public void register(String participantId, String eventId) {
        view.showMessage("register " + participantId + " -> " + eventId);
        try {
            facade.register(participantId, eventId);
        } catch (RegistrationException e) {
            view.showError(e.getMessage());
        }
    }

    public void cancel(String participantId, String eventId) {
        view.showMessage("cancel " + participantId + " -> " + eventId);
        try {
            facade.cancel(participantId, eventId);
        } catch (RegistrationException e) {
            view.showError(e.getMessage());
        }
    }

    public void closeEvent(String eventId) {
        try {
            facade.closeEvent(eventId);
            view.showMessage(eventId + " closed");
        } catch (RegistrationException e) {
            view.showError(e.getMessage());
        }
    }

    public void reopenEvent(String eventId) {
        try {
            facade.reopenEvent(eventId);
            view.showMessage(eventId + " reopened");
        } catch (RegistrationException e) {
            view.showError(e.getMessage());
        }
    }

    public void showEvents() {
        view.showEvents(facade.listEvents());
    }

    public void showRegistrations(String participantId) {
        try {
            view.showRegistrations(facade.participantName(participantId),
                    facade.listRegistrations(participantId));
        } catch (RegistrationException e) {
            view.showError(e.getMessage());
        }
    }

    public void showWaitlist(String eventId) {
        try {
            view.showList("Waiting list of " + facade.eventTitle(eventId),
                    facade.waitlistNames(eventId));
        } catch (RegistrationException e) {
            view.showError(e.getMessage());
        }
    }

    public void showCommandHistory() {
        view.showList("Command history", facade.getCommandHistory());
    }

    public void showAuditLog() {
        view.showList("Audit log", facade.getAuditLog());
    }
}