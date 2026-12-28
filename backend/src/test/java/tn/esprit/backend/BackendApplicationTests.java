package tn.esprit.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.ProjetRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:devops;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Transactional
class BackendApplicationTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    EntrepriseRepository entreprises;

    @Autowired
    ProjetRepository projets;

    @Test
    void contextLoads() {
    }

    @Test
    void createAndUpdateEntreprise() throws Exception {
        mvc.perform(post("/entreprise/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"DevOps\",\"adresse\":\"Tunis\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adresse").value("Tunis"));

        long id = entreprises.findAll().get(0).getId();
        mvc.perform(put("/entreprise/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":%d,\"nom\":\"DevOps\",\"adresse\":\"Ariana\"}".formatted(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adresse").value("Ariana"));
    }

    @Test
    void createAndUpdateProjet() throws Exception {
        mvc.perform(post("/projet/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sujet\":\"CI\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("CI"));

        long id = projets.findAll().get(0).getId();
        mvc.perform(put("/projet/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":%d,\"sujet\":\"CI/CD\"}".formatted(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("CI/CD"));
    }

    @Test
    void createEquipeWithEntrepriseReference() throws Exception {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom("DevOps");
        long id = entreprises.save(entreprise).getId();

        mvc.perform(post("/equipe/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Platform","specialite":"CI/CD","entreprise":{"id":%d}}
                                """.formatted(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Platform"));

        mvc.perform(get("/equipe/by-entreprise/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Platform"));
    }

    @Test
    void createProjetDetailleWithProjetReference() throws Exception {
        Projet projet = new Projet();
        projet.setSujet("CI");
        long id = projets.save(projet).getId();

        mvc.perform(post("/projet-detaille/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Pipeline","technologie":"Jenkins","coutProvisoire":5.0,
                                 "dateDebut":"2026-12-28","projet":{"id":%d}}
                                """.formatted(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dateDebut").value("2026-12-28"));

        mvc.perform(get("/projet-detaille/by-projet/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].description").value("Pipeline"));
    }
}
