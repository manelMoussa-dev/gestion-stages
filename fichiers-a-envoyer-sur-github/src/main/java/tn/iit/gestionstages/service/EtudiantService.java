package tn.iit.gestionstages.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.exception.ConflitException;
import tn.iit.gestionstages.exception.IntrouvableException;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;

@Service
@Validated
@Transactional(readOnly = true)
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final StageRepository stageRepository;

    public EtudiantService(EtudiantRepository etudiantRepository, StageRepository stageRepository) {
        this.etudiantRepository = etudiantRepository;
        this.stageRepository = stageRepository;
    }

    public List<Etudiant> lister() {
        return etudiantRepository.findAll(Sort.by("id"));
    }

    public Optional<Etudiant> trouver(Long id) {
        return etudiantRepository.findById(id);
    }

    // Comme trouver(), mais l'absence est une erreur
    public Etudiant obtenir(Long id) {
        return trouver(id).orElseThrow(() -> new IntrouvableException("Étudiant introuvable"));
    }

    @Transactional
    public Etudiant creer(@Valid Etudiant etudiant) {
        etudiant.setId(null);   // l'id est toujours généré par la base
        return etudiantRepository.save(etudiant);
    }

    @Transactional
    public Etudiant modifier(Long id, @Valid Etudiant donnees) {
        Etudiant etudiant = obtenir(id);
        etudiant.setNom(donnees.getNom());
        etudiant.setPrenom(donnees.getPrenom());
        etudiant.setEmail(donnees.getEmail());
        etudiant.setClasse(donnees.getClasse());
        return etudiant;
    }

    // Refusé tant que des stages en dépendent, pour ne pas perdre leur suivi
    @Transactional
    public void supprimer(Long id) {
        Etudiant etudiant = obtenir(id);
        if (stageRepository.existsByEtudiantId(id)) {
            throw new ConflitException("Cet étudiant a un stage : supprimez d'abord le stage");
        }
        etudiantRepository.delete(etudiant);
    }
}
