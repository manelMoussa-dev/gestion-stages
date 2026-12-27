package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.entity.Livrable;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {

    List<Livrable> findByStageIdOrderById(Long stageId);

    Optional<Livrable> findByIdAndStageId(Long id, Long stageId);
}
