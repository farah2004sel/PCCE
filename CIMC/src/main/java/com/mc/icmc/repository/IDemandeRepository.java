package com.mc.icmc.repository;

import com.mc.icmc.domain.Demande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IDemandeRepository extends JpaRepository<Demande, Long> {
    List<Demande> findByUser_Id(Long userId);
}
