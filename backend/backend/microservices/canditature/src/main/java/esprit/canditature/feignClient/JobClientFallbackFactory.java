package esprit.canditature.feignClient;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Component
public class JobClientFallbackFactory implements FallbackFactory<JobClient> {
 private static final Logger log=LoggerFactory.getLogger(JobClientFallbackFactory.class);
 @Override public JobClient create(Throwable cause){
  return id -> {
   RuntimeException error=FallbackErrors.translate("JOB",cause);
   log.warn("Fallback JOB, id={} : {}",id,error.getMessage());
   throw error;
  };
 }
}
