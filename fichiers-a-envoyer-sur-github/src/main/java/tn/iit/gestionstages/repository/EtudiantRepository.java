package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.entity.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
}
