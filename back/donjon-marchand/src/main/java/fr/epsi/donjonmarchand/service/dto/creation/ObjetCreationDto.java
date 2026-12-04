package fr.epsi.donjonmarchand.service.dto.creation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ObjetCreationDto(
        @NotBlank(message = "Le nom est obligatoire.")
        @Size(max = 60, message = "Le nom ne doit pas dépasser 60 caractères.")
        String nom,

        @NotNull(message = "Le prix est obligatoire.")
        @PositiveOrZero(message = "Le prix ne peut pas être négatif.")
        Integer prix) {}
