package cat.itacademy.s04.t02.n01.fruit_api_h2.services;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.FruitRequestDTO;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.FruitResponseDTO;

import java.util.List;

public interface FruitService {

    FruitResponseDTO create(FruitRequestDTO request);

    FruitResponseDTO findById(Long id);

    List<FruitResponseDTO> findAll();

    FruitResponseDTO update(Long id, FruitRequestDTO request);

    void delete(Long id);
}