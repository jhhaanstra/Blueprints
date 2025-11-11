package com.blueprints.core.jpa;

import com.blueprints.core.model.Blueprint;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BlueprintJpaRepositoryTest {

    @Autowired
    BlueprintJpaRepository repository;

    @Test
    void givenExistingName_thenFindByNameContaining() {
        var blueprint1 = new Blueprint("bp-1");
        repository.save(blueprint1);
        var blueprint2 = new Blueprint("bp-2");
        repository.save(blueprint2);
        var blueprint3 = new Blueprint("bp-3");
        repository.save(blueprint3);
        var blueprint4 = new Blueprint("something-else");
        repository.save(blueprint4);

        assertThat(repository.findByNameContaining("bp")).containsExactlyElementsOf(List.of(
                blueprint1, blueprint2, blueprint3
        ));
    }

    @Test
    void givenNonExistingName_thenFindByNameContaining() {
        var blueprint1 = new Blueprint("bp-1");
        repository.save(blueprint1);
        var blueprint2 = new Blueprint("bp-2");
        repository.save(blueprint2);
        var blueprint3 = new Blueprint("bp-3");
        repository.save(blueprint3);

        assertThat(repository.findByNameContaining("something-else")).isEmpty();
    }
}
