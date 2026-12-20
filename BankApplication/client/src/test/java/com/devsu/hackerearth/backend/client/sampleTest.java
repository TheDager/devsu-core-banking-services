package com.devsu.hackerearth.backend.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import com.devsu.hackerearth.backend.client.controller.ClientController;
import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.service.ClientService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
public class sampleTest {

    private ClientService clientService = mock(ClientService.class);
    private ClientController clientController = new ClientController(clientService);

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createClientTest() {
        // Arrange
        ClientDto newClient = new ClientDto(1L, "Dni", "Name", "Password", "Gender", 1, "Address", "9999999999", true);
        ClientDto createdClient = new ClientDto(1L, "Dni", "Name", "Password", "Gender", 1, "Address", "9999999999",
                true);
        when(clientService.create(newClient)).thenReturn(createdClient);

        // Act
        ResponseEntity<ClientDto> response = clientController.create(newClient);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(createdClient, response.getBody());
    }

    @Test
    void clientShouldExposePersonDataAndItsOwnActiveState() {
        Client client = new Client(4L, "Luis Dager", "1123456789", "Masculino", 32, "Guayaquil", "0969704568", "secret",
                true);

        assertEquals(4L, client.getId());
        assertEquals("Luis Dager", client.getName());
        assertEquals("1123456789", client.getDni());
        assertEquals("Masculino", client.getGender());
        assertEquals(32, client.getAge());
        assertEquals("Guayaquil", client.getAddress());
        assertEquals("0969704568", client.getPhone());
        assertEquals("secret", client.getPassword());
        assertTrue(client.isActive());

        client.setActive(false);
        assertFalse(client.isActive());
    }

    @Test
    void clientCrudIntegration() throws Exception{
        String body = "{"
                + "\"dni\":\"1123456789\","
                + "\"name\":\"Luis Dager\","
                + "\"password\":\"secret\","
                + "\"gender\":\"Masculino\","
                + "\"age\":30,"
                + "\"address\":\"Guayaquil\","
                + "\"phone\":\"0969704568\","
                + "\"isActive\":true"
                + "}";

        String created = mockMvc.perform(post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Luis Dager"))
                .andExpect(jsonPath("$.dni").value("1123456789"))
                .andExpect(jsonPath("$.isActive").value(true))
                .andReturn()
                .getResponse()
                .getContentAsString();

                JsonNode payload = new ObjectMapper().readTree(created);
                long id = payload.get("id").asLong();

                mockMvc.perform(get("/api/clients/" + id))
                         .andExpect(status().isOk())
                         .andExpect(jsonPath("$.phone").value("0969704568"));

                mockMvc.perform(patch("/api/clients/" + id)
                          .contentType(MediaType.APPLICATION_JSON)
                          .content("{\"isActive\":false}"))
                          .andExpect(status().isOk())
                          .andExpect(jsonPath("$.isActive").value(false));

                mockMvc.perform(delete("/api/clients/" + id)).andExpect(status().isNoContent());

                mockMvc.perform(get("/api/clients/" + id)).andExpect(status().isNotFound());
    }
}
