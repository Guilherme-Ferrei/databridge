package com.databridge.migration;

import com.databridge.connector.SchemaModels.*;
import com.databridge.domain.MigrationPlan;
import com.databridge.service.ConnectionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class SimulationService {
    private final ObjectMapper json;private final ConnectionService connections;private final ValueTransformer values;
    public SimulationService(ObjectMapper json,ConnectionService connections,ValueTransformer values){this.json=json;this.connections=connections;this.values=values;}
    public MigrationSpec parse(String value){try{return json.readValue(value,MigrationSpec.class);}catch(Exception e){throw new IllegalArgumentException("Invalid mapping definition: "+e.getMessage());}}
    public Simulation simulate(MigrationPlan plan){MigrationSpec spec=parse(plan.getMappingJson());DatabaseSchema source=connections.inspect(plan.getSource());DatabaseSchema destination=connections.inspect(plan.getDestination());var tables=new ArrayList<TableSimulation>();var risks=new ArrayList<Risk>();long total=0;
        for(int i=0;i<spec.tables().size();i++){var rule=spec.tables().get(i);var sourceTable=find(source,rule.sourceSchema(),rule.sourceTable());var target=findOptional(destination,rule.destinationSchema(),rule.destinationTable());long rows=sourceTable.estimatedRows();if(rows>0)total+=rows;var tableRisks=new ArrayList<Risk>();if(target==null&&!rule.createDestination())tableRisks.add(new Risk("BLOCKING","TARGET_MISSING","Destination table does not exist"));
            for(var col:rule.columns()){if(col.ignored())continue;var sourceCol=sourceTable.columns().stream().filter(c->c.name().equals(col.sourceColumn())).findFirst().orElse(null);if(sourceCol==null)tableRisks.add(new Risk("BLOCKING","SOURCE_COLUMN_MISSING","Column "+col.sourceColumn()+" does not exist"));try{values.canonical(col.destinationType());}catch(Exception e){tableRisks.add(new Risk("BLOCKING","UNSUPPORTED_TYPE",e.getMessage()));}if(sourceCol!=null&&!col.nullable()&&sourceCol.nullable()&&col.defaultValue()==null)tableRisks.add(new Risk("WARNING","NULLABILITY","Nullable source may violate destination constraint: "+col.destinationColumn()));if(sourceCol!=null&&col.destinationType().toUpperCase(Locale.ROOT).startsWith("VARCHAR")&&sourceCol.size()!=null&&sourceCol.size()>255)tableRisks.add(new Risk("WARNING","TRUNCATION","Review text length for "+col.destinationColumn()));}
            risks.addAll(tableRisks);tables.add(new TableSimulation(i,rule.sourceSchema()+"."+rule.sourceTable(),rule.destinationSchema()+"."+rule.destinationTable(),rows,rule.columns().stream().filter(c->!c.ignored()).count(),tableRisks));}
        return new Simulation(tables,total,risks,risks.stream().noneMatch(r->r.severity().equals("BLOCKING")),List.of("Validate mappings and dependencies","Create missing destination tables when authorized","Stream source rows in batches of "+plan.getBatchSize(),"Commit each batch and persist checkpoint","Compare counts and rejection totals"));}
    public List<Map<String,Object>> preview(MigrationPlan plan,int tableIndex,int limit){MigrationSpec spec=parse(plan.getMappingJson());if(tableIndex<0||tableIndex>=spec.tables().size())throw new IllegalArgumentException("Invalid table index");var t=spec.tables().get(tableIndex);var page=connections.preview(plan.getSource(),t.sourceSchema(),t.sourceTable(),0,Math.min(limit,50));var out=new ArrayList<Map<String,Object>>();for(var row:page.rows()){var mapped=new LinkedHashMap<String,Object>();for(var c:t.columns())if(!c.ignored())mapped.put(c.destinationColumn(),values.transform(row.get(c.sourceColumn()),c));out.add(mapped);}return out;}
    private TableInfo find(DatabaseSchema s,String schema,String table){var found=findOptional(s,schema,table);if(found==null)throw new IllegalArgumentException("Source table not found: "+schema+"."+table);return found;}
    private TableInfo findOptional(DatabaseSchema s,String schema,String table){return s.schemas().stream().filter(x->x.name().equals(schema)).flatMap(x->x.tables().stream()).filter(x->x.name().equals(table)).findFirst().orElse(null);}
    public record Risk(String severity,String code,String message){} public record TableSimulation(int order,String source,String destination,long estimatedRecords,long mappedColumns,List<Risk> risks){} public record Simulation(List<TableSimulation> tables,long estimatedRecords,List<Risk> risks,boolean executable,List<String> executionPlan){}
}

