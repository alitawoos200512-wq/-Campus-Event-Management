package facade;

import command.*;
import exception.*;
import model.*;
import observer.*;
import policy.PolicyFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class EventRegistrationFacade {
    private final Map<String, Event> events = new LinkedHashMap<>();
    private final Map<String, Participant> participants = new LinkedHashMap<>();
    private final List<EventObserver> observers = new ArrayList<>();
    private final CommandHistory history = new CommandHistory();
    private final AuditLogger auditLogger = new AuditLogger();

    public EventRegistrationFacade(Consumer<String> notificationOutput) {
        observers.add(new ParticipantNotifier(notificationOutput));
        observers.add(auditLogger);
    }

    // ---------- setup ----------
    public void addEvent(Event e) {
        for (EventObserver o : observers) {
            e.addObserver(o);                    // every event gets every observer
        }
        events.put(e.getEvent_id(), e);
    }

    public void addParticipant(Participant p) {
        participants.put(p.getParticipant_id(), p);
    }

    // ---------- operations ----------
    public void register(String participantId, String eventId) throws RegistrationException {
        Participant p = findParticipant(participantId);
        Event e = findEvent(eventId);
        history.run(new RegisterCommand(e, p, PolicyFactory.forType(p.getType())));
    }

    public void cancel(String participantId, String eventId) throws RegistrationException {
        Participant p = findParticipant(participantId);
        Event e = findEvent(eventId);
        history.run(new CancelCommand(e, p));
    }

    public void closeEvent(String eventId) throws RegistrationException {
        findEvent(eventId).close();
    }

    public void reopenEvent(String eventId) throws RegistrationException {
        findEvent(eventId).reopen();
    }

    // ---------- queries ----------
    public List<Event> listEvents() {
        return new ArrayList<>(events.values());
    }

    public List<Registration> listRegistrations(String participantId) throws RegistrationException {
        return findParticipant(participantId).getRegistrations();
    }

    public String participantName(String participantId) throws RegistrationException {
        return findParticipant(participantId).getParticipant_name();
    }

    public String eventTitle(String eventId) throws RegistrationException {
        return findEvent(eventId).getEvent_title();
    }

    public List<String> waitlistNames(String eventId) throws RegistrationException {
        List<String> names = new ArrayList<>();
        for (Participant p : findEvent(eventId).getWaitlist()) {
            names.add(p.getParticipant_name());
        }
        return names;
    }

    public List<String> getCommandHistory() {
        return history.getLog();
    }
    public List<String> getAuditLog() {
        return auditLogger.getEntries();
    }


    // ---------- helpers ----------
    private Event findEvent(String id) throws RegistrationException {
        Event e = events.get(id);
        if (e == null) throw new RegistrationException("Unknown event: " + id);
        return e;
    }

    private Participant findParticipant(String id) throws RegistrationException {
        Participant p = participants.get(id);
        if (p == null) throw new RegistrationException("Unknown participant: " + id);
        return p;
    }
}