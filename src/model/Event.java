package model;

import exception.*;
import observer.*;
import state.*;
import policy.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

public class Event implements Subject {
    private  String event_id;
    private String event_title;
    private String event_date;
    private  int event_capacity;
    private  int availableseats;
    private boolean waitlistEnabled;
    private EventState state = new OpenState();
    private final List<Registration> registrations = new ArrayList<>();
    private final Deque<Participant> waitlist = new ArrayDeque<>();
    private final List<EventObserver> observers = new ArrayList<>();

    public Event(String event_id,String event_title,String event_date,int event_capacity,boolean waitlistEnabled){
        if (event_capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        this.event_id=event_id;
        this.event_title=event_title;
        this.event_date=event_date;
        this.event_capacity=event_capacity;
        availableseats=event_capacity;
        this.waitlistEnabled=waitlistEnabled;
    }

    public String getEvent_id() {
        return event_id;
    }

    public String getEvent_title() {
        return event_title;
    }

    public String getEvent_date() {
        return event_date;
    }

    public int getAvailableseats() {
        return availableseats;
    }

    public int getEvent_capacity() {
        return event_capacity;
    }

    public void addRegistration(Registration r) throws EventFullException {
        if(getAvailableseats()==0){
            throw new EventFullException("Event " + event_title + " is full");
        }
        registrations.add(r);
        r.getParticipant().addRegistration(r);
        availableseats--;
    }

    public void removeRegistration(Registration r) throws RegistrationNotFoundException {
        if (!registrations.remove(r)) {
            throw new RegistrationNotFoundException("No such registration in " + event_title);
        }
        r.getParticipant().removeRegistration(r);
        availableseats++;
    }
    public boolean hasRegistration(Participant p) {
        return registrations.stream().anyMatch(r ->r.getParticipant().equals(p));
    }
    public Optional<Registration> findRegistration(Participant p) {
        for (Registration r : registrations) {
            if (r.getParticipant().equals(p)) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }
    public boolean isWaitlisted(Participant p) {
        return waitlist.contains(p);
    }

    public boolean isWaitlistEnabled() {
        return waitlistEnabled;
    }
    public Deque<Participant> getWaitlist() { return waitlist; }
    public List<Registration> getRegistrations() { return registrations; }

    @Override
    public void addObserver(EventObserver o) {
        observers.add(o);
    }
    @Override
    public void removeObserver(EventObserver o) {
        observers.remove(o);
    }
    @Override
    public void notifyObservers(RegistrationEventType type, Participant participant){
        for(EventObserver o :new ArrayList<>(observers)){
            o.update(type,this,participant);
        }
    }

    public void register(Participant p, RegistrationPolicy policy) throws RegistrationException {
        state.register(this, p, policy);
    }

    public void cancel(Participant p) throws RegistrationException {
        state.cancel(this, p);
    }

    public void close() { state = new ClosedState(); }

    public void reopen() { state = (getAvailableseats() == 0) ? new FullState() : new OpenState(); }

    public void setState(EventState s) { this.state = s; }
    public String getStateName() { return state.getName(); }
}
