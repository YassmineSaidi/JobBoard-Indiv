package esprit.canditature.exception;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;
@Component
public class JobBoardErrorDecoder implements ErrorDecoder {
 @Override public Exception decode(String methodKey,Response response){
  if(response.status()==404) return new RemoteNotFoundException("Ressource distante introuvable : "+methodKey);
  return new ServiceIndisponibleException("Erreur HTTP distante "+response.status()+" : "+methodKey);
 }
}
