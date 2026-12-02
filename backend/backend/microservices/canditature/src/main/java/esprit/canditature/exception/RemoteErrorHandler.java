
package esprit.canditature.exception;

import feign.FeignException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RemoteErrorHandler {

    // 404 : Candidat ou job introuvable
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<String> notFound() {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Ressource distante introuvable");
    }

    // 502 : Reponse JSON illisible
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<String> badGateway() {

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body("Reponse distante illisible");
    }

    // 503 : Microservice indisponible
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<String> unavailable() {

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Microservice distant indisponible");
    }
}
