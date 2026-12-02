package fr.epsi.donjonmarchand.service.dto;

import fr.epsi.donjonmarchand.domain.LigneCommande;


public record LigneCommandeDto(Long id, int quantite, ObjetDto objetDto) {
    public static LigneCommandeDto of(LigneCommande l) {
        return new LigneCommandeDto(
                l.getId(),
                l.getQuantite(),
                ObjetDto.of(l.getObjet())
        );
    }
}
