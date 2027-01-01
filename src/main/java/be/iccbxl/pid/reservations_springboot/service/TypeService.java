package be.iccbxl.pid.reservations_springboot.service;

import be.iccbxl.pid.reservations_springboot.model.Type;
import be.iccbxl.pid.reservations_springboot.repository.TypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TypeService {

    private final TypeRepository typeRepository;

    // Récupérer tous les types d'artistes
    public List<Type> getAllTypes() {
        return typeRepository.findAll();
    }

    // Récupérer un type d'artiste par son ID
    public Optional<Type> getType(Long id) {
        return typeRepository.findById(id);
    }

    // Ajouter un nouveau type d'artiste
    public void addType(Type type) {
        typeRepository.save(type);
    }

    // Mettre à jour un type d'artiste existant
    public void updateType(Type type) {
        typeRepository.save(type);
    }

    // Supprimer un type d'artiste par son ID
    public void deleteType(Long id) {
        typeRepository.deleteById(id);
    }
}
