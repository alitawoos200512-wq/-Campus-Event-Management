package policy;

import exception.*;
import model.Event;
import model.Participant;

import java.util.Deque;

public class StudentPolicy implements RegistrationPolicy {

    public static final int MAX_ACTIVE_REGISTRATIONS = 3;

    @Override
    public void checkEligibility(Participant participant, Event event) throws RegistrationException {
        if (event.hasRegistration(participant)) {
            throw new DuplicateRegistrationException(
                    participant.getParticipant_name() + " is already registered for " + event.getEvent_title());
        }
        if (participant.getRegistrations().size() >= MAX_ACTIVE_REGISTRATIONS) {
            throw new RegistrationLimitExceededException(
                    participant.getParticipant_name() + " reached the student limit of "
                            + MAX_ACTIVE_REGISTRATIONS + " events");
        }
    }

    @Override
    public void addToWaitlist(Deque<Participant> waitlist, Participant participant) {
        waitlist.addLast(participant);      // normal FIFO
    }

    @Override
    public String getName() { return "Student policy"; }
}