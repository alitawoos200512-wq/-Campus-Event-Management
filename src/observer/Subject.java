package observer;

import model.Participant;

public interface Subject {
    void addObserver(EventObserver o);
    void removeObserver(EventObserver o);
    void notifyObservers(RegistrationEventType type, Participant participant);
}