package com.databridge.connector;

import static org.junit.jupiter.api.Assertions.*;
import com.databridge.config.DataBridgeProperties;
import com.databridge.domain.DatabaseConnection;
import java.nio.file.*;
import java.sql.*;
import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class SqliteConnectorTest {
    @TempDir Path directory;
    private ConnectionDescriptor descriptor;
    private SqliteConnector connector;
    @BeforeEach void createDatabase()throws Exception{Path db=directory.resolve("source.db");try(Connection c=DriverManager.getConnection("jdbc:sqlite:"+db)){c.createStatement().execute("CREATE TABLE customers (id INTEGER PRIMARY KEY, name TEXT NOT NULL, active BOOLEAN)");c.createStatement().execute("CREATE INDEX idx_customers_name ON customers(name)");c.createStatement().execute("INSERT INTO customers VALUES (1, 'Ana', 1), (2, 'Bruno', 0)");}var p=new DataBridgeProperties("12345678901234567890123456789012",60,"3q2-7w8R9sT0uV1xY2zA3bC4dE5fG6hI7jK8lM9nO0Q=","http://localhost",true,5,directory.toString());connector=new SqliteConnector(p);descriptor=new ConnectionDescriptor(DatabaseConnection.Engine.SQLITE,DatabaseConnection.Purpose.SOURCE,null,null,db.toString(),null,null,false);}
    @Test void readsSchemaKeysIndexesCountsAndPreview(){var schema=connector.inspect(descriptor);var table=schema.schemas().stream().flatMap(s->s.tables().stream()).filter(t->t.name().equals("customers")).findFirst().orElseThrow();assertEquals(List.of("id"),table.primaryKey());assertEquals(2,table.estimatedRows());assertTrue(table.indexes().stream().anyMatch(i->i.name().equals("idx_customers_name")));var page=connector.preview(descriptor,"main","customers",0,1);assertEquals(1,page.rows().size());assertTrue(page.hasNext());}
    @Test void confinesFilesToConfiguredRoot(){var outside=new ConnectionDescriptor(DatabaseConnection.Engine.SQLITE,DatabaseConnection.Purpose.SOURCE,null,null,directory.resolve("..").resolve("outside.db").toString(),null,null,false);assertFalse(connector.test(outside).success());}
}

