package com.awd.candidat;
import com.awd.candidat.entity.*;
import com.awd.candidat.repository.CandidateRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
@Configuration @Profile("demo")
public class DemoData {
 @Bean CommandLineRunner seedCandidates(CandidateRepository repo){return args->{
  if(repo.count()==0){
   Candidate a=new Candidate("Badia","Abouhdid","badia@example.com");
   a.setAddress(new Address("Avenue Habib Bourguiba","12B","1001"));
   repo.save(a);
   repo.save(new Candidate("Ahmed","Ben Ali","ahmed@example.com"));
  }
 };}
}
