package fr.epsi.donjonmarchand.service.dto;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.domain.Statut;

import java.time.LocalDateTime;
import java.util.List;

public record CommandeDto(Long id, LocalDateTime createdAt, Statut statut, List<LigneCommandeDto> ligneCommandeDto) {
    public static CommandeDto of(Commande c) {
        return new CommandeDto(c.getId(), c.getCreatedAt(), c.getStatut(), c.getLigneCommande().stream().map(LigneCommandeDto::of).toList());
    }
}
