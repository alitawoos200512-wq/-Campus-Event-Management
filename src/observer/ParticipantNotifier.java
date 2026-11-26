package observer;

import model.Event;
import model.Participant;
import java.util.function.Consumer;

public class ParticipantNotifier implements EventObserver {
    private final Consumer<String> output;

    public ParticipantNotifier(Consumer<String> output) {
        this.output = output;
    }

    @Override
    public void update(RegistrationEventType type, Event event, Participant p) {
        String msg;
        switch (type) {
            case REGISTERED:
                msg = "Seat confirmed in '" + event.getEvent_title() + "'.";
                break;
            case WAITLISTED:
                msg = "'" + event.getEvent_title() + "' is full. You are on the waiting list.";
                break;
            case CANCELLED:
                msg = "Your registration for '" + event.getEvent_title() + "' was cancelled.";
                break;
            case PROMOTED:
                msg = "A seat opened in '" + event.getEvent_title() + "'. You are now registered.";
                break;
            default:
                msg = type.name();
        }
        output.accept("To " + p.getParticipant_name() + ": " + msg);
    }
}