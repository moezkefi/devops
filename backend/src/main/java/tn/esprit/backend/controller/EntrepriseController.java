package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

@RestController
@RequestMapping("/entreprise")
@AllArgsConstructor
public class EntrepriseController {

    IEntrepriseService entrepriseService;

    @PostMapping("/add")
    public Entreprise addEntreprise(@RequestBody EntrepriseRequest request) {
        return entrepriseService.addEntreprise(request.toEntity());
    }

    @PutMapping("/update")
    public Entreprise updateEntreprise(@RequestBody EntrepriseRequest request) {
        return entrepriseService.updateEntreprise(request.toEntity());
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEntreprise(@PathVariable Long id) {
        entrepriseService.deleteEntreprise(id);
    }

    @GetMapping("/get/{id}")
    public Entreprise getEntrepriseById(@PathVariable Long id) {
        return entrepriseService.getEntrepriseById(id);
    }

    @GetMapping("/all")
    public List<Entreprise> getAllEntreprises() {
        return entrepriseService.getAllEntreprises();
    }

    public record EntrepriseRequest(Long id, String nom, String adresse) {
        Entreprise toEntity() {
            Entreprise entity = new Entreprise();
            entity.setId(id);
            entity.setNom(nom);
            entity.setAdresse(adresse);
            return entity;
        }
    }
}
