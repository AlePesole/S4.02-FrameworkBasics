package cat.itacademy.s04.t02.n01.fruit_api_h2.services;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.FruitRequestDTO;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.FruitResponseDTO;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exception.FruitNotFoundException;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import cat.itacademy.s04.t02.n01.fruit_api_h2.repository.FruitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FruitServiceImplTest {

    @Mock
    private FruitRepository fruitRepository;

    @InjectMocks
    private FruitServiceImpl fruitService;

    private Fruit fruit;
    private FruitRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        fruit = new Fruit("Apple", 10);
        fruit.setId(1L);
        requestDTO = new FruitRequestDTO("Apple", 10);
    }

    @Test
    @DisplayName("create() → returns saved fruit as ResponseDTO")
    void create_shouldReturnSavedFruitDTO() {
        when(fruitRepository.save(any(Fruit.class))).thenReturn(fruit);

        FruitResponseDTO result = fruitService.create(requestDTO);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Apple");
        assertThat(result.weightInKilos()).isEqualTo(10);
        verify(fruitRepository, times(1)).save(any(Fruit.class));
    }

    @Test
    @DisplayName("findById() with existing id → returns fruit DTO")
    void findById_existingId_shouldReturnFruitDTO() {
        when(fruitRepository.findById(1L)).thenReturn(Optional.of(fruit));

        FruitResponseDTO result = fruitService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Apple");
        verify(fruitRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("findById() with unknown id → throws FruitNotFoundException")
    void findById_unknownId_shouldThrowNotFoundException() {
        when(fruitRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fruitService.findById(99L))
                .isInstanceOf(FruitNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("findAll() → returns list of all fruit DTOs")
    void findAll_shouldReturnListOfFruits() {
        Fruit banana = new Fruit("Banana", 5);
        banana.setId(2L);
        when(fruitRepository.findAll()).thenReturn(List.of(fruit, banana));

        List<FruitResponseDTO> result = fruitService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(FruitResponseDTO::name)
                .containsExactly("Apple", "Banana");
        verify(fruitRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("findAll() with empty DB → returns empty list")
    void findAll_emptyDatabase_shouldReturnEmptyList() {
        when(fruitRepository.findAll()).thenReturn(List.of());

        List<FruitResponseDTO> result = fruitService.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("update() with existing id → returns updated fruit DTO")
    void update_existingId_shouldReturnUpdatedFruitDTO() {
        FruitRequestDTO updateRequest = new FruitRequestDTO("Green Apple", 8);
        Fruit updatedFruit = new Fruit("Green Apple", 8);
        updatedFruit.setId(1L);

        when(fruitRepository.findById(1L)).thenReturn(Optional.of(fruit));
        when(fruitRepository.save(any(Fruit.class))).thenReturn(updatedFruit);

        FruitResponseDTO result = fruitService.update(1L, updateRequest);

        assertThat(result.name()).isEqualTo("Green Apple");
        assertThat(result.weightInKilos()).isEqualTo(8);
        verify(fruitRepository, times(1)).findById(1L);
        verify(fruitRepository, times(1)).save(any(Fruit.class));
    }

    @Test
    @DisplayName("update() with unknown id → throws FruitNotFoundException")
    void update_unknownId_shouldThrowNotFoundException() {
        when(fruitRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fruitService.update(99L, requestDTO))
                .isInstanceOf(FruitNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("delete() with existing id → calls deleteById once")
    void delete_existingId_shouldDeleteFruit() {
        when(fruitRepository.existsById(1L)).thenReturn(true);

        fruitService.delete(1L);

        verify(fruitRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("delete() with unknown id → throws FruitNotFoundException")
    void delete_unknownId_shouldThrowNotFoundException() {
        when(fruitRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> fruitService.delete(99L))
                .isInstanceOf(FruitNotFoundException.class)
                .hasMessageContaining("99");

        verify(fruitRepository, never()).deleteById(any());
    }
}