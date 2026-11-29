package state;

import exception.*;
import model.*;
import observer.RegistrationEventType;
import policy.PolicyFactory;
import policy.RegistrationPolicy;

import java.util.Iterator;
import java.util.Optional;

public class FullState implements EventState {

    @Override
    public void register(Event e, Participant p, RegistrationPolicy policy) throws RegistrationException {
        if (e.isWaitlisted(p)) {
            throw new DuplicateRegistrationException(
                    p.getParticipant_name() + " is already on the waiting list");
        }
        policy.checkEligibility(p, e);                          // Strategy: duplicates, limits
        if (!e.isWaitlistEnabled()) {
            throw new EventFullException(e.getEvent_title() + " is full and has no waiting list");
        }
        policy.addToWaitlist(e.getWaitlist(), p);               // Strategy decides the position
        e.notifyObservers(RegistrationEventType.WAITLISTED, p);
    }

    @Override
    public void cancel(Event e, Participant p) throws RegistrationException {
        Optional<Registration> reg = e.findRegistration(p);
        if (reg.isPresent()) {
            e.removeRegistration(reg.get());
            e.notifyObservers(RegistrationEventType.CANCELLED, p);
            promoteFromWaitlist(e);
        } else if (e.getWaitlist().remove(p)) {                 // leaving the waiting list
            e.notifyObservers(RegistrationEventType.CANCELLED, p);
        } else {
            throw new RegistrationNotFoundException(
                    p.getParticipant_name() + " is not registered for " + e.getEvent_title());
        }
        if (e.getAvailableseats() > 0) {
            e.setState(new OpenState());                        // transition FULL -> OPEN
        }
    }

    private void promoteFromWaitlist(Event e) {
        Iterator<Participant> it = e.getWaitlist().iterator();
        while (it.hasNext() && e.getAvailableseats() > 0) {
            Participant next = it.next();
            try {
                PolicyFactory.forType(next.getType()).checkEligibility(next, e);
                it.remove();
                e.addRegistration(new Registration(next, e));
                e.notifyObservers(RegistrationEventType.PROMOTED, next);
            } catch (RegistrationException ex) {
                // no longer eligible (e.g. student limit reached while waiting): stays on the list
            }
        }
    }

    @Override
    public String getName() { return "FULL"; }
}