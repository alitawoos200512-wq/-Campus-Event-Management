package exception;
//Same participant registers twice for one event//

public class DuplicateRegistrationException extends  RegistrationException{
    public DuplicateRegistrationException(String message){
        super(message);
    }
}
