package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.entity.Entreprise;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {
}
