package com.codearena.judge.model;
import java.util.List;
import java.util.UUID;
public final class Models {
 private Models(){}
 public enum Language { java, python, cpp, javascript }
 public enum Verdict { ACCEPTED, WRONG_ANSWER, COMPILATION_ERROR, RUNTIME_ERROR, TIME_LIMIT_EXCEEDED, MEMORY_LIMIT_EXCEEDED, OUTPUT_LIMIT_EXCEEDED, INTERNAL_ERROR, COMPLETED }
 public record Job(UUID id,int attempt,long problemId,Language language,String source,String mode,String customInput,String inputFormat){public Job(UUID id,int attempt,long problemId,Language language,String source,String mode,String customInput){this(id,attempt,problemId,language,source,mode,customInput,"JSON");}}
 public record Test(long id,String input,String expected){}
 public record CaseResult(long id,Verdict verdict,long runtimeMs){}
 public record Evaluation(Verdict verdict,long runtimeMs,Integer passed,Integer total,String output,List<CaseResult> cases){}
 public record Execution(Verdict verdict,String stdout,String stderr,long runtimeMs){}
}
