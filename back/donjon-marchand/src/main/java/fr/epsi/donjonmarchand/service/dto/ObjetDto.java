package fr.epsi.donjonmarchand.service.dto;

import fr.epsi.donjonmarchand.domain.Objet;

public record ObjetDto(Long id, String nom, int prix) {
    public static ObjetDto of(Objet o) {
        return new ObjetDto(o.getId(), o.getNom(), o.getPrix());
    }
}
