package claimsrecovery.exceptions;
public class TransientProcessingException extends ClaimProcessingException {
    public TransientProcessingException(String msg) {
        super(msg);
    }
}
