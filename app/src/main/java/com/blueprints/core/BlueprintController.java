package com.blueprints.core;

import com.blueprints.core.jpa.BlueprintJpaRepository;
import com.blueprints.core.model.Area;
import com.blueprints.core.model.Blueprint;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Controller
public class BlueprintController {

    @Autowired
    private BlueprintJpaRepository repository;

    @MutationMapping
    public Blueprint createBlueprint(@Argument String name) {
        var blueprint = new Blueprint(name);
        repository.save(blueprint);
        return blueprint;
    }

    @Transactional
    @MutationMapping
    public Area addArea(@Argument String name, @Argument UUID blueprintId) {
        var bluePrint = repository.findById(blueprintId)
                .orElseThrow(() -> new IllegalArgumentException("No blueprint with given id: " + blueprintId));

        bluePrint.addArea(name);
        repository.save(bluePrint);

        return bluePrint.getArea(name)
                .orElseThrow(() -> new IllegalStateException("Something went wrong storing area with name: " + name));
    }

    @QueryMapping
    public List<Blueprint> blueprints(@Argument String name) {
        return Optional.ofNullable(name)
                .map(repository::findByNameContaining)
                .orElse(repository.findAll());
    }

    @QueryMapping
    public Optional<Blueprint> blueprintById(@Argument UUID id) {
        return repository.findById(id);
    }
}
