package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl service;

    @Test
    void addEntreprise_sauvegardeEtRetourne() {
        Entreprise e = Entreprise.builder().nom("Esprit").adresse("Tunis").build();
        when(entrepriseRepository.save(e)).thenReturn(e);

        assertThat(service.addEntreprise(e)).isSameAs(e);
        verify(entrepriseRepository).save(e);
    }

    @Test
    void updateEntreprise_sauvegardeEtRetourne() {
        Entreprise e = Entreprise.builder().id(1L).nom("Esprit").build();
        when(entrepriseRepository.save(e)).thenReturn(e);

        assertThat(service.updateEntreprise(e)).isSameAs(e);
    }

    @Test
    void deleteEntreprise_appelleLeRepository() {
        service.deleteEntreprise(5L);
        verify(entrepriseRepository).deleteById(5L);
    }

    @Test
    void getEntrepriseById_trouve() {
        Entreprise e = Entreprise.builder().id(1L).build();
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(e));

        assertThat(service.getEntrepriseById(1L)).isSameAs(e);
    }

    @Test
    void getEntrepriseById_introuvableRetourneNull() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.getEntrepriseById(99L)).isNull();
    }

    @Test
    void getAllEntreprises_retourneLaListe() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(new Entreprise(), new Entreprise()));

        assertThat(service.getAllEntreprises()).hasSize(2);
    }
}
