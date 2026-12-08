package ai.rhesis.sdk.unit.entities;

import static org.assertj.core.api.Assertions.assertThat;

import ai.rhesis.sdk.entities.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class EntityTest {
  private final ObjectMapper mapper = new ObjectMapper();

  @Test
  void testTestSerialization() throws Exception {
    ai.rhesis.sdk.entities.Test test =
        ai.rhesis.sdk.entities.Test.builder()
            .id("test-1")
            .requirement("Requirement1")
            .topic("Category1 \u203a Topic1")
            .question("hello", "hi")
            .languageCode("en")
            .metadata(Map.of("key", "value"))
            .build();

    JsonNode tree = mapper.valueToTree(test);
    assertThat(tree.at("/turns/0/expect/response").asText()).isEqualTo("hi");
    assertThat(tree.has("simulation")).isFalse();
    assertThat(tree.has("files")).isFalse();

    ai.rhesis.sdk.entities.Test parsed =
        mapper.readValue(tree.toString(), ai.rhesis.sdk.entities.Test.class);
    assertThat(parsed).isEqualTo(test);
  }

  @Test
  void testContractShapesRoundTrip() throws Exception {
    // test_shapes.json is the platform's contract fixture (tests/fixtures/ in rhesis-ai/rhesis):
    // every shape must read into Test and write back unchanged.
    JsonNode shapes;
    try (InputStream in = getClass().getResourceAsStream("/test_shapes.json")) {
      shapes = mapper.readTree(in);
    }
    assertThat(shapes.size()).isPositive();
    shapes
        .fields()
        .forEachRemaining(
            shape -> {
              try {
                ai.rhesis.sdk.entities.Test test =
                    mapper.treeToValue(shape.getValue(), ai.rhesis.sdk.entities.Test.class);
                assertThat((JsonNode) mapper.valueToTree(test))
                    .as(shape.getKey())
                    .isEqualTo(shape.getValue());
              } catch (Exception e) {
                throw new AssertionError(shape.getKey(), e);
              }
            });
  }

  @Test
  void testTopicAndRequirementReadFromNestedObjects() throws Exception {
    String json =
        "{\"id\":\"t-1\",\"topic\":{\"name\":\"Safety \u203a Jailbreak\","
            + "\"levels\":[\"Safety\",\"Jailbreak\"]},\"requirement\":{\"name\":\"Refuses\"}}";
    ai.rhesis.sdk.entities.Test parsed = mapper.readValue(json, ai.rhesis.sdk.entities.Test.class);
    assertThat(parsed.topic()).isEqualTo("Safety \u203a Jailbreak");
    assertThat(parsed.requirement()).isEqualTo("Refuses");
  }

  @Test
  void testRequirementSerialization() throws Exception {
    Requirement requirement = new Requirement("req-1", "Req", "Desc", Map.of("key", "val"));
    String json = mapper.writeValueAsString(requirement);
    Requirement parsed = mapper.readValue(json, Requirement.class);
    assertThat(parsed.id()).isEqualTo("req-1");
    assertThat(parsed.name()).isEqualTo("Req");
    assertThat(parsed.description()).isEqualTo("Desc");
    assertThat(parsed.metadata()).containsEntry("key", "val");
  }

  @Test
  void testTopicSerialization() throws Exception {
    Topic topic = new Topic("top-1", "TopicName", "TopicDesc", Map.of());
    String json = mapper.writeValueAsString(topic);
    Topic parsed = mapper.readValue(json, Topic.class);
    assertThat(parsed.id()).isEqualTo("top-1");
    assertThat(parsed.name()).isEqualTo("TopicName");
  }

  @Test
  void testTestMetadataAliasFromTestMetadata() throws Exception {
    // Regression guard: the backend returns test.metadata under the JSON key
    // "test_metadata" (renamed to avoid SQLAlchemy's reserved Model.metadata).
    // Test.metadata is annotated with @JsonAlias("test_metadata") so this round-trips.
    String json = "{\"id\":\"t-1\",\"requirement\":\"b\",\"test_metadata\":{\"k\":\"v\",\"n\":42}}";
    ai.rhesis.sdk.entities.Test parsed = mapper.readValue(json, ai.rhesis.sdk.entities.Test.class);
    assertThat(parsed.metadata())
        .as("test_metadata should be deserialized into metadata via @JsonAlias")
        .isNotNull()
        .containsEntry("k", "v")
        .containsEntry("n", 42);
  }

  @Test
  void testTestMetadataAliasFromMetadata() throws Exception {
    // Canonical name "metadata" must still deserialize correctly.
    String json = "{\"id\":\"t-1\",\"metadata\":{\"k\":\"v\"}}";
    ai.rhesis.sdk.entities.Test parsed = mapper.readValue(json, ai.rhesis.sdk.entities.Test.class);
    assertThat(parsed.metadata()).isNotNull().containsEntry("k", "v");
  }

  @Test
  void testTestSetSerialization() throws Exception {
    TestSet testSet =
        TestSet.builder().id("ts-1").name("TestSet 1").description("Desc").tests(List.of()).build();
    String json = mapper.writeValueAsString(testSet);
    TestSet parsed = mapper.readValue(json, TestSet.class);
    assertThat(parsed.id()).isEqualTo("ts-1");
    assertThat(parsed.name()).isEqualTo("TestSet 1");
  }

  @Test
  void testBaseEntityMethods() throws Exception {
    Requirement requirement = new Requirement("req-1", "Req", "Desc", Map.of("key", "val"));

    // Test toMap
    Map<String, Object> map = requirement.toMap();
    assertThat(map).containsEntry("id", "req-1");
    assertThat(map).containsEntry("name", "Req");

    // Test toJson
    String json = requirement.toJson();
    assertThat(json).contains("\"id\":\"req-1\"");

    // Test getEndpointPath
    assertThat(requirement.getEndpointPath()).isEqualTo("/requirements");
  }

  @Test
  void testStatusSerialization() throws Exception {
    Status status = new Status("status-1", "Passed", "Test passed");
    String json = mapper.writeValueAsString(status);
    Status parsed = mapper.readValue(json, Status.class);
    assertThat(parsed.id()).isEqualTo("status-1");
    assertThat(parsed.name()).isEqualTo("Passed");
  }

  @Test
  void testTestRunSerialization() throws Exception {
    TestRun testRun =
        TestRun.builder()
            .id("run-1")
            .testSetId("ts-1")
            .name("My Run")
            .userId("user-1")
            .organizationId("org-1")
            .status("Completed")
            .attributes(Map.of("k", "v"))
            .ownerId("owner-1")
            .assigneeId("assignee-1")
            .build();
    String json = mapper.writeValueAsString(testRun);
    TestRun parsed = mapper.readValue(json, TestRun.class);
    assertThat(parsed.id()).isEqualTo("run-1");
    assertThat(parsed.name()).isEqualTo("My Run");
    assertThat(parsed.status()).isEqualTo("Completed");
    assertThat(parsed.testSetId()).isEqualTo("ts-1");
  }

  @Test
  void testTestResultSerialization() throws Exception {
    Status status =
        Status.builder().id("status-1").name("Passed").description("Test passed").build();
    TestResult result =
        TestResult.builder()
            .id("res-1")
            .testRunId("run-1")
            .testId("test-1")
            .statusId("status-1")
            .status(status)
            .testOutput(Map.of("out", "val"))
            .testMetrics(Map.of("score", 1.0))
            .testReviews(Map.of("rev", "good"))
            .build();
    String json = mapper.writeValueAsString(result);
    TestResult parsed = mapper.readValue(json, TestResult.class);
    assertThat(parsed.id()).isEqualTo("res-1");
    assertThat(parsed.status().name()).isEqualTo("Passed");
    assertThat(parsed.testMetrics()).containsEntry("score", 1.0);
  }

  @Test
  void testFileSerialization() throws Exception {
    File file = new File("file-1", "test.txt", "text/plain", 100, "Desc", "ent-1", "TestRun", 0);
    String json = mapper.writeValueAsString(file);
    File parsed = mapper.readValue(json, File.class);
    assertThat(parsed.id()).isEqualTo("file-1");
    assertThat(parsed.filename()).isEqualTo("test.txt");
    assertThat(parsed.contentType()).isEqualTo("text/plain");
    assertThat(parsed.sizeBytes()).isEqualTo(100);
  }
}
