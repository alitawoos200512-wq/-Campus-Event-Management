package observer;

import model.Event;
import model.Participant;

public interface EventObserver {
    void update(RegistrationEventType type, Event event, Participant participant);
}