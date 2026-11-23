package exception;
//Cancelling a registration that doesn't exist//
public class RegistrationNotFoundException extends RegistrationException{
    public RegistrationNotFoundException(String message){
        super(message);
    }
}
