package com.mc.icmc.dto.response;

import java.io.Serializable;
import java.time.LocalDateTime;

public record DemandeResponse(
        Long id,
        String reference,
        String type,
        String status,
        LocalDateTime dateAdded,
        String cardType,
        String documentPaths
) implements Serializable { }
