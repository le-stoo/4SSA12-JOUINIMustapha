package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;
    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl service;

    @Test
    void crudDeBase() {
        ProjetDetaille pd = ProjetDetaille.builder()
                .id(1L).description("API").technologie("Spring")
                .coutProvisoire(1500.0).dateDebut(LocalDate.of(2026, 12, 1)).build();
        when(projetDetailleRepository.save(pd)).thenReturn(pd);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd));
        when(projetDetailleRepository.findAll()).thenReturn(List.of(pd));
        when(projetDetailleRepository.findByProjetId(4L)).thenReturn(List.of(pd));

        assertThat(service.addProjetDetaille(pd)).isSameAs(pd);
        assertThat(service.updateProjetDetaille(pd)).isSameAs(pd);
        assertThat(service.getProjetDetailleById(1L)).isSameAs(pd);
        assertThat(service.getAllProjetsDetailles()).containsExactly(pd);
        assertThat(service.getProjetDetaillesByProjet(4L)).containsExactly(pd);

        service.deleteProjetDetaille(1L);
        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void assignProjetDetailleToProjet() {
        ProjetDetaille pd = ProjetDetaille.builder().id(1L).build();
        Projet p = Projet.builder().id(4L).build();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd));
        when(projetRepository.findById(4L)).thenReturn(Optional.of(p));
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.assignProjetDetailleToProjet(1L, 4L).getProjet()).isSameAs(p);
    }
}
