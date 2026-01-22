package org.example.systeme_gestion_ega.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class DetailsErreur {
    private LocalDateTime horodatage;
    private String message;
    private String description;
}