package cat.itacademy.s04.t02.n01.fruit_api_h2.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record FruitRequestDTO(
        @NotBlank(message = "Fruit name must not be blank")
        String name,

        @Positive(message = "Weight in kilos must be a positive number")
        int weightInKilos
) {}