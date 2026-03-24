package com.mc.icmc.controller;

import com.mc.icmc.domain.Demande;
import com.mc.icmc.domain.Users;
import com.mc.icmc.repository.IUserRepository;
import com.mc.icmc.service.IDemandeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.ArrayList;
import com.mc.icmc.dto.response.DemandeResponse;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/requests")
public class DemandeController {

    private final IDemandeService demandeService;
    private final IUserRepository userRepository;
    private final String uploadDir = System.getProperty("user.dir") + "/uploads/demandes/";

    public DemandeController(IDemandeService demandeService, IUserRepository userRepository) {
        this.demandeService = demandeService;
        this.userRepository = userRepository;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DemandeResponse>> getRequestsByUser(@PathVariable("userId") Long userId) {
        List<Demande> demandes = demandeService.findByUserId(userId);
        List<DemandeResponse> response = demandes.stream()
                .map(d -> new DemandeResponse(
                        d.getId(),
                        d.getReference(),
                        d.getType(),
                        d.getStatus(),
                        d.getDateAdded(),
                        d.getCardType(),
                        d.getDocumentPaths()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/create/{userId}", consumes = {"multipart/form-data"})
    public ResponseEntity<DemandeResponse> createRequest(
            @PathVariable("userId") Long userId,
            @RequestParam("category") String category,
            @RequestParam(value = "cardType", required = false) String cardType,
            @RequestParam(value = "files", required = false) List<MultipartFile> files) {
        
        Users user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        Demande demande = new Demande();
        demande.setUser(user);
        demande.setType(category);
        demande.setCardType(cardType);
        demande.setStatus("En attente");
        demande.setDateAdded(LocalDateTime.now());
        
        // Handle files
        if (files != null && !files.isEmpty()) {
            List<String> paths = new ArrayList<>();
            try {
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                
                for (MultipartFile file : files) {
                    if (!file.isEmpty()) {
                        String filename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
                        Path filePath = uploadPath.resolve(filename);
                        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                        paths.add(filePath.toString());
                    }
                }
                demande.setDocumentPaths(String.join(";", paths));
            } catch (IOException e) {
                e.printStackTrace();
                return ResponseEntity.status(500).build();
            }
        }

        // Simple reference generation
        demande.setReference("REQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        Demande saved = demandeService.save(demande);
        DemandeResponse response = new DemandeResponse(
                saved.getId(),
                saved.getReference(),
                saved.getType(),
                saved.getStatus(),
                saved.getDateAdded(),
                saved.getCardType(),
                saved.getDocumentPaths()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/")
    public List<DemandeResponse> getAllRequests() {
        return demandeService.findAll().stream()
                .map(d -> new DemandeResponse(
                        d.getId(),
                        d.getReference(),
                        d.getType(),
                        d.getStatus(),
                        d.getDateAdded(),
                        d.getCardType(),
                        d.getDocumentPaths()
                ))
                .collect(Collectors.toList());
    }
}
