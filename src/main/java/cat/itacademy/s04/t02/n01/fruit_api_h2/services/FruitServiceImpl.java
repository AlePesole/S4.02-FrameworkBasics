package cat.itacademy.s04.t02.n01.fruit_api_h2.services;

import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.FruitMapper;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.FruitRequestDTO;
import cat.itacademy.s04.t02.n01.fruit_api_h2.dto.FruitResponseDTO;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exception.FruitNotFoundException;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import cat.itacademy.s04.t02.n01.fruit_api_h2.repository.FruitRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FruitServiceImpl implements FruitService {

    private final FruitRepository fruitRepository;

    public FruitServiceImpl(FruitRepository fruitRepository) {
        this.fruitRepository = fruitRepository;
    }

    @Override
    public FruitResponseDTO create(FruitRequestDTO request) {
        return FruitMapper.toDTO(fruitRepository.save(FruitMapper.toEntity(request)));
    }

    @Override
    public FruitResponseDTO findById(Long id) {
        Fruit fruit = fruitRepository.findById(id)
                .orElseThrow(() -> new FruitNotFoundException(id));
        return FruitMapper.toDTO(fruit);
    }

    @Override
    public List<FruitResponseDTO> findAll() {
        return fruitRepository.findAll()
                .stream()
                .map(FruitMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public FruitResponseDTO update(Long id, FruitRequestDTO request) {
        Fruit fruit = fruitRepository.findById(id)
                .orElseThrow(() -> new FruitNotFoundException(id));
        fruit.setName(request.name());
        fruit.setWeightInKilos(request.weightInKilos());

        return FruitMapper.toDTO(fruitRepository.save(fruit));
    }

    @Override
    public void delete(Long id) {
        if (!fruitRepository.existsById(id)) {
            throw new FruitNotFoundException(id);
        }
        fruitRepository.deleteById(id);
    }
}