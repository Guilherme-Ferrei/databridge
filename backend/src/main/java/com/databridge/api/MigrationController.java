package com.databridge.api;

import com.databridge.domain.*;
import com.databridge.migration.*;
import com.databridge.security.PrincipalUser;
import com.databridge.service.MigrationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api")
public class MigrationController {
    private final MigrationService service;private final ObjectMapper json;
    public MigrationController(MigrationService service,ObjectMapper json){this.service=service;this.json=json;}
    @GetMapping("/dashboard") public DashboardView dashboard(@AuthenticationPrincipal PrincipalUser p){var d=service.dashboard(p.id());return new DashboardView(d.plans(),d.completed(),d.failed(),d.processed(),d.rejected(),d.recentRuns().stream().map(RunView::of).toList());}
    @GetMapping("/plans") public List<PlanView> plans(@AuthenticationPrincipal PrincipalUser p){return service.listPlans(p.id()).stream().map(x->PlanView.of(x,json)).toList();}
    @PostMapping("/plans") @ResponseStatus(HttpStatus.CREATED) public PlanView create(@AuthenticationPrincipal PrincipalUser p,@Valid @RequestBody PlanRequest r){return PlanView.of(service.create(p,r.input()),json);}
    @PutMapping("/plans/{id}") public PlanView update(@AuthenticationPrincipal PrincipalUser p,@PathVariable UUID id,@Valid @RequestBody PlanRequest r){return PlanView.of(service.update(p,id,r.input()),json);}
    @PostMapping("/plans/{id}/simulate") public SimulationService.Simulation simulate(@AuthenticationPrincipal PrincipalUser p,@PathVariable UUID id){return service.simulate(id,p.id());}
    @GetMapping("/plans/{id}/preview") public List<Map<String,Object>> preview(@AuthenticationPrincipal PrincipalUser p,@PathVariable UUID id,@RequestParam(defaultValue="0") int table,@RequestParam(defaultValue="10") @Min(1) @Max(50) int limit){return service.preview(id,p.id(),table,limit);}
    @PostMapping("/plans/{id}/execute") @ResponseStatus(HttpStatus.ACCEPTED) public RunView execute(@AuthenticationPrincipal PrincipalUser p,@PathVariable UUID id){return RunView.of(service.start(p,id));}
    @GetMapping("/runs") public List<RunView> runs(@AuthenticationPrincipal PrincipalUser p){return service.listRuns(p.id()).stream().map(RunView::of).toList();}
    @GetMapping("/runs/{id}") public RunView run(@AuthenticationPrincipal PrincipalUser p,@PathVariable UUID id){return RunView.of(service.requireRun(id,p.id()));}
    @PostMapping("/runs/{id}/cancel") public RunView cancel(@AuthenticationPrincipal PrincipalUser p,@PathVariable UUID id){return RunView.of(service.cancel(p,id));}
    @PostMapping("/runs/{id}/resume") @ResponseStatus(HttpStatus.ACCEPTED) public RunView resume(@AuthenticationPrincipal PrincipalUser p,@PathVariable UUID id){return RunView.of(service.resume(p,id));}
    public record PlanRequest(@NotBlank @Size(max=160) String name,@NotNull UUID sourceId,@NotNull UUID destinationId,@NotNull MigrationPlan.DuplicatePolicy duplicatePolicy,@Min(10) @Max(10000) int batchSize,@NotNull Object mapping){MigrationService.PlanInput input(){return new MigrationService.PlanInput(name,sourceId,destinationId,duplicatePolicy,batchSize,mapping);}}
    public record PlanView(UUID id,String name,UUID sourceId,UUID destinationId,String duplicatePolicy,int batchSize,Object mapping,Instant createdAt,Instant updatedAt){static PlanView of(MigrationPlan p,ObjectMapper json){try{return new PlanView(p.getId(),p.getName(),p.getSource().getId(),p.getDestination().getId(),p.getDuplicatePolicy().name(),p.getBatchSize(),json.readValue(p.getMappingJson(),Object.class),p.getCreatedAt(),p.getUpdatedAt());}catch(Exception e){throw new IllegalStateException(e);}}}
    public record RunView(UUID id,UUID planId,String planName,String status,long processedRecords,long rejectedRecords,long totalRecords,long checkpointOffset,int checkpointTable,Instant startedAt,Instant finishedAt,String errorSummary,Object validation){static RunView of(MigrationRun r){Object v=r.getValidationJson();return new RunView(r.getId(),r.getPlan().getId(),r.getPlan().getName(),r.getStatus().name(),r.getProcessedRecords(),r.getRejectedRecords(),r.getTotalRecords(),r.getCheckpointOffset(),r.getCheckpointTable(),r.getStartedAt(),r.getFinishedAt(),r.getErrorSummary(),v);}}
    public record DashboardView(long plans,long completed,long failed,long processed,long rejected,List<RunView> recentRuns){}
}

