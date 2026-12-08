package ai.rhesis.sdk.integration;

import static org.assertj.core.api.Assertions.assertThat;

import ai.rhesis.sdk.entities.Prompt;
import ai.rhesis.sdk.entities.Test;
import ai.rhesis.sdk.enums.TestType;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;

/** Hits the real Rhesis backend; skipped if {@code RHESIS_API_KEY} is not set. */
class TestCreateIntegrationTest extends BaseIntegrationTest {

  @org.junit.jupiter.api.Test
  @DisplayName("metadata survives POST and PUT /tests/")
  void metadataSurvivesCreateAndUpdate() {
    String marker = UUID.randomUUID().toString();
    Test created =
        client
            .tests()
            .create(
                Test.builder()
                    .requirement("Reliability")
                    .category("Functionality")
                    .topic("Metadata")
                    .testType(TestType.SINGLE_TURN)
                    .prompt(Prompt.builder().content("Is metadata kept?").build())
                    .metadata(Map.of("marker", marker))
                    .build());
    try {
      assertThat(client.tests().get(created.id()).metadata()).containsEntry("marker", marker);

      client
          .tests()
          .update(Test.builder().id(created.id()).metadata(Map.of("marker", "updated")).build());
      assertThat(client.tests().get(created.id()).metadata()).containsEntry("marker", "updated");
    } finally {
      client.tests().delete(created.id());
    }
  }
}
