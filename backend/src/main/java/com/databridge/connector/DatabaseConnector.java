package com.databridge.connector;

import com.databridge.connector.SchemaModels.*;
import java.sql.Connection;

public interface DatabaseConnector {
    boolean supports(com.databridge.domain.DatabaseConnection.Engine engine);
    Connection open(ConnectionDescriptor descriptor) throws Exception;
    default ConnectionTest test(ConnectionDescriptor descriptor) {
        long start = System.nanoTime();
        try (Connection c = open(descriptor)) {
            var meta = c.getMetaData();
            return new ConnectionTest(true, meta.getDatabaseProductName(), meta.getDatabaseProductVersion(), (System.nanoTime()-start)/1_000_000, "Connection established");
        } catch (Exception e) { return new ConnectionTest(false, null, null, (System.nanoTime()-start)/1_000_000, sanitize(e)); }
    }
    DatabaseSchema inspect(ConnectionDescriptor descriptor);
    Page preview(ConnectionDescriptor descriptor, String schema, String table, int page, int size);
    Batch readBatch(ConnectionDescriptor descriptor, String schema, String table, long offset, int size);
    long count(ConnectionDescriptor descriptor, String schema, String table);
    private static String sanitize(Exception e) { String m=e.getMessage(); return m == null ? e.getClass().getSimpleName() : m.replaceAll("(?i)(password|pwd)=[^;&\\s]+", "$1=***"); }
}

