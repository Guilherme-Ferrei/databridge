package com.databridge.service;

import com.databridge.config.DataBridgeProperties;
import com.databridge.connector.*;
import com.databridge.connector.SchemaModels.*;
import com.databridge.domain.*;
import com.databridge.repository.*;
import com.databridge.security.PrincipalUser;
import java.net.*;
import java.time.Instant;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ConnectionService {
    private final ConnectionRepository repository; private final UserRepository users; private final CredentialCipher cipher;
    private final List<DatabaseConnector> connectors; private final DataBridgeProperties properties; private final AuditService audit;
    public ConnectionService(ConnectionRepository repository,UserRepository users,CredentialCipher cipher,List<DatabaseConnector> connectors,DataBridgeProperties properties,AuditService audit){this.repository=repository;this.users=users;this.cipher=cipher;this.connectors=connectors;this.properties=properties;this.audit=audit;}
    public List<DatabaseConnection> list(UUID owner){return repository.findAllByOwnerIdOrderByCreatedAtDesc(owner);}
    public DatabaseConnection require(UUID id,UUID owner){return repository.findByIdAndOwnerId(id,owner).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Connection not found"));}
    @Transactional public DatabaseConnection create(PrincipalUser principal,ConnectionInput in){validate(in);var c=new DatabaseConnection();c.setOwner(users.getReferenceById(principal.id()));apply(c,in);repository.save(c);audit.record(principal.id(),"CONNECTION_CREATED","DATABASE_CONNECTION",c.getId(),"{\"engine\":\""+c.getEngine()+"\"}");return c;}
    @Transactional public DatabaseConnection update(PrincipalUser principal,UUID id,ConnectionInput in){validate(in);var c=require(id,principal.id());apply(c,in);c.setUpdatedAt(Instant.now());audit.record(principal.id(),"CONNECTION_UPDATED","DATABASE_CONNECTION",id,"{}");return c;}
    @Transactional public void delete(PrincipalUser principal,UUID id){var c=require(id,principal.id());repository.delete(c);audit.record(principal.id(),"CONNECTION_DELETED","DATABASE_CONNECTION",id,"{}");}
    public ConnectionTest test(DatabaseConnection c){return connector(c.getEngine()).test(descriptor(c));}
    public DatabaseSchema inspect(DatabaseConnection c){return connector(c.getEngine()).inspect(descriptor(c));}
    public Page preview(DatabaseConnection c,String schema,String table,int page,int size){return connector(c.getEngine()).preview(descriptor(c),schema,table,page,size);}
    public ConnectionDescriptor descriptor(DatabaseConnection c){return new ConnectionDescriptor(c.getEngine(),c.getPurpose(),c.getHost(),c.getPort(),c.getDatabaseName(),cipher.decrypt(c.getUsernameEncrypted()),cipher.decrypt(c.getPasswordEncrypted()),c.isSslEnabled());}
    public DatabaseConnector connector(DatabaseConnection.Engine engine){return connectors.stream().filter(x->x.supports(engine)).findFirst().orElseThrow(()->new IllegalArgumentException("Unsupported engine"));}
    private void apply(DatabaseConnection c,ConnectionInput in){c.setName(in.name().trim());c.setEngine(in.engine());c.setPurpose(in.purpose());c.setHost(in.host()==null?null:in.host().trim());c.setPort(in.port());c.setDatabaseName(in.databaseName().trim());c.setSslEnabled(in.sslEnabled());if(in.username()!=null)c.setUsernameEncrypted(cipher.encrypt(in.username()));if(in.password()!=null)c.setPasswordEncrypted(cipher.encrypt(in.password()));}
    private void validate(ConnectionInput in){
        if(in.engine()==DatabaseConnection.Engine.SQLITE&&in.purpose()!=DatabaseConnection.Purpose.SOURCE)throw new IllegalArgumentException("SQLite is supported as source only");
        if(in.purpose()==DatabaseConnection.Purpose.DESTINATION&&in.engine()!=DatabaseConnection.Engine.POSTGRESQL)throw new IllegalArgumentException("PostgreSQL is the only supported destination");
        if(in.engine()!=DatabaseConnection.Engine.SQLITE){if(in.host()==null||in.host().isBlank())throw new IllegalArgumentException("Host is required");validateHost(in.host());}
    }
    private void validateHost(String host){try{for(InetAddress address:InetAddress.getAllByName(host)){if(!properties.allowPrivateDatabaseHosts()&&(address.isAnyLocalAddress()||address.isLoopbackAddress()||address.isSiteLocalAddress()||address.isLinkLocalAddress()))throw new IllegalArgumentException("Private or local database hosts are disabled");}}catch(UnknownHostException e){throw new IllegalArgumentException("Database host cannot be resolved");}}
    public record ConnectionInput(String name,DatabaseConnection.Engine engine,DatabaseConnection.Purpose purpose,String host,Integer port,String databaseName,String username,String password,boolean sslEnabled){}
}

