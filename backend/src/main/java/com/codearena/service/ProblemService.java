package com.codearena.service;
import com.codearena.dto.Contracts.*;
import com.codearena.repository.ProblemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import com.codearena.exception.ApiException;
@Service
public class ProblemService {
 private final ProblemRepository repo;
 public ProblemService(ProblemRepository repo){this.repo=repo;}
 public List<AdminTestCase> cases(long id){repo.byId(id);return repo.cases(id);}
 public List<Problem> list(){return repo.all();}
 public Problem one(String slug){return repo.bySlug(slug);}
 @Transactional public Problem create(ProblemInput p){if(p.examples().stream().noneMatch(t->!t.hidden())||p.examples().stream().noneMatch(TestInput::hidden))throw ApiException.bad("Provide a public example and a private test case");long id=repo.create(p);p.examples().forEach(t->repo.addCase(id,t));return repo.byId(id);}
 @Transactional public Problem update(long id,ProblemInput p){repo.update(id,p);validateCapacity(id,p.examples().size());p.examples().forEach(t->repo.addCase(id,t));return repo.byId(id);}
 @Transactional public void addCase(long id,TestInput t){repo.lockProblem(id);validateCapacity(id,1);repo.addCase(id,t);}
 private void validateCapacity(long id,int additional){if(repo.caseCount(id)+additional>100)throw ApiException.bad("A problem can have at most 100 evaluation cases");}
 public void archive(long id){repo.archive(id);}
 public List<String> bookmarks(long user){return repo.bookmarks(user);}
 public void bookmark(long user,String slug,boolean saved){long id=repo.bySlug(slug).id();if(saved)repo.bookmark(user,id);else repo.unbookmark(user,id);}
}
