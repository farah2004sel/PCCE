package com.mc.icmc.service.impl;

import com.mc.icmc.domain.Demande;
import com.mc.icmc.repository.IDemandeRepository;
import com.mc.icmc.service.IDemandeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DemandeServiceImpl implements IDemandeService {

    private final IDemandeRepository demandeRepository;

    public DemandeServiceImpl(IDemandeRepository demandeRepository) {
        this.demandeRepository = demandeRepository;
    }

    @Override
    public Demande save(Demande demande) {
        return demandeRepository.save(demande);
    }

    @Override
    public List<Demande> findAll() {
        return demandeRepository.findAll();
    }

    @Override
    public List<Demande> findByUserId(Long userId) {
        return demandeRepository.findByUser_Id(userId);
    }

    @Override
    public Demande findById(Long id) {
        return demandeRepository.findById(id).orElse(null);
    }

    @Override
    public void deleteById(Long id) {
        demandeRepository.deleteById(id);
    }
}
