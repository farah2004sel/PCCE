package com.mc.icmc.controller;

import com.mc.icmc.domain.Commercant;
import com.mc.icmc.domain.Users;
import com.mc.icmc.dto.response.CommercantResponse;
import com.mc.icmc.repository.IUserRepository;
import com.mc.icmc.service.ICommercantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@RestController
@RequestMapping("/api/v1/commercants")
@Slf4j
public class CommercantController {

    private final ICommercantService commercantService;
    private final IUserRepository userRepository;

    public CommercantController(ICommercantService commercantService, IUserRepository userRepository) {
        this.commercantService = commercantService;
        this.userRepository = userRepository;
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<CommercantResponse> getProfile(@PathVariable("userId") Long userId) {
        try {
            Commercant c = commercantService.findByUserId(userId);
            if (c == null) {
                // Fallback: Récupérer les infos de base de l'utilisateur
                Users user = userRepository.findById(userId).orElse(null);
                if (user == null) {
                    return ResponseEntity.notFound().build();
                }
                
                Long nationaliteId = null;
                if (user.getNationalite() != null) {
                    nationaliteId = user.getNationalite().getId();
                }

                String fullName = (user.getUserFirstName() != null ? user.getUserFirstName() : "") + 
                                 " " + 
                                 (user.getUserLastName() != null ? user.getUserLastName() : "");

                CommercantResponse fallback = new CommercantResponse(
                        null,
                        null,
                        "physique",
                        user.getId(),
                        nationaliteId,
                        null,
                        null,
                        null,
                        null,
                        null,
                        fullName.trim(),
                        null
                );
                return ResponseEntity.ok(fallback);
            }
            Long natId = c.getNationaliteId();
            if (natId == null && c.getUser() != null && c.getUser().getNationalite() != null) {
                natId = c.getUser().getNationalite().getId();
            }

            CommercantResponse response = new CommercantResponse(
                    c.getId(),
                    c.getSociete(),
                    c.getTypePersonne(),
                    c.getUser() != null ? c.getUser().getId() : null,
                    natId,
                    c.getBirthDate(),
                    c.getBirthPlace(),
                    c.getResidenceDate(),
                    c.getAddress(),
                    c.getLegalForm(),
                    c.getRepName(),
                    c.getRepNationality()
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error in getProfile for userId {}: {}", userId, e.getMessage(), e);
            throw e;
        }
    }

     @PutMapping("/profile/{userId}")
    public ResponseEntity<CommercantResponse> updateProfile(
            @PathVariable("userId") Long userId,
            @RequestBody Commercant commercant) {

        Commercant updated = commercantService.updateProfile(userId, commercant);
        CommercantResponse response = new CommercantResponse(
                updated.getId(),
                updated.getSociete(),
                updated.getTypePersonne(),
                updated.getUser() != null ? updated.getUser().getId() : null,
                updated.getNationaliteId(),
                updated.getBirthDate(),
                updated.getBirthPlace(),
                updated.getResidenceDate(),
                updated.getAddress(),
                updated.getLegalForm(),
                updated.getRepName(),
                updated.getRepNationality()
        );
        return ResponseEntity.ok(response);
    }

     @PostMapping("/create-profile/{userId}")
    public ResponseEntity<CommercantResponse> createProfile(
            @PathVariable("userId") Long userId,
            @RequestBody Commercant commercant) {

         Commercant existing = commercantService.findByUserId(userId);
        if (existing != null) {
            return ResponseEntity.badRequest().body(null);
        }

         commercant.setUser(userRepository.findById(userId).orElse(null));

        Commercant saved = commercantService.save(commercant);
        CommercantResponse response = new CommercantResponse(
                saved.getId(),
                saved.getSociete(),
                saved.getTypePersonne(),
                saved.getUser() != null ? saved.getUser().getId() : null,
                saved.getNationaliteId(),
                saved.getBirthDate(),
                saved.getBirthPlace(),
                saved.getResidenceDate(),
                saved.getAddress(),
                saved.getLegalForm(),
                saved.getRepName(),
                saved.getRepNationality()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/profile/{userId}/documents", consumes = {"multipart/form-data"})
    public ResponseEntity<String> uploadDocuments(
            @PathVariable("userId") Long userId,
            @RequestParam(value = "carteSejour", required = false) MultipartFile carteSejour,
            @RequestParam(value = "casierJudiciaire", required = false) MultipartFile casierJudiciaire,
            @RequestParam(value = "passeport", required = false) MultipartFile passeport,
            @RequestParam(value = "casierRepresentant", required = false) MultipartFile casierRepresentant,
            @RequestParam(value = "passeportsAssocies", required = false) MultipartFile passeportsAssocies,
            @RequestParam(value = "infosResponsable", required = false) MultipartFile infosResponsable) {

        Commercant c = commercantService.findByUserId(userId);
        if (c == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            Path uploadPath = Paths.get("uploads/profiles/" + userId);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            if (carteSejour != null && !carteSejour.isEmpty()) {
                String fileName = "carte_sejour_" + carteSejour.getOriginalFilename();
                Files.copy(carteSejour.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                c.setDocumentCarteSejour(fileName);
            }
            if (casierJudiciaire != null && !casierJudiciaire.isEmpty()) {
                String fileName = "casier_judiciaire_" + casierJudiciaire.getOriginalFilename();
                Files.copy(casierJudiciaire.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                c.setDocumentCasierJudiciaire(fileName);
            }
            if (passeport != null && !passeport.isEmpty()) {
                String fileName = "passeport_" + passeport.getOriginalFilename();
                Files.copy(passeport.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                c.setDocumentPasseport(fileName);
            }
            if (casierRepresentant != null && !casierRepresentant.isEmpty()) {
                String fileName = "casier_representant_" + casierRepresentant.getOriginalFilename();
                Files.copy(casierRepresentant.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                c.setDocumentCasierRepresentant(fileName);
            }
            if (passeportsAssocies != null && !passeportsAssocies.isEmpty()) {
                String fileName = "passeports_associes_" + passeportsAssocies.getOriginalFilename();
                Files.copy(passeportsAssocies.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                c.setDocumentPasseportsAssocies(fileName);
            }
            if (infosResponsable != null && !infosResponsable.isEmpty()) {
                String fileName = "infos_responsable_" + infosResponsable.getOriginalFilename();
                Files.copy(infosResponsable.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                c.setDocumentInfosResponsable(fileName);
            }

            commercantService.save(c);
            return ResponseEntity.ok("Documents uploaded successfully");

        } catch (Exception e) {
            log.error("Error uploading documents for user " + userId, e);
            return ResponseEntity.internalServerError().body("Failed to upload documents");
        }
    }

     @GetMapping("/")
    public List<CommercantResponse> getAllCommercants() {
        return commercantService.findAllResponse();
    }
}