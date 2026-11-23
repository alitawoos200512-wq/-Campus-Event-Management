package exception;
//Student exceeds the 3-event limit//
public class RegistrationLimitExceededException extends RegistrationException{
    public RegistrationLimitExceededException(String message){
        super(message);
    }
}
