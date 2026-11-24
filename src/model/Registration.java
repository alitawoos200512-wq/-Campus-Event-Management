package model;

import java.time.LocalDateTime;

public class Registration {
    private final Participant participant;
    private final Event event;
    private final LocalDateTime time;

    public Registration(Participant participant, Event event) {
        this.participant = participant;
        this.event = event;
        this.time = LocalDateTime.now();
    }

    public Participant getParticipant() { return participant; }
    public Event getEvent() { return event; }
    public LocalDateTime getTime() { return time; }
}
