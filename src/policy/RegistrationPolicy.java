package policy;

import exception.RegistrationException;
import model.Event;
import model.Participant;

import java.util.Deque;

public interface RegistrationPolicy {

    // Throws if this participant is not allowed to register for this event
    void checkEligibility(Participant participant, Event event) throws RegistrationException;

    // Decides WHERE the participant goes in the waitlist
    void addToWaitlist(Deque<Participant> waitlist, Participant participant);

    // Used in reports/logs
    String getName();
}