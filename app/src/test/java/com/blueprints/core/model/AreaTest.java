package com.blueprints.core.model;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AreaTest {

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldStoreAndLoadArea() {
        var blueprint = new Blueprint("Renovation");
        blueprint.addArea("Living room");

        Area actual = blueprint.areas()
                .stream()
                .findFirst()
                .orElseThrow(() -> new AssertionError("Expected area"));

        entityManager.persist(blueprint);

        entityManager.flush();
        entityManager.clear();

        var other = entityManager.find(Blueprint.class, blueprint.id());
        Area otherArea = other.areas()
                .stream()
                .findFirst()
                .orElseThrow(() -> new AssertionError("Expected area"));

        assertThat(actual.name()).isEqualTo(otherArea.name());
        assertThat(actual.id()).isEqualTo(otherArea.id());
        assertThat(actual.createdAt()).isEqualTo(otherArea.createdAt());
        assertThat(actual.updatedAt()).isEqualTo(otherArea.updatedAt());
        assertThat(actual.blueprint()).isEqualTo(otherArea.blueprint());
    }
}