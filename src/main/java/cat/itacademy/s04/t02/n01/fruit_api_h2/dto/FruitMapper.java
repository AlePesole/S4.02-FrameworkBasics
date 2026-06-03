package cat.itacademy.s04.t02.n01.fruit_api_h2.dto;

import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;

public class FruitMapper {
    public static FruitResponseDTO toDTO(Fruit fruit) {
        return new FruitResponseDTO(fruit.getId(), fruit.getName(), fruit.getWeightInKilos());
    }

    public static Fruit toEntity(FruitRequestDTO dto) {
        return new Fruit(dto.name(), dto.weightInKilos());
    }
}
