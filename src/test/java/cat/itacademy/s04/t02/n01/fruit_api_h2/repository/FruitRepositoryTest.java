package cat.itacademy.s04.t02.n01.fruit_api_h2.repository;

import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class FruitRepositoryTest {

    @Autowired
    private FruitRepository fruitRepository;

    @Test
    @DisplayName("save() → persists fruit and generates id")
    void saveFruitTest() {
        Fruit fruit = new Fruit("Apple", 10);

        Fruit saved = fruitRepository.save(fruit);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Apple");
        assertThat(saved.getWeightInKilos()).isEqualTo(10);
    }

    @Test
    @DisplayName("findById() with existing id → returns fruit")
    void findByIdExists() {
        Fruit saved = fruitRepository.save(new Fruit("Apple", 10));

        Optional<Fruit> result = fruitRepository.findById(saved.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Apple");
        assertThat(result.get().getWeightInKilos()).isEqualTo(10);
    }

    @Test
    @DisplayName("findById() with unknown id → returns empty")
    void findByIdNotExists() {
        Optional<Fruit> result = fruitRepository.findById(999L);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findAll() → returns all persisted fruits")
    void findAllTest() {
        fruitRepository.save(new Fruit("Apple", 10));
        fruitRepository.save(new Fruit("Banana", 15));

        List<Fruit> result = fruitRepository.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Fruit::getName).containsExactly("Apple", "Banana");
        assertThat(result).extracting(Fruit::getWeightInKilos).containsExactly(10, 15);
    }

    @Test
    @DisplayName("save() with existing id → updates fruit")
    void saveUpdateFruit() {
        Fruit saved = fruitRepository.save(new Fruit("Apple", 10));

        saved.setName("Banana");
        saved.setWeightInKilos(15);
        Fruit result = fruitRepository.save(saved);

        assertThat(result.getId()).isEqualTo(saved.getId());
        assertThat(result.getName()).isEqualTo("Banana");
        assertThat(result.getWeightInKilos()).isEqualTo(15);
    }

    @Test
    @DisplayName("deleteById() → removes fruit from DB")
    void deleteByIdTest() {
        Fruit saved = fruitRepository.save(new Fruit("Apple", 10));

        fruitRepository.deleteById(saved.getId());

        assertThat(fruitRepository.findById(saved.getId())).isEmpty();
    }
}