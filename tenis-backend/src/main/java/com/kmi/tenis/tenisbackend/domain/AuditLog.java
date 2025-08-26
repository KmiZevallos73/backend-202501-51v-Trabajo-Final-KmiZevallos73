package com.kmi.tenis.tenisbackend.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "auditoria")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_time", nullable = false)
    private Instant eventTime;

    @Column(name = "actor_user", length = 60)
    private String actorUser;

    @Column(nullable = false, length = 50)
    private String action;      // ORDER_CREATED, ORDER_PAID

    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;  // "Order", "Product", ...

    @Column(name = "entity_id")
    private Long entityId;

    @Column(columnDefinition = "json")
    private String details;

    @PrePersist void prePersist() { if (eventTime == null) eventTime = Instant.now(); }
}
