package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;
    @Mock
    EntrepriseRepository entrepriseRepository;
    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl service;

    @Test
    void crudDeBase() {
        Equipe eq = Equipe.builder().id(1L).nom("Dev").specialite("Java").build();
        when(equipeRepository.save(eq)).thenReturn(eq);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(eq));
        when(equipeRepository.findAll()).thenReturn(List.of(eq));

        assertThat(service.addEquipe(eq)).isSameAs(eq);
        assertThat(service.updateEquipe(eq)).isSameAs(eq);
        assertThat(service.getEquipeById(1L)).isSameAs(eq);
        assertThat(service.getAllEquipes()).containsExactly(eq);

        service.deleteEquipe(1L);
        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void getEquipesByEntreprise() {
        when(equipeRepository.findByEntrepriseId(7L)).thenReturn(List.of(new Equipe()));

        assertThat(service.getEquipesByEntreprise(7L)).hasSize(1);
    }

    @Test
    void assignEquipeToEntreprise() {
        Equipe eq = Equipe.builder().id(1L).build();
        Entreprise ent = Entreprise.builder().id(2L).build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(eq));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(ent));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = service.assignEquipeToEntreprise(1L, 2L);

        assertThat(result.getEntreprise()).isSameAs(ent);
    }

    @Test
    void assignEquipeToProjet() {
        Equipe eq = Equipe.builder().id(1L).projets(new ArrayList<>()).build();
        Projet p = Projet.builder().id(3L).build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(eq));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(p));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = service.assignEquipeToProjet(1L, 3L);

        assertThat(result.getProjets()).containsExactly(p);
    }
}
