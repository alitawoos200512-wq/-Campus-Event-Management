package policy;

import model.ParticipantType;

public class PolicyFactory {
    public static RegistrationPolicy forType(ParticipantType type) {
        switch (type) {
            case STUDENT: return new StudentPolicy();
            case STAFF:   return new StaffPolicy();
            default: throw new IllegalArgumentException("No policy for " + type);
        }
    }
}