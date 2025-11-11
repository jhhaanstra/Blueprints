package com.blueprints.core;

import com.blueprints.core.jpa.BlueprintJpaRepository;
import com.blueprints.core.model.Area;
import com.blueprints.core.model.Blueprint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BlueprintControllerTest {

    @LocalServerPort
    private int serverPort;

    private final HttpGraphQlTester graphQlTester = HttpGraphQlTester.create(WebTestClient.bindToServer()
            .baseUrl("http://localhost:" + serverPort + "/graphql")
            .build());

    @Autowired
    private BlueprintJpaRepository repository;

    @Autowired
    private HttpGraphQlTester graphQlClient;

    @BeforeEach
    void resetDatabase() {
        repository.deleteAll();
    }

    @Test
    void shouldCreateBlueprint() {
        String document = """
                mutation CreateBlueprint {
                    createBlueprint(name: "new-blueprint") {
                        id
                        name
                    }
                }
                """;

        BlueprintDTO response = graphQlClient.document(document)
                .execute()
                .path("createBlueprint")
                .entity(BlueprintDTO.class)
                .get();

        var stored = repository.findById(response.id()).orElseThrow();
        assertThat(response).isEqualTo(BlueprintDTO.fromBlueprint(stored));
    }

    @Nested
    class AddAreaTest {

        @Test
        void givenNonExistingBlueprintId_thenError() {
            var document = """
                    mutation AddArea {
                        addArea(name: "dont-add", blueprintId: "non-existing-id") {
                            id
                            name
                        }
                    }
                    """;

            GraphQlTester.Errors errors = graphQlClient.document(document).execute().errors();
            errors.expect(responseError -> Objects.requireNonNull(responseError.getMessage()).contains("INTERNAL_ERROR for"));
        }

        @Test
        void givenExistingBlueprintId_thenAddArea() {
            var blueprint = new Blueprint("to-add-areas");
            repository.save(blueprint);

            var document = String.format("""
                    mutation AddArea {
                        addArea(name: "added-area", blueprintId: "%s") {
                            id
                            name
                        }
                    }
                    """, blueprint.id());

            AreaDTO response = graphQlClient.document(document)
                    .execute()
                    .path("addArea")
                    .entity(AreaDTO.class)
                    .get();

            blueprint = repository.findById(blueprint.id()).orElseThrow();
            var area = blueprint.getArea(response.name()).orElseThrow();
            assertThat(response).isEqualTo(AreaDTO.fromArea(area));
        }
    }

    @Nested
    class BlueprintsTest {

        @Test
        void shouldReturnAllBlueprints() {
            var blueprint1 = new Blueprint("blueprint-1");
            repository.save(blueprint1);

            var blueprint2 = new Blueprint("blueprint-2");
            repository.save(blueprint2);

            var document = """
                    query AllBlueprint {
                        blueprints {
                            id
                            name
                        }
                    }
                    """;

            List<BlueprintDTO> response = graphQlClient.document(document)
                    .execute()
                    .path("blueprints")
                    .entityList(BlueprintDTO.class)
                    .get();

            assertThat(response).containsExactlyElementsOf(List.of(
                    BlueprintDTO.fromBlueprint(blueprint1),
                    BlueprintDTO.fromBlueprint(blueprint2)
            ));
        }

        @Test
        void givenSearchTerm_thenReturnAllBlueprintsContainingTerm() {
            var blueprint1 = new Blueprint("blueprint-1");
            repository.save(blueprint1);

            var blueprint2 = new Blueprint("blueprint-2");
            repository.save(blueprint2);

            var blueprint3 = new Blueprint("not-related");
            repository.save(blueprint3);

            var document = """
                    query AllBlueprint {
                        blueprints(name: "blueprint") {
                            id
                            name
                        }
                    }
                    """;

            List<BlueprintDTO> response = graphQlClient.document(document)
                    .execute()
                    .path("blueprints")
                    .entityList(BlueprintDTO.class)
                    .get();

            assertThat(response).containsExactlyElementsOf(List.of(
                    BlueprintDTO.fromBlueprint(blueprint1),
                    BlueprintDTO.fromBlueprint(blueprint2)
            ));
        }

        @Test
        void givenNonExistingSearchTerm_thenReturnEmptyList() {
            var blueprint1 = new Blueprint("blueprint-1");
            repository.save(blueprint1);

            var blueprint2 = new Blueprint("blueprint-2");
            repository.save(blueprint2);

            var document = """
                    query AllBlueprint {
                        blueprints(name: "non-existing") {
                            id
                            name
                        }
                    }
                    """;

            List<BlueprintDTO> response = graphQlClient.document(document)
                    .execute()
                    .path("blueprints")
                    .entityList(BlueprintDTO.class)
                    .get();

            assertThat(response).isEmpty();
        }
    }

    @Nested
    class BlueprintByIdTest {

        @Test
        void givenExistingId_thenReturnBlueprint() {
            var blueprint1 = new Blueprint("blueprint-1");
            repository.save(blueprint1);

            var blueprint2 = new Blueprint("blueprint-2");
            repository.save(blueprint2);

            var document = String.format("""
                    query BlueprintById {
                        blueprintById(id: "%s") {
                            id
                            name
                        }
                    }
                    """, blueprint2.id());

            BlueprintDTO response = graphQlClient.document(document)
                    .execute()
                    .path("blueprintById")
                    .entity(BlueprintDTO.class)
                    .get();

            assertThat(response).isEqualTo(BlueprintDTO.fromBlueprint(blueprint2));
        }

        @Test
        void givenNonExistingId_thenDontReturnBlueprint() {
            var blueprint1 = new Blueprint("blueprint-1");
            repository.save(blueprint1);

            var blueprint2 = new Blueprint("blueprint-2");
            repository.save(blueprint2);

            var document = String.format("""
                    query BlueprintById {
                        blueprintById(id: "%s") {
                            id
                            name
                        }
                    }
                    """, UUID.randomUUID());

            var data = graphQlClient.document(document)
                    .execute()
                    .returnResponse()
                    .getData();

            assertThat(data).isNull();
        }
    }

    private record BlueprintDTO(UUID id, String name) {

        public static BlueprintDTO fromBlueprint(Blueprint blueprint) {
            return new BlueprintDTO(blueprint.id(), blueprint.name());
        }
    }

    private record AreaDTO(UUID id, String name) {

        public static AreaDTO fromArea(Area area) {
            return new AreaDTO(area.id(), area.name());
        }
    }
}