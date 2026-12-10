package com.codearena.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public final class Contracts {
 private Contracts(){}
 public record Register(@NotBlank @Pattern(regexp="[a-zA-Z0-9_]{3,24}") String username,@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(min=8,max=72) String password){}
 public record Login(@NotBlank @Size(max=254) String email,@NotBlank @Size(max=72) String password){}
 public record Refresh(@NotBlank @Size(max=200) String refreshToken){}
 public record Profile(String username,String bio,String role){}
 public record Session(String accessToken,String refreshToken,Profile profile){}
 public record Bio(@NotNull @Size(max=250) String bio){}
 public record Example(String input,String output,String explanation,String practiceInput,String practiceOutput){public Example(String input,String output,String explanation){this(input,output,explanation,null,null);}}
 public record Problem(long id,String slug,String title,String difficulty,List<String> tags,String description,List<String> constraints,List<Example> examples){}
 public record ProblemInput(@NotBlank @Pattern(regexp="[a-z0-9]+(?:-[a-z0-9]+)*") @Size(max=100) String slug,@NotBlank @Size(max=100) String title,@NotBlank @Size(max=10000) String description,@NotBlank @Pattern(regexp="Easy|Medium|Hard") String difficulty,@NotNull @Size(max=20) List<@NotBlank @Size(max=60) String> tags,@NotNull @Size(max=20) List<@NotBlank @Size(max=300) String> constraints,@NotNull @Size(max=100) List<@NotNull @Valid TestInput> examples){}
 public record AdminTestCase(long id,String input,String output,String explanation,boolean hidden){}
 public record TestInput(@NotNull @Size(max=64000) String input,@NotNull @Size(max=64000) String output,@Size(max=1000) String explanation,boolean hidden){}
 public record SubmissionInput(@NotNull @Positive Long problemId,@NotBlank @Pattern(regexp="java|python|cpp|javascript") String language,@NotBlank @Size(max=64000) String sourceCode,@Size(max=64000) String input,@Pattern(regexp="JSON|TYPED") String inputFormat){public SubmissionInput(Long problemId,String language,String sourceCode,String input){this(problemId,language,sourceCode,input,null);}}
 public record Submission(UUID id,String problem,String slug,String language,String status,Instant createdAt,String code,String mode,Long runtimeMs,Long memoryKb,Integer passedCount,Integer totalCount,String output){}
 public record Contest(String id,String name,String description,Instant startsAt,int duration,List<String> problems){}
 public record ContestInput(@NotBlank @Size(max=120) String name,@NotBlank @Size(max=3000) String description,@NotNull @Future Instant startsAt,@Min(1) @Max(1440) int duration,@NotEmpty @Size(max=30) List<@Valid ContestProblem> problems){}
 public record ContestProblem(@Positive long problemId,@Min(1) @Max(10000) int points){}
 public record Rank(String name,long solved,long score,long penalty){}
 public record Discussion(UUID id,String author,String title,String body,Instant createdAt){}
 public record DiscussionInput(@NotBlank @Size(max=100) String title,@NotBlank @Size(max=2000) String body){}
 public record JudgeStatus(boolean workerRecentlySeen,long queued,long processing){}
 public record Analytics(long submissions,long attempted,long solved,long accepted,long evaluated){}
}
