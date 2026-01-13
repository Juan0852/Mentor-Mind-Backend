package com.mentormind.backend.entities;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@MappedSuperclass

/// Registra un listener de eventos de JPA
/// Escucha los ciclos de vida de las entidades
/// AuditingEntityListener.class -->
/// Detecta cuando se persiste una nueva entidad(@PrePersist)
/// Detecta cuando se actualiza una entidad existente(@PreUpdate)
/// Rellena automaticamente los campos anotados @CreatedDate, @LastModifiedDate
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    /// Le dice a Spring que este campo debe poblarse automáticamente con la fecha/hora solo cuando la entidad se crea por primera vez.
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /// El campo se actualiza automáticamente cada vez que modificas y guardas la entidad.
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "state_changed_at")
    private LocalDateTime stateChangedAt;
}
