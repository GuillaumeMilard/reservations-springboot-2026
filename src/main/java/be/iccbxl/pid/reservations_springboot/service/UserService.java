package be.iccbxl.pid.reservations_springboot.service;

import be.iccbxl.pid.reservations_springboot.dto.UserProfileDto;
import be.iccbxl.pid.reservations_springboot.dto.UserRegistrationDto;
import be.iccbxl.pid.reservations_springboot.model.User;
import be.iccbxl.pid.reservations_springboot.model.UserRole;
import be.iccbxl.pid.reservations_springboot.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Récupérer tous les utilisateurs
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Récupérer un utilisateur par son identifiant
    public User getUser(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    // Rechercher un utilisateur par son adresse e-mail
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    // Récupérer un utilisateur par son login
    public Optional<User> getUserByLogin(String login) {
        return userRepository.findByLogin(login);
    }

    // Vérifier si un login et une adresse e-mail sont disponibles
    public boolean isLoginAndEmailAvailable(String login, String email) {
        return !userRepository.existsByLogin(login)
                && !userRepository.existsByEmail(email);
    }



    @Transactional
    public void registerFromDto(UserRegistrationDto dto) {

        User user = new User();
        user.setLogin(dto.getLogin());
        user.setFirstname(dto.getFirstname());
        user.setLastname(dto.getLastname());
        user.setEmail(dto.getEmail());
        user.setLangue(dto.getLangue());

        // Hacher le mot de passe
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        // Attribuer le rôle par défaut
        user.setRole(UserRole.MEMBER);

        // Enregistrer l'utilisateur
        userRepository.save(user);
    }

    // Modification d'un utilisateur par un administrateur
    public void updateUser(Long id, User user) {
        userRepository.save(user);
    }

    // Modification de son propre profil
    @Transactional
    public void updateUserFromDto(String login, UserProfileDto dto) {

        // Récupérer l'utilisateur authentifié
        User user = getUserByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur introuvable."));

        // Déterminer si une modification sensible est demandée
        boolean emailChanged = !user.getEmail().equals(dto.getEmail());

        boolean passwordChanged = dto.getPassword() != null
                && !dto.getPassword().isBlank();

        // Vérifier le mot de passe actuel en cas de modification sensible
        if (emailChanged || passwordChanged) {

            if (dto.getCurrentPassword() == null
                    || dto.getCurrentPassword().isBlank()
                    || !passwordEncoder.matches(
                            dto.getCurrentPassword(), user.getPassword())) {

                throw new IllegalArgumentException(
                        "Mot de passe actuel requis ou incorrect.");
            }
        }

        // Vérifier l'unicité de l'adresse e-mail en excluant l'utilisateur actuel
        if (emailChanged && userRepository.existsByEmailAndIdNot(
                dto.getEmail(), user.getId())) {

            throw new IllegalArgumentException(
                    "Cette adresse e-mail est déjà utilisée.");
        }

        // Mettre à jour les informations personnelles
        user.setFirstname(dto.getFirstname());
        user.setLastname(dto.getLastname());
        user.setEmail(dto.getEmail());
        user.setLangue(dto.getLangue());

        // Hacher et enregistrer le nouveau mot de passe s'il est renseigné
        if (passwordChanged) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        // Enregistrer les modifications de l'utilisateur
        userRepository.save(user);
    }

    // Supprimer un utilisateur par son identifiant
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    // Supprimer le compte de l'utilisateur authentifié
    @Transactional
    public void deleteByLogin(String login) {

        // Récupérer l'utilisateur à supprimer
        User user = getUserByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur introuvable."));

        // Supprimer l'utilisateur
        userRepository.delete(user);
    }


}
