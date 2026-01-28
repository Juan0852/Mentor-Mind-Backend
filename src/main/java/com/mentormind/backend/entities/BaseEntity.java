package com.mentormind.backend.entities;

import jakarta.persistence.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/// Registra un listener de eventos de JPA
/// Escucha los ciclos de vida de las entidades
/// AuditingEntityListener.class -->
/// Detecta cuando se persiste una nueva entidad (@PrePersist)
/// Detecta cuando se actualiza una entidad existente (@PreUpdate)
/// Rellena automáticamente campos de auditoría
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    // ====== CAMPOS DE AUDITORÍA ======

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column
    private LocalDateTime deletedAt;

    // ====== CONSTRUCTORES ======

    protected BaseEntity() {
        // Constructor protegido requerido por JPA
    }

    // ====== CALLBACKS DEL CICLO DE VIDA ======

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ====== GETTERS ======

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    // ====== SETTERS ======

    // Recordar que este no lo gestiona JPA al ser soft Delete es logica de negico por eso es necesario el setter
    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
