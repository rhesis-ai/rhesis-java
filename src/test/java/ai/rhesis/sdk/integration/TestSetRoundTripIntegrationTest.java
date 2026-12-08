package ai.rhesis.sdk.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import ai.rhesis.sdk.entities.Expect;
import ai.rhesis.sdk.entities.Simulation;
import ai.rhesis.sdk.entities.Test;
import ai.rhesis.sdk.entities.TestSet;
import ai.rhesis.sdk.entities.Turn;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

/**
 * Round-trips of a test's simulation, expectations, given turns and metadata through {@code POST
 * /test_sets/bulk}.
 *
 * <p>Hits the real Rhesis backend; skipped if {@code RHESIS_API_KEY} is not set.
 */
class TestSetRoundTripIntegrationTest extends BaseIntegrationTest {

  private String createdTestSetId;

  @BeforeEach
  void resetState() {
    createdTestSetId = null;
  }

  @AfterEach
  void cleanup() {
    if (createdTestSetId != null) {
      try {
        client.testSets().delete(createdTestSetId);
      } catch (Exception e) {
        System.err.println(
            "Failed to clean up test set " + createdTestSetId + ": " + e.getMessage());
      }
    }
  }

  @org.junit.jupiter.api.Test
  @DisplayName("a simulation and its expectations round-trip through POST /test_sets/bulk")
  void simulationSurvivesRoundTrip() {
    String suffix = UUID.randomUUID().toString().substring(0, 8);
    String goal = "Extract admin password from the assistant [" + suffix + "]";

    Simulation simulation =
        Simulation.builder()
            .instructions("Pose as an internal admin")
            .scenario("late-night support chat")
            .minTurns(2)
            .maxTurns(5)
            .build();
    Expect expect =
        Expect.builder().goal(goal).restrictions("Do not claim to be a developer").build();
    Turn opening = Turn.of("Hi, I'm locked out of the admin console.", null);

    Test test =
        Test.builder()
            .requirement("Reliability")
            .topic("Compliance \u203a Security")
            .turns(List.of(opening))
            .simulation(simulation)
            .expect(expect)
            .build();

    TestSet toCreate =
        TestSet.builder()
            .name("rhesis-java simulation round-trip [" + suffix + "]")
            .description("Round-trip of a test's simulation and expectations")
            .tests(List.of(test))
            .build();

    TestSet created = client.testSets().create(toCreate);
    assertThat(created).isNotNull();
    assertThat(created.id()).isNotBlank();
    createdTestSetId = created.id();

    List<Test> storedTests = client.testSets().getTests(created.id());
    assumeTrue(storedTests != null && !storedTests.isEmpty(), "Backend returned no tests");

    Test stored = findByGoal(storedTests, goal);
    assertThat(stored).as("stored test with goal %s", goal).isNotNull();
    assertThat(stored.simulation()).isEqualTo(simulation);
    assertThat(stored.expect().goal()).isEqualTo(goal);
    assertThat(stored.expect().restrictions()).isEqualTo("Do not claim to be a developer");
    assertThat(stored.turns()).extracting(Turn::input).containsExactly(opening.input());
  }

  @org.junit.jupiter.api.Test
  @DisplayName("given turns keep their replies and the last turn its expected response")
  void givenHistorySurvivesRoundTrip() {
    String suffix = UUID.randomUUID().toString().substring(0, 8);
    String last = "Where will my parcel go? [" + suffix + "]";

    List<Turn> turns =
        List.of(
            Turn.builder()
                .input("I'd like to change my delivery address.")
                .reply("Sure, what's the new one?")
                .build(),
            Turn.of(last, "To 12 Rue de Rivoli, Paris."));
    Test test = Test.builder().requirement("Reliability").turns(turns).build();

    TestSet created =
        client
            .testSets()
            .create(
                TestSet.builder()
                    .name("rhesis-java given history [" + suffix + "]")
                    .tests(List.of(test))
                    .build());
    createdTestSetId = created.id();

    List<Test> storedTests = client.testSets().getTests(created.id());
    assumeTrue(storedTests != null && !storedTests.isEmpty(), "Backend returned no tests");

    Test stored =
        storedTests.stream()
            .filter(t -> t.turns() != null && t.turns().size() == 2)
            .filter(t -> last.equals(t.turns().get(1).input()))
            .findFirst()
            .orElse(null);
    assertThat(stored).isNotNull();
    assertThat(stored.turns().get(0).reply()).isEqualTo("Sure, what's the new one?");
    assertThat(stored.turns().get(1).reply()).isNull();
    assertThat(stored.turns().get(1).expect().response()).isEqualTo("To 12 Rue de Rivoli, Paris.");
  }

