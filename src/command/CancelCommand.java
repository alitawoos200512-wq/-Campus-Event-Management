package command;

import exception.RegistrationException;
import model.Event;
import model.Participant;

public class CancelCommand implements Command {
    private final Event event;
    private final Participant participant;

    public CancelCommand(Event event, Participant participant) {
        this.event = event;
        this.participant = participant;
    }

    @Override
    public void execute() throws RegistrationException {
        event.cancel(participant);
    }

    @Override
    public String describe() {
        return "CANCEL   " + participant.getParticipant_name() + " -> " + event.getEvent_title();
    }
}