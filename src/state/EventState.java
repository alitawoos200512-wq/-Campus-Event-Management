package state;

import exception.RegistrationException;
import model.Event;
import model.Participant;
import policy.RegistrationPolicy;

public interface EventState {
    void register(Event event, Participant p, RegistrationPolicy policy) throws RegistrationException;
    void cancel(Event event, Participant p) throws RegistrationException;
    String getName();
}