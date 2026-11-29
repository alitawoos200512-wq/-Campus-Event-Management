package state;

import exception.*;
import model.*;
import observer.RegistrationEventType;
import policy.RegistrationPolicy;

public class OpenState implements EventState {

    @Override
    public void register(Event event, Participant p, RegistrationPolicy policy) throws RegistrationException {
        policy.checkEligibility(p,event);
        event.addRegistration(new Registration(p, event));
        event.notifyObservers(RegistrationEventType.REGISTERED,p);
        if(event.getAvailableseats()==0){
            event.setState(new FullState());
        }
    }

    @Override
    public void cancel(Event event, Participant p) throws RegistrationException {
        Registration r = event.findRegistration(p).orElseThrow(() ->
                new RegistrationNotFoundException(
                        p.getParticipant_name() + " is not registered for " + event.getEvent_title()));
        event.removeRegistration(r);
        event.notifyObservers(RegistrationEventType.CANCELLED, p);
    }

    @Override
    public String getName() { return "OPEN"; }
}
