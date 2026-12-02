package fr.epsi.donjonmarchand.service.dto.creation;

import java.util.List;

public record CommandeCreationDto(List<LigneCommandeCreationDto> lignes) {}
