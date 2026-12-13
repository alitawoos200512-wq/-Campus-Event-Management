package observer;

import model.Event;
import model.Participant;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Second concrete observer: records every registration change with a timestamp.
// It is independent of ParticipantNotifier (neither knows the other exists).
public class AuditLogger implements EventObserver {
    private final List<String> entries = new ArrayList<>();

    @Override
    public void update(RegistrationEventType type, Event event, Participant p) {
        String time = LocalDateTime.now().toString();   // plain string, e.g. 2026-12-13T22:46:05.123456
        entries.add(time
                + " | " + type
                + " | " + p.getParticipant_name()
                + " | " + event.getEvent_id()
                + " | seats " + event.getAvailableseats() + "/" + event.getEvent_capacity());
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}