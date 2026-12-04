package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.domain.LigneCommande;
import fr.epsi.donjonmarchand.domain.Objet;
import fr.epsi.donjonmarchand.domain.Role;
import fr.epsi.donjonmarchand.domain.Statut;
import fr.epsi.donjonmarchand.domain.Utilisateur;
import fr.epsi.donjonmarchand.exception.CommandeIntrouvableException;
import fr.epsi.donjonmarchand.exception.DonneesInvalidesException;
import fr.epsi.donjonmarchand.exception.NonAuthentifieException;
import fr.epsi.donjonmarchand.exception.ObjetIntrouvableException;
import fr.epsi.donjonmarchand.repository.CommandeRepository;
import fr.epsi.donjonmarchand.repository.ObjetRepository;
import fr.epsi.donjonmarchand.repository.UtilisateurRepository;
import fr.epsi.donjonmarchand.service.dto.CommandeDto;
import fr.epsi.donjonmarchand.service.dto.creation.CommandeCreationDto;
import fr.epsi.donjonmarchand.service.dto.creation.LigneCommandeCreationDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommandeServiceTest {

    @Mock
    private CommandeRepository commandeRepository;
    @Mock
    private ObjetRepository objetRepository;
    @Mock
    private UtilisateurRepository utilisateurRepository;

    @InjectMocks
    private CommandeService commandeService;

    private Utilisateur frodon;
    private Utilisateur sam;
    private Objet epee;

    @BeforeEach
    void setUp() {
        frodon = new Utilisateur("frodon", "HASH", Role.USER);
        sam = new Utilisateur("sam", "HASH", Role.USER);
        epee = new Objet();
        epee.setId(1L);
        epee.setNom("Épée");
        epee.setPrix(100);
    }

    private Commande commande(Long id, Utilisateur utilisateur) {
        Commande c = new Commande();
        c.setId(id);
        c.setUtilisateur(utilisateur);
        LigneCommande l = new LigneCommande();
        l.setId(id * 10);
        l.setQuantite(1);
        l.setObjet(epee);
        l.setCommande(c);
        c.getLigneCommande().add(l);
        return c;
    }

    @Nested
    class GetAll {

        @Test
        void admin_voitToutesLesCommandes() {
            when(commandeRepository.findAll()).thenReturn(List.of(commande(1L, frodon), commande(2L, sam)));

            List<CommandeDto> result = commandeService.getAll("admin", true);

            assertThat(result).extracting(CommandeDto::client).containsExactly("frodon", "sam");
            verify(commandeRepository, never()).findByUtilisateurUsername(any());
        }

        @Test
        void utilisateur_voitSeulementSesCommandes() {
            when(commandeRepository.findByUtilisateurUsername("frodon")).thenReturn(List.of(commande(1L, frodon)));

            List<CommandeDto> result = commandeService.getAll("frodon", false);

            assertThat(result).singleElement().satisfies(dto -> {
                assertThat(dto.id()).isEqualTo(1L);
                assertThat(dto.client()).isEqualTo("frodon");
                assertThat(dto.statut()).isEqualTo(Statut.EN_ATTENTE);
                assertThat(dto.lignes()).hasSize(1);
            });
            verify(commandeRepository, never()).findAll();
        }
    }

    @Nested
    class GetById {

        @Test
        void proprietaire_peutVoirSaCommande() {
            when(commandeRepository.findById(1L)).thenReturn(Optional.of(commande(1L, frodon)));

            assertThat(commandeService.getById(1L, "frodon", false))
                    .hasValueSatisfying(dto -> assertThat(dto.id()).isEqualTo(1L));
        }

        @Test
        void autreUtilisateur_neVoitPasLaCommande() {
            when(commandeRepository.findById(1L)).thenReturn(Optional.of(commande(1L, frodon)));

            assertThat(commandeService.getById(1L, "sam", false)).isEmpty();
        }

        @Test
        void admin_voitLaCommandeDeNimporteQui() {
            when(commandeRepository.findById(1L)).thenReturn(Optional.of(commande(1L, frodon)));

            assertThat(commandeService.getById(1L, "admin", true)).isPresent();
        }

        @Test
        void commandeIntrouvable_retourneVide() {
            when(commandeRepository.findById(99L)).thenReturn(Optional.empty());

            assertThat(commandeService.getById(99L, "admin", true)).isEmpty();
        }
    }

    @Nested
    class Create {

        @Test
        void creeLaCommandeAvecSesLignesPourLUtilisateurConnecte() {
            when(utilisateurRepository.findByUsername("frodon")).thenReturn(Optional.of(frodon));
            when(objetRepository.findById(1L)).thenReturn(Optional.of(epee));
            when(commandeRepository.save(any(Commande.class))).thenAnswer(inv -> {
                Commande c = inv.getArgument(0);
                c.setId(42L);
                return c;
            });

            CommandeDto result = commandeService.create(
                    new CommandeCreationDto(List.of(new LigneCommandeCreationDto(1L, 3))), "frodon");

            ArgumentCaptor<Commande> captor = ArgumentCaptor.forClass(Commande.class);
            verify(commandeRepository).save(captor.capture());
            Commande saved = captor.getValue();
            assertThat(saved.getUtilisateur()).isSameAs(frodon);
            assertThat(saved.getStatut()).isEqualTo(Statut.EN_ATTENTE);
            assertThat(saved.getLigneCommande()).singleElement().satisfies(l -> {
                assertThat(l.getObjet()).isSameAs(epee);
                assertThat(l.getQuantite()).isEqualTo(3);
                assertThat(l.getCommande()).isSameAs(saved); // relation bidirectionnelle bien posée
            });

            assertThat(result.id()).isEqualTo(42L);
            assertThat(result.client()).isEqualTo("frodon");
            assertThat(result.lignes()).singleElement()
                    .satisfies(l -> assertThat(l.objetDto().nom()).isEqualTo("Épée"));
        }

        @Test
        void sansLignes_leveBadRequest() {
            Throwable e = catchThrowable(() -> commandeService.create(new CommandeCreationDto(List.of()), "frodon"));

            assertThat(e).isInstanceOf(DonneesInvalidesException.class);
            verifyNoInteractions(commandeRepository, objetRepository, utilisateurRepository);
        }

        @Test
        void lignesNull_leveBadRequest() {
            Throwable e = catchThrowable(() -> commandeService.create(new CommandeCreationDto(null), "frodon"));

            assertThat(e).isInstanceOf(DonneesInvalidesException.class);
            verifyNoInteractions(commandeRepository, objetRepository, utilisateurRepository);
        }

        @Test
        void utilisateurInconnu_leveUnauthorized() {
            when(utilisateurRepository.findByUsername("fantome")).thenReturn(Optional.empty());

            Throwable e = catchThrowable(() -> commandeService.create(
                    new CommandeCreationDto(List.of(new LigneCommandeCreationDto(1L, 1))), "fantome"));

            assertThat(e).isInstanceOf(NonAuthentifieException.class);
            verify(commandeRepository, never()).save(any());
        }

        @Test
        void ligneSansObjet_leveBadRequest() {
            when(utilisateurRepository.findByUsername("frodon")).thenReturn(Optional.of(frodon));

            Throwable e = catchThrowable(() -> commandeService.create(
                    new CommandeCreationDto(List.of(new LigneCommandeCreationDto(null, 1))), "frodon"));

            assertThat(e).isInstanceOf(DonneesInvalidesException.class);
            verify(commandeRepository, never()).save(any());
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, -50})
        void quantiteNonPositive_leveBadRequest(int quantite) {
            when(utilisateurRepository.findByUsername("frodon")).thenReturn(Optional.of(frodon));

            Throwable e = catchThrowable(() -> commandeService.create(
                    new CommandeCreationDto(List.of(new LigneCommandeCreationDto(1L, quantite))), "frodon"));

            assertThat(e).isInstanceOf(DonneesInvalidesException.class);
            verify(commandeRepository, never()).save(any());
        }

        @Test
        void objetIntrouvable_leveNotFound() {
            when(utilisateurRepository.findByUsername("frodon")).thenReturn(Optional.of(frodon));
            when(objetRepository.findById(99L)).thenReturn(Optional.empty());

            Throwable e = catchThrowable(() -> commandeService.create(
                    new CommandeCreationDto(List.of(new LigneCommandeCreationDto(99L, 1))), "frodon"));

            assertThat(e).isInstanceOf(ObjetIntrouvableException.class);
            verify(commandeRepository, never()).save(any());
        }

        @Test
        void uneLigneInvalideParmiPlusieurs_annuleToutLaCommande() {
            when(utilisateurRepository.findByUsername("frodon")).thenReturn(Optional.of(frodon));
            when(objetRepository.findById(1L)).thenReturn(Optional.of(epee));

            Throwable e = catchThrowable(() -> commandeService.create(new CommandeCreationDto(List.of(
                    new LigneCommandeCreationDto(1L, 2),
                    new LigneCommandeCreationDto(1L, 0))), "frodon"));

            assertThat(e).isInstanceOf(DonneesInvalidesException.class);
            verify(commandeRepository, never()).save(any());
        }
    }

    @Nested
    class Delete {

        @Test
        void delegueAuRepository() {
            commandeService.delete(5L);

            verify(commandeRepository).deleteById(5L);
            verifyNoMoreInteractions(commandeRepository);
        }
    }

    @Nested
    class UpdateStatut {

        @Test
        void metAJourLeStatut() {
            Commande c = commande(1L, frodon);
            when(commandeRepository.findById(1L)).thenReturn(Optional.of(c));

            CommandeDto result = commandeService.updateStatut(1L, Statut.LIVRE);

            assertThat(c.getStatut()).isEqualTo(Statut.LIVRE);
            assertThat(result.statut()).isEqualTo(Statut.LIVRE);
            // pas de save explicite : dirty checking JPA en fin de transaction
            verify(commandeRepository, never()).save(any());
        }

        @Test
        void statutNull_leveBadRequest() {
            Throwable e = catchThrowable(() -> commandeService.updateStatut(1L, null));

            assertThat(e).isInstanceOf(DonneesInvalidesException.class);
            verifyNoInteractions(commandeRepository);
        }

        @Test
        void commandeIntrouvable_leveNotFound() {
            when(commandeRepository.findById(99L)).thenReturn(Optional.empty());

            Throwable e = catchThrowable(() -> commandeService.updateStatut(99L, Statut.LIVRE));

            assertThat(e).isInstanceOf(CommandeIntrouvableException.class);
        }
    }
}
