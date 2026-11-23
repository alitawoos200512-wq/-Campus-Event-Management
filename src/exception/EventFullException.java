package exception;
//Event is full and no waiting list is allowed//
public class EventFullException extends RegistrationException{
    public EventFullException(String message){
        super(message);
    }
}
