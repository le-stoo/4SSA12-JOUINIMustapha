package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl service;

    @Test
    void addEtUpdateProjet() {
        Projet p = Projet.builder().sujet("DevOps").build();
        when(projetRepository.save(p)).thenReturn(p);

        assertThat(service.addProjet(p)).isSameAs(p);
        assertThat(service.updateProjet(p)).isSameAs(p);
        verify(projetRepository, times(2)).save(p);
    }

    @Test
    void deleteProjet() {
        service.deleteProjet(3L);
        verify(projetRepository).deleteById(3L);
    }

    @Test
    void getProjetById() {
        Projet p = Projet.builder().id(1L).build();
        when(projetRepository.findById(1L)).thenReturn(Optional.of(p));
        when(projetRepository.findById(2L)).thenReturn(Optional.empty());

        assertThat(service.getProjetById(1L)).isSameAs(p);
        assertThat(service.getProjetById(2L)).isNull();
    }

    @Test
    void getAllProjets() {
        when(projetRepository.findAll()).thenReturn(List.of(new Projet()));

        assertThat(service.getAllProjets()).hasSize(1);
    }
}
