package fr.epsi.donjonmarchand.service.dto.creation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CommandeCreationDto(
        @NotEmpty(message = "Une commande doit contenir au moins une ligne.")
        List<@Valid @NotNull(message = "Une ligne de la commande est vide.") LigneCommandeCreationDto> lignes) {}
