package be.iccbxl.pid.reservations_springboot.service;

import be.iccbxl.pid.reservations_springboot.model.Artist;
import be.iccbxl.pid.reservations_springboot.repository.ArtistRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArtistService {

    private final ArtistRepository artistRepository;

    // Injection de dépendance par constructeur
    public ArtistService(ArtistRepository artistRepository) {
        this.artistRepository = artistRepository;
    }

    // Récupérer tous les artistes
    public List<Artist> getAllArtists() {
        return artistRepository.findAll();
    }

    // Récupérer un artiste par son identifiant
    public Artist getArtist(Long id) {
        return artistRepository.findById(id).orElse(null);
    }

    // Ajouter un artiste
    public void addArtist(Artist artist) {
        artistRepository.save(artist);
    }

    // Modifier un artiste
    public void updateArtist(Long id, Artist artist) {
        artistRepository.save(artist);
    }

    // Supprimer un artiste
    public void deleteArtist(Long id) {
        artistRepository.deleteById(id);
    }



}
