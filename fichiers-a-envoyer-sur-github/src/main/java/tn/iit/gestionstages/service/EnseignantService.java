package tn.iit.gestionstages.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.exception.IntrouvableException;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.StageRepository;

@Service
@Validated
@Transactional(readOnly = true)
public class EnseignantService {

    private final EnseignantRepository enseignantRepository;
    private final StageRepository stageRepository;

    public EnseignantService(EnseignantRepository enseignantRepository, StageRepository stageRepository) {
        this.enseignantRepository = enseignantRepository;
        this.stageRepository = stageRepository;
    }

    public List<Enseignant> lister() {
        return enseignantRepository.findAll(Sort.by("id"));
    }

    public Optional<Enseignant> trouver(Long id) {
        return enseignantRepository.findById(id);
    }

    // Comme trouver(), mais l'absence est une erreur
    public Enseignant obtenir(Long id) {
        return trouver(id).orElseThrow(() -> new IntrouvableException("Enseignant introuvable"));
    }

    @Transactional
    public Enseignant creer(@Valid Enseignant enseignant) {
        enseignant.setId(null);   // l'id est toujours généré par la base
        return enseignantRepository.save(enseignant);
    }

    @Transactional
    public Enseignant modifier(Long id, @Valid Enseignant donnees) {
        Enseignant enseignant = obtenir(id);
        enseignant.setNom(donnees.getNom());
        enseignant.setPrenom(donnees.getPrenom());
        enseignant.setEmail(donnees.getEmail());
        enseignant.setSpecialite(donnees.getSpecialite());
        return enseignant;
    }

    // L'encadrant est facultatif : ses stages sont conservés et redeviennent "Non affecté"
    @Transactional
    public void supprimer(Long id) {
        obtenir(id);
        stageRepository.retirerEnseignant(id);
        enseignantRepository.deleteById(id);
    }
}
