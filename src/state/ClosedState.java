package state;

import exception.*;
import model.Event;
import model.Participant;
import policy.RegistrationPolicy;

public class ClosedState implements EventState{

    @Override
    public void register(Event event, Participant p, RegistrationPolicy policy) throws RegistrationException {
        throw new EventClosedException(event.getEvent_title() + " is closed for registration");
    }

    @Override
    public void cancel(Event event, Participant p) throws RegistrationException {
        throw new EventClosedException(event.getEvent_title() + " is closed, changes are not allowed");
    }

    @Override
    public String getName() {
        return "CLOSED";
    }
}
