package com.petlink.entity;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "pairs")
@Getter
@Setter
@NoArgsConstructor
public class Pair {

    @Id
    @Column(length = 8)
    private String id;

    @Column(name = "user_a_id", nullable = false, length = 36)
    private String userAId;

    @Column(name = "user_b_id", length = 36)
    private String userBId;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "paired_at")
    private LocalDateTime pairedAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
