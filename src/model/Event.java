package model;

import exception.EventFullException;
import exception.RegistrationNotFoundException;
import observer.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class Event implements Subject {
    private  double event_id;
    private String event_title;
    private String event_date;
    private  double event_capacity;
    private static double availableseats;
    private final List<Registration> registrations = new ArrayList<>();
    private final Deque<Participant> waitlist = new ArrayDeque<>();
    private final List<EventObserver> observers = new ArrayList<>();

    public Event(double event_id,String event_title,String event_date,double event_capacity){
        this.event_id=event_id;
        this.event_title=event_title;
        this.event_date=event_date;
        this.event_capacity=event_capacity;
        availableseats=event_capacity;
    }

    public double getEvent_id() {
        return event_id;
    }

    public String getEvent_title() {
        return event_title;
    }

    public String getEvent_date() {
        return event_date;
    }

    public double getAvailableseats() {
        return availableseats;
    }

    public double getEvent_capacity() {
        return event_capacity;
    }

    public void addRegistration(Registration r) throws EventFullException {
        if(getAvailableseats()==0){
            throw new EventFullException("Event " + event_title + " is full");
        }
        registrations.add(r);
        availableseats--;
    }

    public void removeRegistration(Registration r) throws RegistrationNotFoundException {
        if (!registrations.remove(r)) {
            throw new RegistrationNotFoundException("No such registration in " + event_title);
        }
        availableseats++;
    }
    public boolean hasRegistration(Participant p) {
        return registrations.stream().anyMatch(r ->r.getParticipant().equals(p));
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
}
