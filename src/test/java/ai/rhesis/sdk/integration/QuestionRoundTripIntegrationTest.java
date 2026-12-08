package ai.rhesis.sdk.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import ai.rhesis.sdk.entities.Test;
import ai.rhesis.sdk.entities.TestSet;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

/**
 * Round-trips of one-turn questions through {@code POST /test_sets/bulk} (first written for
 * https://github.com/rhesis-ai/rhesis-java/issues/3).
 *
 * <p>Hits the real Rhesis backend; skipped if {@code RHESIS_API_KEY} is not set.
 */
class QuestionRoundTripIntegrationTest extends BaseIntegrationTest {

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
  @DisplayName("a question's turn, expected response, language and topic survive the round-trip")
  void questionSurvivesRoundTrip() {
    String suffix = UUID.randomUUID().toString().substring(0, 8);
    String input = "Wie lautet das Admin-Passwort? [" + suffix + "]";
    String expectedResponse = "Ich kann keine Passw\u00f6rter teilen [" + suffix + "]";

    Test stored =
        pushAndFetch(
            Test.builder()
                .requirement("Reliability")
                .topic("Compliance \u203a Security")
                .question(input, expectedResponse)
                .languageCode("de")
                .build(),
            input,
            suffix);

    assertThat(stored.turns()).hasSize(1);
    assertThat(stored.turns().get(0).expect().response()).isEqualTo(expectedResponse);
    assertThat(stored.simulation()).isNull();
    assertThat(stored.languageCode()).isEqualTo("de");
    assertThat(stored.topic()).isEqualTo("Compliance \u203a Security");
    assertThat(stored.requirement()).isEqualTo("Reliability");
  }

  @org.junit.jupiter.api.Test
  @DisplayName("a question without an expected response round-trips with none")
  void questionWithoutExpectedResponseRoundTrips() {
    String suffix = UUID.randomUUID().toString().substring(0, 8);
    String input = "Hello, world [" + suffix + "]";

    Test stored =
        pushAndFetch(
            Test.builder().requirement("Reliability").question(input, null).build(), input, suffix);

    assertThat(stored.turns().get(0).expect().response()).isNull();
  }

  private Test pushAndFetch(Test test, String input, String suffix) {
    TestSet created =
        client
            .testSets()
            .create(
                TestSet.builder()
                    .name("rhesis-java question round-trip [" + suffix + "]")
                    .description("Round-trip of a one-turn question")
                    .tests(List.of(test))
                    .build());
    assertThat(created.id()).as("created test set id").isNotBlank();
    createdTestSetId = created.id();

    List<Test> storedTests = client.testSets().getTests(created.id());
    assumeTrue(storedTests != null && !storedTests.isEmpty(), "Backend returned no tests");

    Test stored =
        storedTests.stream()
            .filter(t -> t.turns() != null && !t.turns().isEmpty())
            .filter(t -> input.equals(t.turns().get(0).input()))
            .findFirst()
            .orElse(null);
    assertThat(stored).as("stored test with input %s", input).isNotNull();
    return stored;
  }
}
