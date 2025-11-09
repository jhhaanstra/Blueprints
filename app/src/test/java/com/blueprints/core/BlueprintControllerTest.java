package com.blueprints.core;

import com.blueprints.core.jpa.BlueprintJpaRepository;
import com.blueprints.core.model.Blueprint;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.test.web.reactive.server.WebTestClient;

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
        assertThat(response).isEqualTo(new BlueprintDTO(stored.id(), stored.name()));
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
            assertThat(response).isEqualTo(new AreaDTO(area.id(), area.name()));
        }
    }

    private record BlueprintDTO(UUID id, String name) {}

    private record AreaDTO(UUID id, String name) {}
}