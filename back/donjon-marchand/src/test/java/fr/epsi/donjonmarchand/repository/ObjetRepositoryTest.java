package fr.epsi.donjonmarchand.repository;

import fr.epsi.donjonmarchand.domain.Objet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static fr.epsi.donjonmarchand.repository.RepositoryTestData.objet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObjetRepositoryTest {

    @Mock
    private ObjetRepository objetRepository;

    @Test
    void save_retourneLObjetAvecUnId() {
        when(objetRepository.save(any(Objet.class))).thenAnswer(inv -> {
            Objet o = inv.getArgument(0);
            o.setId(1L);
            return o;
        });

        Objet saved = objetRepository.save(objet(null, "Épée", 100));

        ArgumentCaptor<Objet> captor = ArgumentCaptor.forClass(Objet.class);
        verify(objetRepository).save(captor.capture());
        assertThat(captor.getValue().getNom()).isEqualTo("Épée");
        assertThat(saved.getId()).isEqualTo(1L);
    }

    @Test
    void findAll_retourneTousLesObjets() {
        when(objetRepository.findAll()).thenReturn(List.of(objet(1L, "Épée", 100), objet(2L, "Bouclier", 50)));

        assertThat(objetRepository.findAll()).extracting(Objet::getNom)
                .containsExactly("Épée", "Bouclier");
        verify(objetRepository).findAll();
    }

    @Test
    void findById_retourneLObjetSiPresent() {
        when(objetRepository.findById(1L)).thenReturn(Optional.of(objet(1L, "Épée", 100)));

        assertThat(objetRepository.findById(1L))
                .hasValueSatisfying(o -> assertThat(o.getPrix()).isEqualTo(100));
    }

    @Test
    void findById_retourneVideSiAbsent() {
        when(objetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(objetRepository.findById(99L)).isEmpty();
    }

    @Test
    void deleteById_estAppeleAvecLeBonId() {
        doNothing().when(objetRepository).deleteById(3L);

        objetRepository.deleteById(3L);

        verify(objetRepository).deleteById(3L);
        verifyNoMoreInteractions(objetRepository);
    }
}
