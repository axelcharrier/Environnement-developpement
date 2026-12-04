package fr.epsi.donjonmarchand.service.dto.creation;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LigneCommandeCreationDto(
        @NotNull(message = "Chaque ligne doit référencer un objet.")
        Long objetId,

        @NotNull(message = "La quantité est obligatoire.")
        @Positive(message = "La quantité doit être positive.")
        Integer quantite) {}
