package com.codearena.controller;
import com.codearena.dto.Contracts.*;
import com.codearena.service.*;
import com.codearena.repository.DiscussionRepository;
import com.codearena.security.PrincipalIds;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api")
public class PlatformController {
 private final ProblemService problems;private final ContestService contests;private final SubmissionService submissions;private final DiscussionRepository discussions;
 public PlatformController(ProblemService problems,ContestService contests,SubmissionService submissions,DiscussionRepository discussions){this.problems=problems;this.contests=contests;this.submissions=submissions;this.discussions=discussions;}
 @GetMapping("/judge/status") public JudgeStatus judgeStatus(){return submissions.judgeStatus();}
 @GetMapping("/health") public Map<String,String> health(){return Map.of("status","UP");}
 @GetMapping("/problems") public List<Problem> problems(){return problems.list();}
 @GetMapping("/problems/{slug}") public Problem problem(@PathVariable String slug){return problems.one(slug);}
 @GetMapping("/bookmarks") public List<String> bookmarks(@AuthenticationPrincipal Jwt jwt){return problems.bookmarks(PrincipalIds.id(jwt));}
 @PutMapping("/bookmarks/{slug}") @ResponseStatus(HttpStatus.NO_CONTENT) public void bookmark(@AuthenticationPrincipal Jwt jwt,@PathVariable String slug){problems.bookmark(PrincipalIds.id(jwt),slug,true);}
 @DeleteMapping("/bookmarks/{slug}") @ResponseStatus(HttpStatus.NO_CONTENT) public void unbookmark(@AuthenticationPrincipal Jwt jwt,@PathVariable String slug){problems.bookmark(PrincipalIds.id(jwt),slug,false);}
 @PostMapping("/submissions") @ResponseStatus(HttpStatus.ACCEPTED) public Submission submit(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody SubmissionInput input){return submissions.enqueue(PrincipalIds.id(jwt),input,"SUBMIT",null);}
 @PostMapping("/code/run") @ResponseStatus(HttpStatus.ACCEPTED) public Submission run(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody SubmissionInput input){return submissions.enqueue(PrincipalIds.id(jwt),input,"RUN",null);}
 @GetMapping("/solved") public List<String> solved(@AuthenticationPrincipal Jwt jwt){return submissions.solved(PrincipalIds.id(jwt));}
 @GetMapping("/submissions/me") public List<Submission> mine(@AuthenticationPrincipal Jwt jwt){return submissions.mine(PrincipalIds.id(jwt));}
 @GetMapping("/submissions/{id}") public Submission one(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return submissions.one(PrincipalIds.id(jwt),id);}
 @GetMapping("/contests") public List<Contest> contests(){return contests.all();}
 @GetMapping("/contests/{id}") public Contest contest(@PathVariable long id){return contests.one(id);}
 @GetMapping("/registrations") public List<String> registrations(@AuthenticationPrincipal Jwt jwt){return contests.registrations(PrincipalIds.id(jwt));}
 @PostMapping("/contests/{id}/register") @ResponseStatus(HttpStatus.NO_CONTENT) public void register(@AuthenticationPrincipal Jwt jwt,@PathVariable long id){contests.register(PrincipalIds.id(jwt),id,true);}
 @DeleteMapping("/contests/{id}/register") @ResponseStatus(HttpStatus.NO_CONTENT) public void withdraw(@AuthenticationPrincipal Jwt jwt,@PathVariable long id){contests.register(PrincipalIds.id(jwt),id,false);}
 @PostMapping("/contests/{id}/submit") @ResponseStatus(HttpStatus.ACCEPTED) public Submission compete(@AuthenticationPrincipal Jwt jwt,@PathVariable long id,@Valid @RequestBody SubmissionInput input){return submissions.enqueue(PrincipalIds.id(jwt),input,"SUBMIT",id);}
 @GetMapping("/contests/{id}/leaderboard") public List<Rank> contestRanks(@PathVariable long id){return contests.ranks(id);}
 @GetMapping("/leaderboard") public List<Rank> ranks(){return submissions.rankings();}
 @GetMapping("/analytics/me") public Analytics analytics(@AuthenticationPrincipal Jwt jwt){return submissions.analytics(PrincipalIds.id(jwt));}
 @GetMapping("/discussions") public List<Discussion> discussions(){return discussions.all();}
 @PostMapping("/discussions") @ResponseStatus(HttpStatus.CREATED) public List<Discussion> post(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody DiscussionInput input){discussions.create(PrincipalIds.id(jwt),input);return discussions.all();}
}
