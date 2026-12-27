package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import tn.iit.gestionstages.entity.Stage;

// @EntityGraph charge l'étudiant, l'entreprise et l'enseignant dans la même requête :
// les pages et l'API affichent toujours leurs noms (évite le problème N+1)
public interface StageRepository extends JpaRepository<Stage, Long> {

    @Override
    @EntityGraph(attributePaths = {"etudiant", "entreprise", "enseignant"})
    List<Stage> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = {"etudiant", "entreprise", "enseignant"})
    Optional<Stage> findById(Long id);

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "enseignant"})
    List<Stage> findByEtudiantIdOrderById(Long etudiantId);

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "enseignant"})
    List<Stage> findByEnseignantIdOrderById(Long enseignantId);

    @EntityGraph(attributePaths = {"etudiant", "entreprise", "enseignant"})
    Optional<Stage> findByIdAndEnseignantId(Long id, Long enseignantId);

    boolean existsByEtudiantId(Long etudiantId);

    boolean existsByEntrepriseId(Long entrepriseId);

    // Les stages de cet enseignant redeviennent "Non affecté"
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Stage s set s.enseignant = null where s.enseignant.id = :enseignantId")
    int retirerEnseignant(Long enseignantId);
}
