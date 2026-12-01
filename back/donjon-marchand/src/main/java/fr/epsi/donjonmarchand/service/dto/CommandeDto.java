package fr.epsi.donjonmarchand.service.dto;

import fr.epsi.donjonmarchand.domain.Commande;
import fr.epsi.donjonmarchand.domain.Statut;

import java.time.LocalDateTime;
import java.util.List;

public record CommandeDto(Long id, String client, LocalDateTime createdAt, Statut statut, List<LigneCommandeDto> lignes) {
    public static CommandeDto of(Commande commande) {
        return new CommandeDto(
                commande.getId(),
                commande.getUtilisateur().getUsername(),
                commande.getCreatedAt(),
                commande.getStatut(),
                commande.getLigneCommande().stream().map(LigneCommandeDto::of).toList());
    }
}