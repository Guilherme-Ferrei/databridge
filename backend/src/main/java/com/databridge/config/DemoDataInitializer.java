package com.databridge.config;

import com.databridge.domain.*;
import com.databridge.repository.*;
import com.databridge.service.CredentialCipher;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component @Profile("demo")
public class DemoDataInitializer implements ApplicationRunner {
    private final UserRepository users;private final ConnectionRepository connections;private final MigrationPlanRepository plans;private final PasswordEncoder passwordEncoder;private final CredentialCipher cipher;private final ObjectMapper json;private final DataBridgeProperties properties;private final Environment environment;
    public DemoDataInitializer(UserRepository users,ConnectionRepository connections,MigrationPlanRepository plans,PasswordEncoder passwordEncoder,CredentialCipher cipher,ObjectMapper json,DataBridgeProperties properties,Environment environment){this.users=users;this.connections=connections;this.plans=plans;this.passwordEncoder=passwordEncoder;this.cipher=cipher;this.json=json;this.properties=properties;this.environment=environment;}
    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        createSqlite();
        if (users.findByEmailIgnoreCase("demo@databridge.local").isPresent()) return;
        var user = new UserAccount();
        user.setName("Demo Data Engineer");
        user.setEmail("demo@databridge.local");
        user.setPasswordHash(passwordEncoder.encode(environment.getProperty("DEMO_USER_PASSWORD", "DataBridgeDemo!2026")));
        user.setRole(UserAccount.Role.ADMIN);
        users.save(user);
        String sourcePassword = environment.getProperty("DEMO_DB_PASSWORD", "demo_source_password");
        String destinationPassword = environment.getProperty("DESTINATION_DB_PASSWORD", "demo_destination_password");
        var pg = connection(user, "PostgreSQL ERP", DatabaseConnection.Engine.POSTGRESQL, DatabaseConnection.Purpose.SOURCE, "source-postgres", 5432, "source", "source_reader", sourcePassword);
        connection(user, "MySQL Commerce", DatabaseConnection.Engine.MYSQL, DatabaseConnection.Purpose.SOURCE, "source-mysql", 3306, "source", "source_reader", sourcePassword);
        connection(user, "SQLite Legacy", DatabaseConnection.Engine.SQLITE, DatabaseConnection.Purpose.SOURCE, null, null, Path.of(properties.sqliteRoot(), "sqlite-source.db").toString(), null, null);
        var destination = connection(user, "PostgreSQL Analytics", DatabaseConnection.Engine.POSTGRESQL, DatabaseConnection.Purpose.DESTINATION, "destination-postgres", 5432, "destination", "destination_writer", destinationPassword);
        var columns = List.of(
                column("id", "id", "BIGINT", false, List.of()),
                column("full_name", "name", "TEXT", false, List.of(Map.of("type", "TRIM"))),
                column("email", "email", "TEXT", true, List.of(Map.of("type", "LOWERCASE"))),
                column("active", "active", "BOOLEAN", false, List.of(Map.of("type", "BOOLEAN_NORMALIZE"))),
                column("credit_limit", "credit_limit", "NUMERIC", true, List.of()),
                column("birth_date", "birth_date", "DATE", true, List.of()),
                column("created_at", "created_at", "TIMESTAMPTZ", false, List.of()),
                column("metadata", "metadata", "JSONB", true, List.of()));
        var table = new LinkedHashMap<String, Object>();
        table.put("sourceSchema", "public"); table.put("sourceTable", "customers");
        table.put("destinationSchema", "public"); table.put("destinationTable", "customers");
        table.put("createDestination", true); table.put("conflictColumns", List.of("id")); table.put("columns", columns);
        var plan = new MigrationPlan();
        plan.setOwner(user); plan.setName("Clientes ERP → Analytics"); plan.setSource(pg); plan.setDestination(destination);
        plan.setBatchSize(100); plan.setDuplicatePolicy(MigrationPlan.DuplicatePolicy.UPSERT);
        plan.setMappingJson(json.writeValueAsString(Map.of("tables", List.of(table))));
        plans.save(plan);
    }
    private DatabaseConnection connection(UserAccount owner,String name,DatabaseConnection.Engine engine,DatabaseConnection.Purpose purpose,String host,Integer port,String database,String username,String password){var c=new DatabaseConnection();c.setOwner(owner);c.setName(name);c.setEngine(engine);c.setPurpose(purpose);c.setHost(host);c.setPort(port);c.setDatabaseName(database);c.setUsernameEncrypted(cipher.encrypt(username));c.setPasswordEncrypted(cipher.encrypt(password));return connections.save(c);}
    private Map<String,Object> column(String source,String target,String type,boolean nullable,List<Map<String,String>> transforms){var value=new LinkedHashMap<String,Object>();value.put("sourceColumn",source);value.put("destinationColumn",target);value.put("destinationType",type);value.put("nullable",nullable);value.put("defaultValue",null);value.put("transforms",transforms);value.put("ignored",false);return value;}
    private void createSqlite()throws Exception{Path root=Path.of(properties.sqliteRoot()).toAbsolutePath().normalize();Files.createDirectories(root);Path db=root.resolve("sqlite-source.db");if(Files.exists(db))return;try(Connection c=DriverManager.getConnection("jdbc:sqlite:"+db)){try(Statement s=c.createStatement()){s.execute("CREATE TABLE contacts (id INTEGER PRIMARY KEY, display_name TEXT NOT NULL, email TEXT, subscribed TEXT, imported_at TEXT)");s.execute("CREATE UNIQUE INDEX idx_contacts_email ON contacts(email)");s.execute("INSERT INTO contacts VALUES (1,'  Alice Legacy  ','ALICE@EXAMPLE.LOCAL','yes','2026-01-05T10:00:00'),(2,'Bob Legacy',NULL,'no','2026-01-06T10:00:00')");}}}
}

