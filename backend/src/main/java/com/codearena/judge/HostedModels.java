package com.codearena.judge;
import java.util.UUID;
import java.util.List;
final class HostedModels {
 enum Verdict {ACCEPTED,WRONG_ANSWER,COMPILATION_ERROR,RUNTIME_ERROR,TIME_LIMIT_EXCEEDED,MEMORY_LIMIT_EXCEEDED,OUTPUT_LIMIT_EXCEEDED,INTERNAL_ERROR,COMPLETED}
 record Job(UUID id,int attempt,long problemId,String language,String code,String mode,String input){}
 record Test(long id,String input,String expected){}
 record Result(Verdict verdict,String stdout,String diagnostics,Long runtimeMs,Long memoryKb){}
 record CaseResult(long id,Verdict verdict,Long runtimeMs,Long memoryKb){}
 record Evaluation(Verdict verdict,Long runtimeMs,Long memoryKb,Integer passed,Integer total,String output,List<CaseResult> cases){}
}
