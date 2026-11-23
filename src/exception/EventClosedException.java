package exception;
//Registering for a closed event//
public class EventClosedException extends RegistrationException{
    public EventClosedException(String message){
        super(message);
    }
}
