package model;

public class Participant {
    private double participant_id;
    private String participant_name;
    private ParticipantType type;

    public Participant(double participant_id,String participant_name,ParticipantType type){
        this.participant_id=participant_id;
        this.participant_name=participant_name;
        this.type=type;
    }

    public double getParticipant_id() {
        return this.participant_id;
    }

    public String getParticipant_name() {
        return this.participant_name;
    }

    public ParticipantType getType() {
        return this.type;
    }
}
