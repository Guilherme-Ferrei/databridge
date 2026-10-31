package com.databridge.migration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = false)
public record MigrationSpec(List<TableRule> tables) {
    public MigrationSpec { tables = tables == null ? List.of() : List.copyOf(tables); if(tables.isEmpty()) throw new IllegalArgumentException("At least one table mapping is required"); }
    @JsonIgnoreProperties(ignoreUnknown = false)
    public record TableRule(String sourceSchema,String sourceTable,String destinationSchema,String destinationTable,boolean createDestination,List<String> conflictColumns,List<ColumnRule> columns) {
        public TableRule { sourceSchema=blank(sourceSchema,"main");destinationSchema=blank(destinationSchema,"public");conflictColumns=conflictColumns==null?List.of():List.copyOf(conflictColumns);columns=columns==null?List.of():List.copyOf(columns);if(columns.isEmpty())throw new IllegalArgumentException("Each table needs column mappings"); }
    }
    @JsonIgnoreProperties(ignoreUnknown = false)
    public record ColumnRule(String sourceColumn,String destinationColumn,String destinationType,boolean nullable,String defaultValue,List<TransformRule> transforms,boolean ignored) {
        public ColumnRule { transforms=transforms==null?List.of():List.copyOf(transforms); }
    }
    @JsonIgnoreProperties(ignoreUnknown = false)
    public record TransformRule(Transform type,String argument,String secondaryArgument) {}
    public enum Transform { TRIM, UPPERCASE, LOWERCASE, REPLACE, CONCAT, SPLIT, DATE_FORMAT, BOOLEAN_NORMALIZE, NUMBER_NORMALIZE, DEFAULT_IF_NULL }
    private static String blank(String s,String fallback){return s==null||s.isBlank()?fallback:s;}
}

