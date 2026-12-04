package fr.epsi.donjonmarchand.web.api;

import fr.epsi.donjonmarchand.domain.Statut;
import fr.epsi.donjonmarchand.service.CommandeServiceInterface;
import fr.epsi.donjonmarchand.service.LigneCommandeServiceInterface;
import fr.epsi.donjonmarchand.service.ObjetServiceInterface;
import fr.epsi.donjonmarchand.service.dto.CommandeDto;
import fr.epsi.donjonmarchand.service.dto.LigneCommandeDto;
import fr.epsi.donjonmarchand.service.dto.ObjetDto;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.anEmptyMap;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {ObjetController.class, CommandeController.class})
@WithMockUser(roles = "ADMIN")
class GestionnaireErreursTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ObjetServiceInterface objetService;

    @MockitoBean
    private CommandeServiceInterface commandeService;

    @MockitoBean
    private LigneCommandeServiceInterface ligneCommandeService;

    private static CommandeDto commandeAUneLigne() {
        return new CommandeDto(1L, "client", LocalDateTime.now(), Statut.EN_ATTENTE,
                List.of(new LigneCommandeDto(10L, 1, new ObjetDto(1L, "Potion", 15))));
    }

    private ResultActions envoyer(String url, String json) throws Exception {
        return mockMvc.perform(post(url).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Nested
    class CreationObjet {

        @Test
        void valide_appelleLeService() throws Exception {
            when(objetService.create(any())).thenReturn(new ObjetDto(1L, "Potion", 15));

            envoyer("/api/objet/create", "{\"nom\":\"Potion\",\"prix\":15}")
                    .andExpect(status().isOk());

            verify(objetService).create(any());
        }

        @Test
        void prixZero_estAccepte() throws Exception {
            envoyer("/api/objet/create", "{\"nom\":\"Caillou\",\"prix\":0}")
                    .andExpect(status().isOk());
        }

        @Test
        void nomVide_renvoie400AvecLeChamp() throws Exception {
            envoyer("/api/objet/create", "{\"nom\":\"  \",\"prix\":15}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.message").value("Le nom est obligatoire."))
                    .andExpect(jsonPath("$.erreurs.nom").value("Le nom est obligatoire."));

            verifyNoInteractions(objetService);
        }

        @Test
        void nomTropLong_renvoie400() throws Exception {
            envoyer("/api/objet/create", "{\"nom\":\"" + "a".repeat(61) + "\",\"prix\":15}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreurs.nom").value("Le nom ne doit pas dépasser 60 caractères."));

            verifyNoInteractions(objetService);
        }

        @Test
        void prixAbsent_renvoie400() throws Exception {
            envoyer("/api/objet/create", "{\"nom\":\"Potion\"}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreurs.prix").value("Le prix est obligatoire."));

            verifyNoInteractions(objetService);
        }

        @Test
        void prixNegatif_renvoie400() throws Exception {
            envoyer("/api/objet/create", "{\"nom\":\"Potion\",\"prix\":-5}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreurs.prix").value("Le prix ne peut pas être négatif."));

            verifyNoInteractions(objetService);
        }

        @Test
        void plusieursErreurs_sontToutesRenvoyees() throws Exception {
            envoyer("/api/objet/create", "{}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreurs.nom").value("Le nom est obligatoire."))
                    .andExpect(jsonPath("$.erreurs.prix").value("Le prix est obligatoire."));
        }

        @Test
        void jsonMalForme_renvoie400SansDetailTechnique() throws Exception {
            envoyer("/api/objet/create", "{\"nom\":")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Les données envoyées sont invalides."))
                    .andExpect(jsonPath("$.erreurs").value(anEmptyMap()));
        }

        @Test
        void prixPasUnNombre_renvoie400() throws Exception {
            envoyer("/api/objet/create", "{\"nom\":\"Potion\",\"prix\":\"abc\"}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Les données envoyées sont invalides."));
        }
    }

    @Nested
    class CreationCommande {

        @Test
        void sansLigne_renvoie400() throws Exception {
            envoyer("/api/commande", "{\"lignes\":[]}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreurs.lignes").value("Une commande doit contenir au moins une ligne."));

            verifyNoInteractions(commandeService);
        }

        @Test
        void lignesAbsentes_renvoie400() throws Exception {
            envoyer("/api/commande", "{}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreurs.lignes").value("Une commande doit contenir au moins une ligne."));
        }

        @Test
        void ligneNull_renvoie400() throws Exception {
            envoyer("/api/commande", "{\"lignes\":[null]}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreurs['lignes[0]']").value("Une ligne de la commande est vide."));

            verifyNoInteractions(commandeService);
        }

        @Test
        void quantiteZero_renvoie400AvecLeChampDeLaLigne() throws Exception {
            envoyer("/api/commande", "{\"lignes\":[{\"objetId\":1,\"quantite\":2},{\"objetId\":1,\"quantite\":0}]}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreurs['lignes[1].quantite']").value("La quantité doit être positive."));

            verifyNoInteractions(commandeService);
        }

        @Test
        void ligneSansObjetNiQuantite_renvoie400() throws Exception {
            envoyer("/api/commande", "{\"lignes\":[{}]}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreurs['lignes[0].objetId']").value("Chaque ligne doit référencer un objet."))
                    .andExpect(jsonPath("$.erreurs['lignes[0].quantite']").value("La quantité est obligatoire."));
        }
    }

    @Nested
    class AutresErreurs {

        @Test
        void objetIntrouvable_renvoie404AvecSonMessage() throws Exception {
            when(objetService.getById(5L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/api/objet/5"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.message").value("Objet introuvable : 5"));
        }

        @Test
        void commandeIntrouvable_renvoie404AvecSonMessage() throws Exception {
            when(commandeService.getById(eq(7L), anyString(), anyBoolean())).thenReturn(Optional.empty());

            mockMvc.perform(get("/api/commande/7"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Commande introuvable : 7"));
        }

        @Test
        void ligneIntrouvable_renvoie404AvecSonMessage() throws Exception {
            when(commandeService.getById(eq(1L), anyString(), anyBoolean())).thenReturn(Optional.of(commandeAUneLigne()));

            mockMvc.perform(get("/api/commande/1/ligne/99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Ligne introuvable : 99"));
        }

        @Test
        void supprimerLaDerniereLigne_renvoie409() throws Exception {
            when(commandeService.getById(eq(1L), anyString(), anyBoolean())).thenReturn(Optional.of(commandeAUneLigne()));

            mockMvc.perform(delete("/api/commande/1/ligne/10/delete").with(csrf()))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.message").value(containsString("dernière de la commande")));

            verifyNoInteractions(ligneCommandeService);
        }

        @Test
        void erreurInattendue_renvoie500SansDetailTechnique() throws Exception {
            when(objetService.getAll()).thenThrow(new IllegalStateException("could not execute statement [SQL secret]"));

            mockMvc.perform(get("/api/objet"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.message").value("Une erreur interne est survenue."))
                    .andExpect(content().string(not(containsString("SQL"))));
        }

        @Test
        void adresseInconnue_renvoie404() throws Exception {
            mockMvc.perform(get("/api/inconnue"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Ressource introuvable."));
        }

        @Test
        void numeroInvalideDansLAdresse_renvoie400() throws Exception {
            mockMvc.perform(get("/api/objet/abc"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("La valeur de « id » est invalide."));
        }

        @Test
        void methodeNonAutorisee_renvoie405() throws Exception {
            mockMvc.perform(delete("/api/objet").with(csrf()))
                    .andExpect(status().isMethodNotAllowed())
                    .andExpect(jsonPath("$.status").value(405));
        }
    }
}
