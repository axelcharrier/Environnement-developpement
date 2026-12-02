package fr.epsi.donjonmarchand.service;

import fr.epsi.donjonmarchand.domain.Objet;
import fr.epsi.donjonmarchand.repository.ObjetRepository;
import fr.epsi.donjonmarchand.service.dto.ObjetDto;
import fr.epsi.donjonmarchand.service.dto.creation.ObjetCreationDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObjetServiceTest {

    @Mock
    private ObjetRepository objetRepository;

    @InjectMocks
    private ObjetService objetService;

    private static Objet objet(Long id, String nom, int prix) {
        Objet o = new Objet();
        o.setId(id);
        o.setNom(nom);
        o.setPrix(prix);
        return o;
    }

    @Test
    void getAll_retourneTousLesObjetsConvertisEnDto() {
        when(objetRepository.findAll()).thenReturn(List.of(
                objet(1L, "Épée", 100),
                objet(2L, "Bouclier", 50)));

        List<ObjetDto> result = objetService.getAll();

        assertThat(result).containsExactly(
                new ObjetDto(1L, "Épée", 100),
                new ObjetDto(2L, "Bouclier", 50));
        verify(objetRepository).findAll();
    }

    @Test
    void getAll_retourneListeVideSiAucunObjet() {
        when(objetRepository.findAll()).thenReturn(List.of());

        assertThat(objetService.getAll()).isEmpty();
    }

    @Test
    void getById_retourneLeDtoSiTrouve() {
        when(objetRepository.findById(1L)).thenReturn(Optional.of(objet(1L, "Épée", 100)));

        assertThat(objetService.getById(1L)).contains(new ObjetDto(1L, "Épée", 100));
    }

    @Test
    void getById_retourneVideSiIntrouvable() {
        when(objetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(objetService.getById(99L)).isEmpty();
    }

    @Test
    void create_sauvegardeLObjetEtRetourneLeDto() {
        when(objetRepository.save(any(Objet.class))).thenAnswer(inv -> {
            Objet o = inv.getArgument(0);
            o.setId(10L);
            return o;
        });

        ObjetDto result = objetService.create(new ObjetCreationDto("Potion", 25));

        ArgumentCaptor<Objet> captor = ArgumentCaptor.forClass(Objet.class);
        verify(objetRepository).save(captor.capture());
        assertThat(captor.getValue().getNom()).isEqualTo("Potion");
        assertThat(captor.getValue().getPrix()).isEqualTo(25);
        assertThat(result).isEqualTo(new ObjetDto(10L, "Potion", 25));
    }

    @Test
    void delete_delegueAuRepository() {
        objetService.delete(3L);

        verify(objetRepository).deleteById(3L);
        verifyNoMoreInteractions(objetRepository);
    }
}
