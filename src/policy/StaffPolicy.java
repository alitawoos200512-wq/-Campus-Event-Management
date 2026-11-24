package policy;

import exception.*;
import model.Event;
import model.Participant;

import java.util.Deque;

public class StaffPolicy implements RegistrationPolicy {

    @Override
    public void checkEligibility(Participant participant, Event event) throws RegistrationException {
        if (event.hasRegistration(participant)) {
            throw new DuplicateRegistrationException(
                    participant.getParticipant_name() + " is already registered for " + event.getEvent_title());
        }
    }

    @Override
    public void addToWaitlist(Deque<Participant> waitlist, Participant participant) {
        waitlist.addFirst(participant);     // priority: jumps to the front
    }

    @Override
    public String getName() { return "Staff policy"; }
}