package command;

import exception.RegistrationException;
import model.Event;
import model.Participant;
import policy.RegistrationPolicy;

public class RegisterCommand implements Command {
    private final Event event;
    private final Participant participant;
    private final RegistrationPolicy policy;

    public RegisterCommand(Event event, Participant participant, RegistrationPolicy policy) {
        this.event = event;
        this.participant = participant;
        this.policy = policy;
    }

    @Override
    public void execute() throws RegistrationException {
        event.register(participant, policy);
    }

    @Override
    public String describe() {
        return "REGISTER " + participant.getParticipant_name() + " -> " + event.getEvent_title();
    }
}