package tn.iit.gestionstages.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.exception.ConflitException;
import tn.iit.gestionstages.exception.IntrouvableException;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.StageRepository;

@Service
@Validated
@Transactional(readOnly = true)
public class EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;

    public EntrepriseService(EntrepriseRepository entrepriseRepository, StageRepository stageRepository) {
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
    }

    public List<Entreprise> lister() {
        return entrepriseRepository.findAll(Sort.by("id"));
    }

    public Optional<Entreprise> trouver(Long id) {
        return entrepriseRepository.findById(id);
    }

    // Comme trouver(), mais l'absence est une erreur
    public Entreprise obtenir(Long id) {
        return trouver(id).orElseThrow(() -> new IntrouvableException("Entreprise introuvable"));
    }

    @Transactional
    public Entreprise creer(@Valid Entreprise entreprise) {
        entreprise.setId(null);   // l'id est toujours généré par la base
        return entrepriseRepository.save(entreprise);
    }

    @Transactional
    public Entreprise modifier(Long id, @Valid Entreprise donnees) {
        Entreprise entreprise = obtenir(id);
        entreprise.setNom(donnees.getNom());
        entreprise.setAdresse(donnees.getAdresse());
        entreprise.setSecteur(donnees.getSecteur());
        entreprise.setEmail(donnees.getEmail());
        return entreprise;
    }

    // Refusé tant que des stages en dépendent, pour ne pas perdre leur suivi
    @Transactional
    public void supprimer(Long id) {
        Entreprise entreprise = obtenir(id);
        if (stageRepository.existsByEntrepriseId(id)) {
            throw new ConflitException("Cette entreprise accueille un stage : supprimez d'abord le stage");
        }
        entrepriseRepository.delete(entreprise);
    }
}
