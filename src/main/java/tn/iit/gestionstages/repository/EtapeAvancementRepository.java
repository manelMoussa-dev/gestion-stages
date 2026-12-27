package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.entity.EtapeAvancement;

public interface EtapeAvancementRepository extends JpaRepository<EtapeAvancement, Long> {

    List<EtapeAvancement> findByStageIdOrderById(Long stageId);

    Optional<EtapeAvancement> findByIdAndStageId(Long id, Long stageId);
}
