package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.entity.Enseignant;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {
}
