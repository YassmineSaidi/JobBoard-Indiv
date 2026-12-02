package esprit.canditature.feignClient;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Component
public class CandidatClientFallbackFactory implements FallbackFactory<CandidatClient> {
 private static final Logger log=LoggerFactory.getLogger(CandidatClientFallbackFactory.class);
 @Override public CandidatClient create(Throwable cause){
  return id -> {
   RuntimeException error=FallbackErrors.translate("CANDIDAT",cause);
   log.warn("Fallback CANDIDAT, id={} : {}",id,error.getMessage());
   throw error;
  };
 }
}
