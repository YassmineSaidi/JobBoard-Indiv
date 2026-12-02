package esprit.canditature.feignClient;
import esprit.canditature.exception.*;
import feign.FeignException;
import feign.codec.DecodeException;
final class FallbackErrors {
 private FallbackErrors(){}
 static RuntimeException translate(String service,Throwable cause){
  for(Throwable t=cause;t!=null;t=t.getCause()){
   if(t instanceof RemoteNotFoundException e) return e;
   if(t instanceof RemoteBadGatewayException e) return e;
   if(t instanceof DecodeException) return new RemoteBadGatewayException("Reponse illisible : "+service,t);
   if(t instanceof FeignException.NotFound) return new RemoteNotFoundException(service+" introuvable",t);
   if(t instanceof ServiceIndisponibleException e) return e;
   if(t.getCause()==t) break;
  }
  return new ServiceIndisponibleException(service+" indisponible",cause);
 }
}
