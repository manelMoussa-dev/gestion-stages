package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.entity.Reunion;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {

    List<Reunion> findByStageIdOrderById(Long stageId);

    Optional<Reunion> findByIdAndStageId(Long id, Long stageId);
}