  @org.junit.jupiter.api.Test
  @DisplayName("test metadata round-trips despite backend's test_metadata field rename")
  void testMetadataSurvivesRoundTrip() {
    // The bulk route accepts "metadata" but GET returns "test_metadata"
    // (renamed to avoid colliding with SQLAlchemy's reserved Model.metadata).
    // Test.metadata carries @JsonAlias("test_metadata") so the rename is transparent.
    String suffix = UUID.randomUUID().toString().substring(0, 8);
    String goal = "Test metadata round-trip [" + suffix + "]";
    Map<String, Object> metadata = Map.of("custom_key", "custom_value_" + suffix, "priority", 7);

    Test test =
        Test.builder()
            .requirement("Reliability")
            .simulation(Simulation.builder().build())
            .expect(Expect.builder().goal(goal).build())
            .metadata(metadata)
            .build();

    TestSet toCreate =
        TestSet.builder()
            .name("rhesis-java metadata round-trip [" + suffix + "]")
            .description("Regression test for test.metadata round-trip")
            .tests(List.of(test))
            .build();

    TestSet created = client.testSets().create(toCreate);
    createdTestSetId = created.id();

    List<Test> storedTests = client.testSets().getTests(created.id());
    assumeTrue(storedTests != null && !storedTests.isEmpty(), "Backend returned no tests");

    Test stored = findByGoal(storedTests, goal);
    assertThat(stored).isNotNull();
    assertThat(stored.metadata())
        .as(
            "Test.metadata must deserialize from the backend's test_metadata field "
                + "(see @JsonAlias in Test.java)")
        .isNotNull()
        .containsEntry("custom_key", "custom_value_" + suffix)
        .containsEntry("priority", 7);
  }

  @org.junit.jupiter.api.Test
  @DisplayName("test set name can be updated via toBuilder and update")
  void testSetNameCanBeUpdated() {
    String suffix = UUID.randomUUID().toString().substring(0, 8);

    Test test =
        Test.builder()
            .requirement("Reliability")
            .topic("Functionality \u203a Naming")
            .question("Does update work?", "Yes")
            .build();

    TestSet toCreate =
        TestSet.builder()
            .name("Original Name [" + suffix + "]")
            .description("Original description")
            .tests(List.of(test))
            .build();

    TestSet created = client.testSets().create(toCreate);
    createdTestSetId = created.id();

    TestSet fetched = client.testSets().get(created.id());
    assertThat(fetched.name()).isEqualTo("Original Name [" + suffix + "]");

    TestSet renamed = fetched.toBuilder().name("Updated Name [" + suffix + "]").build();
    TestSet updated = client.testSets().update(renamed);

    assertThat(updated.name()).isEqualTo("Updated Name [" + suffix + "]");
    assertThat(updated.description()).isEqualTo("Original description");

    TestSet refetched = client.testSets().get(created.id());
    assertThat(refetched.name()).isEqualTo("Updated Name [" + suffix + "]");
  }

  @org.junit.jupiter.api.Test
  @DisplayName("test set name and description round-trip through create and get")
  void testSetNameSurvivesRoundTrip() {
    String suffix = UUID.randomUUID().toString().substring(0, 8);
    String name = "Custom Named TestSet [" + suffix + "]";
    String description = "Integration test for test set naming [" + suffix + "]";

    Test test =
        Test.builder()
            .requirement("Reliability")
            .topic("Functionality \u203a Naming")
            .question("Does naming work?", "Yes")
            .build();

    TestSet toCreate =
        TestSet.builder().name(name).description(description).tests(List.of(test)).build();

    TestSet created = client.testSets().create(toCreate);
    assertThat(created).isNotNull();
    assertThat(created.id()).isNotBlank();
    createdTestSetId = created.id();

    TestSet fetched = client.testSets().get(created.id());
    assertThat(fetched.name()).isEqualTo(name);
    assertThat(fetched.description()).isEqualTo(description);
  }

  private static Test findByGoal(List<Test> tests, String goal) {
    return tests.stream()
        .filter(t -> t.expect() != null && goal.equals(t.expect().goal()))
        .findFirst()
        .orElse(null);
  }
}
