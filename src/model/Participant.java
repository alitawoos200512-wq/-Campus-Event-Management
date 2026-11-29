package model;

import java.util.ArrayList;
import java.util.List;

public class Participant {
    private String participant_id;
    private String participant_name;
    private ParticipantType type;
    private final List<Registration> registrations = new ArrayList<>();

    public Participant(String participant_id,String participant_name,ParticipantType type){
        this.participant_id=participant_id;
        this.participant_name=participant_name;
        this.type=type;
    }

    public String getParticipant_id() {
        return this.participant_id;
    }

    public String getParticipant_name() {
        return this.participant_name;
    }

    public ParticipantType getType() {
        return this.type;
    }
    public List<Registration> getRegistrations() { return registrations; }
    public void addRegistration(Registration r) { registrations.add(r); }
    public void removeRegistration(Registration r) { registrations.remove(r); }
}
