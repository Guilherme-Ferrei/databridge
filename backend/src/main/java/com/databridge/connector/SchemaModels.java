package com.databridge.connector;

import java.util.*;

public final class SchemaModels {
    private SchemaModels() {}
    public record DatabaseSchema(List<SchemaInfo> schemas) {}
    public record SchemaInfo(String name, List<TableInfo> tables) {}
    public record TableInfo(String schema, String name, String type, long estimatedRows, List<ColumnInfo> columns,
                            List<String> primaryKey, List<ForeignKeyInfo> foreignKeys, List<IndexInfo> indexes) {}
    public record ColumnInfo(String name, String databaseType, int jdbcType, Integer size, Integer scale, boolean nullable, String defaultValue, int ordinal) {}
    public record ForeignKeyInfo(String name, String column, String referencedSchema, String referencedTable, String referencedColumn) {}
    public record IndexInfo(String name, boolean unique, List<String> columns) {}
    public record Page(List<Map<String,Object>> rows, int page, int size, boolean hasNext) {}
    public record Batch(List<String> columns, List<Map<String,Object>> rows, long offset, boolean hasNext) {}
    public record ConnectionTest(boolean success, String databaseProduct, String version, long latencyMs, String message) {}
}

