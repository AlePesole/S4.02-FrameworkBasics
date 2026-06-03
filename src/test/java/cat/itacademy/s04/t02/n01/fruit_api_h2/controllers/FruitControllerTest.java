package cat.itacademy.s04.t02.n01.fruit_api_h2.controllers;

import static org.junit.jupiter.api.Assertions.*;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.FruitRequestDTO;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.FruitResponseDTO;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exception.FruitNotFoundException;
import cat.itacademy.s04.t02.n01.fruit_api_h2.services.FruitService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FruitController.class)
class FruitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FruitService fruitService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /fruits with valid data → 201 Created")
    void createFruit_validRequest_shouldReturn201() throws Exception {
        FruitRequestDTO request = new FruitRequestDTO("Apple", 10);
        FruitResponseDTO response = new FruitResponseDTO(1L, "Apple", 10);

        when(fruitService.create(any(FruitRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Apple"))
                .andExpect(jsonPath("$.weightInKilos").value(10));
    }

    @Test
    @DisplayName("POST /fruits with blank name → 400 Bad Request")
    void createFruit_blankName_shouldReturn400() throws Exception {
        FruitRequestDTO request = new FruitRequestDTO("", 10);

        mockMvc.perform(post("/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /fruits with weight = 0 → 400 Bad Request")
    void createFruit_zeroWeight_shouldReturn400() throws Exception {
        FruitRequestDTO request = new FruitRequestDTO("Apple", 0);

        mockMvc.perform(post("/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /fruits with negative weight → 400 Bad Request")
    void createFruit_negativeWeight_shouldReturn400() throws Exception {
        FruitRequestDTO request = new FruitRequestDTO("Apple", -5);

        mockMvc.perform(post("/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /fruits → 200 OK with list of fruits")
    void findAllFruits_shouldReturn200WithList() throws Exception {
        List<FruitResponseDTO> fruits = List.of(
                new FruitResponseDTO(1L, "Apple", 10),
                new FruitResponseDTO(2L, "Banana", 5)
        );
        when(fruitService.findAll()).thenReturn(fruits);

        mockMvc.perform(get("/fruits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Apple"))
                .andExpect(jsonPath("$[1].name").value("Banana"));
    }

    @Test
    @DisplayName("GET /fruits with empty DB → 200 OK with empty array")
    void findAllFruits_emptyDatabase_shouldReturn200WithEmptyArray() throws Exception {
        when(fruitService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/fruits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("GET /fruits/{id} with existing id → 200 OK")
    void findFruitById_existingId_shouldReturn200() throws Exception {
        FruitResponseDTO response = new FruitResponseDTO(1L, "Apple", 10);
        when(fruitService.findById(1L)).thenReturn(response);

        mockMvc.perform(get("/fruits/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Apple"));
    }

    @Test
    @DisplayName("GET /fruits/{id} with unknown id → 404 Not Found")
    void findFruitById_unknownId_shouldReturn404() throws Exception {
        when(fruitService.findById(99L)).thenThrow(new FruitNotFoundException(99L));

        mockMvc.perform(get("/fruits/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Fruit with id 99 not found"));
    }

    @Test
    @DisplayName("PUT /fruits/{id} with valid data → 200 OK")
    void updateFruit_validRequest_shouldReturn200() throws Exception {
        FruitRequestDTO request = new FruitRequestDTO("Green Apple", 8);
        FruitResponseDTO response = new FruitResponseDTO(1L, "Green Apple", 8);

        when(fruitService.update(eq(1L), any(FruitRequestDTO.class))).thenReturn(response);

        mockMvc.perform(put("/fruits/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Green Apple"))
                .andExpect(jsonPath("$.weightInKilos").value(8));
    }

    @Test
    @DisplayName("PUT /fruits/{id} with unknown id → 404 Not Found")
    void updateFruit_unknownId_shouldReturn404() throws Exception {
        FruitRequestDTO request = new FruitRequestDTO("Apple", 10);
        when(fruitService.update(eq(99L), any(FruitRequestDTO.class)))
                .thenThrow(new FruitNotFoundException(99L));

        mockMvc.perform(put("/fruits/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /fruits/{id} with invalid data → 400 Bad Request")
    void updateFruit_invalidData_shouldReturn400() throws Exception {
        FruitRequestDTO request = new FruitRequestDTO("", 0);

        mockMvc.perform(put("/fruits/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("DELETE /fruits/{id} with existing id → 204 No Content")
    void deleteFruit_existingId_shouldReturn204() throws Exception {
        doNothing().when(fruitService).delete(1L);

        mockMvc.perform(delete("/fruits/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /fruits/{id} with unknown id → 404 Not Found")
    void deleteFruit_unknownId_shouldReturn404() throws Exception {
        doThrow(new FruitNotFoundException(99L)).when(fruitService).delete(99L);

        mockMvc.perform(delete("/fruits/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Fruit with id 99 not found"));
    }
}
