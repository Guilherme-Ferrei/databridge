package com.databridge.api;

import com.databridge.connector.SchemaModels.*;
import com.databridge.domain.DatabaseConnection;
import com.databridge.security.PrincipalUser;
import com.databridge.service.ConnectionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/connections")
public class ConnectionController {
    private final ConnectionService service;
    public ConnectionController(ConnectionService service){this.service=service;}
    @GetMapping public List<ConnectionView> list(@AuthenticationPrincipal PrincipalUser p){return service.list(p.id()).stream().map(ConnectionView::of).toList();}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public ConnectionView create(@AuthenticationPrincipal PrincipalUser p,@Valid @RequestBody ConnectionRequest r){return ConnectionView.of(service.create(p,r.toInput()));}
    @PutMapping("/{id}") public ConnectionView update(@AuthenticationPrincipal PrincipalUser p,@PathVariable UUID id,@Valid @RequestBody ConnectionRequest r){return ConnectionView.of(service.update(p,id,r.toInput()));}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@AuthenticationPrincipal PrincipalUser p,@PathVariable UUID id){service.delete(p,id);}
    @PostMapping("/{id}/test") public ConnectionTest test(@AuthenticationPrincipal PrincipalUser p,@PathVariable UUID id){return service.test(service.require(id,p.id()));}
    @GetMapping("/{id}/schema") public DatabaseSchema schema(@AuthenticationPrincipal PrincipalUser p,@PathVariable UUID id){return service.inspect(service.require(id,p.id()));}
    @GetMapping("/{id}/preview") public Page preview(@AuthenticationPrincipal PrincipalUser p,@PathVariable UUID id,@RequestParam(defaultValue="main") String schema,@RequestParam String table,@RequestParam(defaultValue="0") @Min(0) int page,@RequestParam(defaultValue="25") @Min(1) @Max(100) int size){return service.preview(service.require(id,p.id()),schema,table,page,size);}
    public record ConnectionRequest(@NotBlank @Size(max=120) String name,@NotNull DatabaseConnection.Engine engine,@NotNull DatabaseConnection.Purpose purpose,@Size(max=255) String host,@Min(1) @Max(65535) Integer port,@NotBlank @Size(max=500) String databaseName,@Size(max=255) String username,@Size(max=500) String password,boolean sslEnabled){ConnectionService.ConnectionInput toInput(){return new ConnectionService.ConnectionInput(name,engine,purpose,host,port,databaseName,username,password,sslEnabled);}}
    public record ConnectionView(UUID id,String name,String engine,String purpose,String host,Integer port,String databaseName,boolean sslEnabled,Instant createdAt,Instant updatedAt){static ConnectionView of(DatabaseConnection c){return new ConnectionView(c.getId(),c.getName(),c.getEngine().name(),c.getPurpose().name(),c.getHost(),c.getPort(),c.getDatabaseName(),c.isSslEnabled(),c.getCreatedAt(),c.getUpdatedAt());}}
}

