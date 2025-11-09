package com.blueprints.core.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.*;

@Entity
public class Blueprint {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @OneToMany(mappedBy = "blueprint", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Area> areas = new ArrayList<>();

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    public Blueprint() {
        // Default JPA constructor
    }

    public Blueprint(String name) {
        this.name = name;
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public List<Area> areas() {
        return areas;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public void addArea(String name) {
        areas.add(new Area(this, name));
    }

    public Optional<Area> getArea(String name) {
        return areas.stream()
                .filter(area -> area.name().equals(name))
                .findFirst();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Blueprint blueprint = (Blueprint) o;
        return Objects.equals(id, blueprint.id) && Objects.equals(name, blueprint.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return "Blueprint{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", areas=" + areas +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
