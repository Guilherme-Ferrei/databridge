package com.databridge.service;

import com.databridge.domain.*;
import com.databridge.migration.*;
import com.databridge.repository.*;
import com.databridge.security.PrincipalUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MigrationService {
    private final MigrationPlanRepository plans;private final MigrationRunRepository runs;private final UserRepository users;private final ConnectionService connections;private final SimulationService simulations;private final MigrationEngine engine;private final AuditService audit;private final ObjectMapper json;
    public MigrationService(MigrationPlanRepository plans,MigrationRunRepository runs,UserRepository users,ConnectionService connections,SimulationService simulations,MigrationEngine engine,AuditService audit,ObjectMapper json){this.plans=plans;this.runs=runs;this.users=users;this.connections=connections;this.simulations=simulations;this.engine=engine;this.audit=audit;this.json=json;}
    public List<MigrationPlan> listPlans(UUID owner){return plans.findAllByOwnerIdOrderByCreatedAtDesc(owner);}public List<MigrationRun> listRuns(UUID owner){return runs.findTop50ByPlanOwnerIdOrderByStartedAtDesc(owner);}public MigrationPlan requirePlan(UUID id,UUID owner){return plans.findByIdAndOwnerId(id,owner).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Migration plan not found"));}public MigrationRun requireRun(UUID id,UUID owner){return runs.findByIdAndPlanOwnerId(id,owner).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Migration run not found"));}
    @Transactional public MigrationPlan create(PrincipalUser p,PlanInput in){var source=connections.require(in.sourceId(),p.id());var destination=connections.require(in.destinationId(),p.id());if(source.getPurpose()!=DatabaseConnection.Purpose.SOURCE||destination.getPurpose()!=DatabaseConnection.Purpose.DESTINATION)throw new IllegalArgumentException("Connection purposes do not match migration direction");String mapping=writeAndValidate(in.mapping());var plan=new MigrationPlan();plan.setOwner(users.getReferenceById(p.id()));plan.setSource(source);plan.setDestination(destination);plan.setName(in.name().trim());plan.setMappingJson(mapping);plan.setDuplicatePolicy(in.duplicatePolicy());plan.setBatchSize(in.batchSize());plans.save(plan);audit.record(p.id(),"PLAN_CREATED","MIGRATION_PLAN",plan.getId(),"{}");return plan;}
    @Transactional public MigrationPlan update(PrincipalUser p,UUID id,PlanInput in){var plan=requirePlan(id,p.id());var source=connections.require(in.sourceId(),p.id());var dest=connections.require(in.destinationId(),p.id());plan.setName(in.name().trim());plan.setSource(source);plan.setDestination(dest);plan.setMappingJson(writeAndValidate(in.mapping()));plan.setDuplicatePolicy(in.duplicatePolicy());plan.setBatchSize(in.batchSize());plan.setUpdatedAt(Instant.now());audit.record(p.id(),"PLAN_UPDATED","MIGRATION_PLAN",id,"{}");return plan;}
    public SimulationService.Simulation simulate(UUID id,UUID owner){return simulations.simulate(requirePlan(id,owner));}public List<Map<String,Object>> preview(UUID id,UUID owner,int table,int limit){return simulations.preview(requirePlan(id,owner),table,limit);}
    @Transactional public MigrationRun start(PrincipalUser p,UUID planId){var plan=requirePlan(planId,p.id());var simulation=simulations.simulate(plan);if(!simulation.executable())throw new IllegalArgumentException("Resolve blocking simulation risks before execution");var run=new MigrationRun();run.setPlan(plan);runs.save(run);audit.record(p.id(),"MIGRATION_STARTED","MIGRATION_RUN",run.getId(),"{}");engine.execute(run.getId());return run;}
    @Transactional public MigrationRun cancel(PrincipalUser p,UUID id){var run=requireRun(id,p.id());if(run.getStatus()==MigrationRun.Status.RUNNING||run.getStatus()==MigrationRun.Status.QUEUED)run.setCancelRequested(true);audit.record(p.id(),"MIGRATION_CANCEL_REQUESTED","MIGRATION_RUN",id,"{}");return run;}
    @Transactional public MigrationRun resume(PrincipalUser p,UUID id){var run=requireRun(id,p.id());if(run.getStatus()!=MigrationRun.Status.FAILED&&run.getStatus()!=MigrationRun.Status.CANCELLED)throw new IllegalArgumentException("Only failed or cancelled runs can be resumed");run.setCancelRequested(false);run.setStatus(MigrationRun.Status.QUEUED);run.setErrorSummary(null);runs.save(run);audit.record(p.id(),"MIGRATION_RESUMED","MIGRATION_RUN",id,"{}");engine.execute(id);return run;}
    public Dashboard dashboard(UUID owner){var history=listRuns(owner);long processed=history.stream().mapToLong(MigrationRun::getProcessedRecords).sum(),rejected=history.stream().mapToLong(MigrationRun::getRejectedRecords).sum();return new Dashboard(plans.findAllByOwnerIdOrderByCreatedAtDesc(owner).size(),runs.countByPlanOwnerIdAndStatus(owner,MigrationRun.Status.COMPLETED),runs.countByPlanOwnerIdAndStatus(owner,MigrationRun.Status.FAILED),processed,rejected,history.stream().limit(8).toList());}
    private String writeAndValidate(Object mapping){try{String value=json.writeValueAsString(mapping);simulations.parse(value);return value;}catch(Exception e){throw new IllegalArgumentException("Invalid mapping: "+e.getMessage());}}
    public record PlanInput(String name,UUID sourceId,UUID destinationId,MigrationPlan.DuplicatePolicy duplicatePolicy,int batchSize,Object mapping){}public record Dashboard(long plans,long completed,long failed,long processed,long rejected,List<MigrationRun> recentRuns){}
}

