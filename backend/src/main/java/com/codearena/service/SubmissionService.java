package com.codearena.service;
import com.codearena.dto.Contracts.*;
import com.codearena.repository.*;
import com.codearena.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.nio.charset.StandardCharsets;
@Service
public class SubmissionService {
 private final SubmissionRepository repo;private final ProblemRepository problems;private final ContestService contests;
 public SubmissionService(SubmissionRepository repo,ProblemRepository problems,ContestService contests){this.repo=repo;this.problems=problems;this.contests=contests;}
 @Transactional public Submission enqueue(long user,SubmissionInput r,String mode,Long contest){
  if(r.sourceCode().getBytes(StandardCharsets.UTF_8).length>65536||(r.input()!=null&&r.input().getBytes(StandardCharsets.UTF_8).length>65536))throw ApiException.bad("Source or input exceeds 64 KiB");
  if(mode.equals("RUN")&&r.input()==null)throw ApiException.bad("Custom input is required");
  var problem=problems.byId(r.problemId());String inputFormat="TYPED".equals(r.inputFormat())?TypedIo.format(problem.description()):"JSON";
  if(contest!=null)contests.validateSubmission(user,contest,r.problemId());
  repo.lockUser(user);repo.lockQueue();
  if(repo.active(user)>=10||repo.totalActive()>=1000)throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Evaluation queue capacity reached");
  UUID id=UUID.randomUUID();repo.create(id,user,r.problemId(),contest,r,mode,inputFormat);return repo.owned(user,id);
 }
 public List<Submission> mine(long user){return repo.mine(user);}
 public Submission one(long user,UUID id){return repo.owned(user,id);}
 public JudgeStatus judgeStatus(){return repo.judgeStatus();}
 public List<String> solved(long user){return repo.solved(user);}
 public Analytics analytics(long user){return repo.analytics(user);}
 public List<Rank> rankings(){return repo.rankings();}
}
