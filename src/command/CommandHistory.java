package command;

import exception.RegistrationException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// The invoker: runs commands and records successes and failures
public class CommandHistory {
    private final List<String> log = new ArrayList<>();

    public void run(Command c) throws RegistrationException {
        try {
            c.execute();
            log.add("OK     " + c.describe());
        } catch (RegistrationException ex) {
            log.add("FAILED " + c.describe() + "  (" + ex.getMessage() + ")");
            throw ex;
        }
    }

    public List<String> getLog() {
        return Collections.unmodifiableList(log);
    }
}