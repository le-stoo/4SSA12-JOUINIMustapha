package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IEntrepriseService;
import tn.esprit.backend.service.IEquipeService;
import tn.esprit.backend.service.IProjetDetailleService;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires simples des contrôleurs REST :
 * on vérifie que chaque endpoint délègue bien au service.
 */
class ControllersTest {

    @Test
    void entrepriseController() {
        IEntrepriseService svc = mock(IEntrepriseService.class);
        EntrepriseController c = new EntrepriseController(svc);
        Entreprise e = new Entreprise();
        when(svc.addEntreprise(e)).thenReturn(e);
        when(svc.updateEntreprise(e)).thenReturn(e);
        when(svc.getEntrepriseById(1L)).thenReturn(e);
        when(svc.getAllEntreprises()).thenReturn(List.of(e));

        assertThat(c.addEntreprise(e)).isSameAs(e);
        assertThat(c.updateEntreprise(e)).isSameAs(e);
        assertThat(c.getEntrepriseById(1L)).isSameAs(e);
        assertThat(c.getAllEntreprises()).containsExactly(e);
        c.deleteEntreprise(1L);
        verify(svc).deleteEntreprise(1L);
    }

    @Test
    void projetController() {
        IProjetService svc = mock(IProjetService.class);
        ProjetController c = new ProjetController(svc);
        Projet p = new Projet();
        when(svc.addProjet(p)).thenReturn(p);
        when(svc.updateProjet(p)).thenReturn(p);
        when(svc.getProjetById(1L)).thenReturn(p);
        when(svc.getAllProjets()).thenReturn(List.of(p));

        assertThat(c.addProjet(p)).isSameAs(p);
        assertThat(c.updateProjet(p)).isSameAs(p);
        assertThat(c.getProjetById(1L)).isSameAs(p);
        assertThat(c.getAllProjets()).containsExactly(p);
        c.deleteProjet(1L);
        verify(svc).deleteProjet(1L);
    }

    @Test
    void equipeController() {
        IEquipeService svc = mock(IEquipeService.class);
        EquipeController c = new EquipeController(svc);
        Equipe eq = new Equipe();
        when(svc.addEquipe(eq)).thenReturn(eq);
        when(svc.updateEquipe(eq)).thenReturn(eq);
        when(svc.getEquipeById(1L)).thenReturn(eq);
        when(svc.getAllEquipes()).thenReturn(List.of(eq));
        when(svc.getEquipesByEntreprise(2L)).thenReturn(List.of(eq));
        when(svc.assignEquipeToEntreprise(1L, 2L)).thenReturn(eq);
        when(svc.assignEquipeToProjet(1L, 3L)).thenReturn(eq);

        assertThat(c.addEquipe(eq)).isSameAs(eq);
        assertThat(c.updateEquipe(eq)).isSameAs(eq);
        assertThat(c.getEquipeById(1L)).isSameAs(eq);
        assertThat(c.getAllEquipes()).containsExactly(eq);
        assertThat(c.getEquipesByEntreprise(2L)).containsExactly(eq);
        assertThat(c.assignEquipeToEntreprise(1L, 2L)).isSameAs(eq);
        assertThat(c.assignEquipeToProjet(1L, 3L)).isSameAs(eq);
        c.deleteEquipe(1L);
        verify(svc).deleteEquipe(1L);
    }

    @Test
    void projetDetailleController() {
        IProjetDetailleService svc = mock(IProjetDetailleService.class);
        ProjetDetailleController c = new ProjetDetailleController(svc);
        ProjetDetaille pd = new ProjetDetaille();
        when(svc.addProjetDetaille(pd)).thenReturn(pd);
        when(svc.updateProjetDetaille(pd)).thenReturn(pd);
        when(svc.getProjetDetailleById(1L)).thenReturn(pd);
        when(svc.getAllProjetsDetailles()).thenReturn(List.of(pd));
        when(svc.getProjetDetaillesByProjet(4L)).thenReturn(List.of(pd));
        when(svc.assignProjetDetailleToProjet(1L, 4L)).thenReturn(pd);

        assertThat(c.addProjetDetaille(pd)).isSameAs(pd);
        assertThat(c.updateProjetDetaille(pd)).isSameAs(pd);
        assertThat(c.getProjetDetailleById(1L)).isSameAs(pd);
        assertThat(c.getAllProjetsDetailles()).containsExactly(pd);
        assertThat(c.getProjetDetaillesByProjet(4L)).containsExactly(pd);
        assertThat(c.assignProjetDetailleToProjet(1L, 4L)).isSameAs(pd);
        c.deleteProjetDetaille(1L);
        verify(svc).deleteProjetDetaille(1L);
    }
}
