package com.codearena.service;
import com.codearena.dto.Contracts.*;
import com.codearena.repository.ProblemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class ProblemService {
 private final ProblemRepository repo;
 public ProblemService(ProblemRepository repo){this.repo=repo;}
 public List<AdminTestCase> cases(long id){repo.byId(id);return repo.cases(id);}
 public List<Problem> list(){return repo.all();}
 public Problem one(String slug){return repo.bySlug(slug);}
 @Transactional public Problem create(ProblemInput p){long id=repo.create(p);p.examples().forEach(t->repo.addCase(id,t));return repo.byId(id);}
 @Transactional public Problem update(long id,ProblemInput p){repo.update(id,p);p.examples().forEach(t->repo.addCase(id,t));return repo.byId(id);}
 @Transactional public void addCase(long id,TestInput t){repo.byId(id);repo.addCase(id,t);}
 public void archive(long id){repo.archive(id);}
 public List<String> bookmarks(long user){return repo.bookmarks(user);}
 public void bookmark(long user,String slug,boolean saved){long id=repo.bySlug(slug).id();if(saved)repo.bookmark(user,id);else repo.unbookmark(user,id);}
}
