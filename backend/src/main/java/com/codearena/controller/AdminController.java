package com.codearena.controller;
import com.codearena.dto.Contracts.*;
import com.codearena.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/admin")
public class AdminController {
 private final ProblemService problems;private final ContestService contests;
 public AdminController(ProblemService problems,ContestService contests){this.problems=problems;this.contests=contests;}
 @GetMapping("/problems/{id}/test-cases") public java.util.List<AdminTestCase> cases(@PathVariable long id){return problems.cases(id);}
 @PostMapping("/problems") @ResponseStatus(HttpStatus.CREATED) public Problem create(@Valid @RequestBody ProblemInput input){return problems.create(input);}
 @PutMapping("/problems/{id}") public Problem update(@PathVariable long id,@Valid @RequestBody ProblemInput input){return problems.update(id,input);}
 @PostMapping("/problems/{id}/test-cases") @ResponseStatus(HttpStatus.NO_CONTENT) public void test(@PathVariable long id,@Valid @RequestBody TestInput input){problems.addCase(id,input);}
 @DeleteMapping("/problems/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void archive(@PathVariable long id){problems.archive(id);}
 @PostMapping("/contests") @ResponseStatus(HttpStatus.CREATED) public Contest contest(@Valid @RequestBody ContestInput input){return contests.create(input);}
}
