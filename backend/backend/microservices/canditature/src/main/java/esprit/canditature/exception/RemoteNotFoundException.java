package esprit.canditature.exception;
public class RemoteNotFoundException extends RuntimeException {
 public RemoteNotFoundException(String message){super(message);}
 public RemoteNotFoundException(String message,Throwable cause){super(message,cause);}
}
