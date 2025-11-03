package com.blueprints.core.model;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;


@DataJpaTest
class BlueprintTest {

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldStoreAndLoadBluePrint() {
        var blueprint = new Blueprint("House renovation");
        blueprint.addArea("Living room");
        entityManager.persist(blueprint);

        entityManager.flush();
        entityManager.clear();

        var other = entityManager.find(Blueprint.class, blueprint.id());

        assertThat(other).isEqualTo(blueprint);
        assertThat(blueprint.id()).isEqualTo(other.id());
        assertThat(blueprint.name()).isEqualTo(other.name());
        assertThat(blueprint.areas())
                .isNotEmpty()
                .containsExactlyElementsOf(other.areas());
        assertThat(blueprint.createdAt()).isEqualTo(other.createdAt());
        assertThat(blueprint.updatedAt()).isEqualTo(other.updatedAt());
    }
}