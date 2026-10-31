package com.databridge;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest @AutoConfigureMockMvc @Testcontainers(disabledWithoutDocker=true)
class AuthIntegrationTest {
    @Container static final PostgreSQLContainer<?> POSTGRES=new PostgreSQLContainer<>("postgres:17-alpine").withDatabaseName("databridge").withUsername("databridge").withPassword("databridge");
    @DynamicPropertySource static void database(DynamicPropertyRegistry registry){registry.add("spring.datasource.url",POSTGRES::getJdbcUrl);registry.add("spring.datasource.username",POSTGRES::getUsername);registry.add("spring.datasource.password",POSTGRES::getPassword);}
    @Autowired MockMvc mvc;
    @Test void registersLogsInAndProtectsResources()throws Exception{String register="{\"name\":\"Test User\",\"email\":\"test@databridge.local\",\"password\":\"strong-password\"}";String response=mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(register)).andExpect(status().isCreated()).andExpect(jsonPath("$.token").isString()).andReturn().getResponse().getContentAsString();String token=new com.fasterxml.jackson.databind.ObjectMapper().readTree(response).get("token").asText();mvc.perform(get("/api/connections").header("Authorization","Bearer "+token)).andExpect(status().isOk());mvc.perform(get("/api/connections")).andExpect(status().isForbidden());mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"test@databridge.local\",\"password\":\"wrong\"}")).andExpect(status().isUnauthorized());}
}

