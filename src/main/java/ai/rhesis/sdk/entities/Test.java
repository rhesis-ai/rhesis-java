package ai.rhesis.sdk.entities;

import ai.rhesis.sdk.RhesisClient;
import ai.rhesis.sdk.clients.TestClient;
import ai.rhesis.sdk.enums.TestType;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;
import lombok.Builder;

@Builder
public record Test(
    @JsonProperty("id") String id,
    @JsonProperty("test_configuration") TestConfiguration testConfiguration,
    @JsonProperty("requirement")
        @com.fasterxml.jackson.databind.annotation.JsonDeserialize(
            using = NameStringDeserializer.class)
        String requirement,
    @JsonProperty("category")
        @com.fasterxml.jackson.databind.annotation.JsonDeserialize(
            using = NameStringDeserializer.class)
        String category,
    @JsonProperty("topic")
        @com.fasterxml.jackson.databind.annotation.JsonDeserialize(
            using = NameStringDeserializer.class)
        String topic,
    @JsonProperty("test_type") TestType testType,
    @JsonProperty("prompt") Prompt prompt,
    // Bulk create reads "metadata"; POST /tests/ and responses use "test_metadata"
    @JsonProperty("metadata") @JsonAlias("test_metadata") Map<String, Object> metadata,
    @JsonProperty("files") List<String> files)
    implements BaseEntity<Test> {

  @JsonIgnore
  @Override
  public String getEndpointPath() {
    return "/tests";
  }

  // Through the client, which sends metadata the way /tests/ reads it
  @Override
  public Test push() {
    TestClient tests = RhesisClient.getDefault().tests();
    return id() == null ? tests.create(this) : tests.update(this);
  }
}
