package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/projet-detaille")
@AllArgsConstructor
public class ProjetDetailleController {

    IProjetDetailleService projetDetailleService;

    @PostMapping("/add")
    public ProjetDetaille addProjetDetaille(@RequestBody ProjetDetailleRequest request) {
        return projetDetailleService.addProjetDetaille(request.toEntity());
    }

    @PutMapping("/update")
    public ProjetDetaille updateProjetDetaille(@RequestBody ProjetDetailleRequest request) {
        return projetDetailleService.updateProjetDetaille(request.toEntity());
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjetDetaille(@PathVariable Long id) {
        projetDetailleService.deleteProjetDetaille(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDetaille getProjetDetailleById(@PathVariable Long id) {
        return projetDetailleService.getProjetDetailleById(id);
    }

    @GetMapping("/all")
    public List<ProjetDetaille> getAllProjetsDetailles() {
        return projetDetailleService.getAllProjetsDetailles();
    }

    @GetMapping("/by-projet/{projetId}")
    public List<ProjetDetaille> getProjetDetaillesByProjet(@PathVariable Long projetId) {
        return projetDetailleService.getProjetDetaillesByProjet(projetId);
    }

    @PutMapping("/assign-projet/{projetDetailleId}/{projetId}")
    public ProjetDetaille assignProjetDetailleToProjet(@PathVariable Long projetDetailleId, @PathVariable Long projetId) {
        return projetDetailleService.assignProjetDetailleToProjet(projetDetailleId, projetId);
    }

    public record ProjetDetailleRequest(Long id, String description, String technologie,
                                  Double coutProvisoire, LocalDate dateDebut, ProjetReference projet) {
        ProjetDetaille toEntity() {
            ProjetDetaille entity = new ProjetDetaille();
            entity.setId(id);
            entity.setDescription(description);
            entity.setTechnologie(technologie);
            entity.setCoutProvisoire(coutProvisoire);
            entity.setDateDebut(dateDebut);
            if (projet != null && projet.id() != null) {
                Projet reference = new Projet();
                reference.setId(projet.id());
                entity.setProjet(reference);
            }
            return entity;
        }
    }

    public record ProjetReference(Long id) {}
}
