package com.codearena.service;
import com.codearena.dto.Contracts.*;
import com.codearena.repository.*;
import com.codearena.exception.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;
@Service
public class ContestService {
 private final ContestRepository repo; private final ProblemRepository problems;
 public ContestService(ContestRepository repo,ProblemRepository problems){this.repo=repo;this.problems=problems;}
 public List<Contest> all(){return repo.list();}
 public Contest one(long id){return repo.one(id);}
 public List<String> registrations(long user){return repo.registrations(user);}
 @Transactional public Contest create(ContestInput r){Set<Long> seen=new HashSet<>();for(var p:r.problems()){problems.byId(p.problemId());if(!seen.add(p.problemId()))throw ApiException.bad("Duplicate contest problem");}long id=repo.create(r);r.problems().forEach(p->repo.addProblem(id,p));return repo.one(id);}
 @Transactional public void register(long user,long id,boolean joining){var c=repo.lock(id);if(!Instant.now().isBefore(c.startsAt()))throw ApiException.conflict("Registration has closed");if(joining)repo.register(id,user);else repo.withdraw(id,user);}
 public List<Rank> ranks(long id){repo.one(id);return repo.ranks(id);}
 public void validateSubmission(long user,long contest,long problem){var c=repo.lock(contest);Instant now=Instant.now();if(now.isBefore(c.startsAt())||!now.isBefore(c.startsAt().plusSeconds(c.duration()*60L)))throw ApiException.conflict("Contest is not accepting submissions");if(!repo.registered(contest,user)||!repo.contains(contest,problem))throw ApiException.bad("Contest registration or problem membership required");}
}
