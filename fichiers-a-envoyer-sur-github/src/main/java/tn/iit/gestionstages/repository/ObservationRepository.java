package tn.iit.gestionstages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.entity.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

    List<Observation> findByStageIdOrderById(Long stageId);
}
