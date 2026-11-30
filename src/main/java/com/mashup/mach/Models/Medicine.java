package com.mashup.mach.Models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "medicines",
       uniqueConstraints = @UniqueConstraint(columnNames = {"name", "owner_id"}))
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int quantity;

    private LocalDateTime createdAt;  

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private MedUser owner;

    public Medicine() {}

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();   
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public MedUser getOwner() { return owner; }
    public void setOwner(MedUser owner) { this.owner = owner; }
}