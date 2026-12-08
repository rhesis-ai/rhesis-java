package ai.rhesis.sdk.entities;

import ai.rhesis.sdk.RhesisClient;
import ai.rhesis.sdk.clients.TestClient;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.Builder;

/** A test needs at least one turn or a simulation, and a simulation needs {@code expect.goal}. */
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Test(
    @JsonProperty("id") String id,
    // A path whose first level is the category, e.g. "Safety \u203a Jailbreak"
    @JsonProperty("topic") @JsonDeserialize(using = NameStringDeserializer.class) String topic,
    @JsonProperty("requirement") @JsonDeserialize(using = NameStringDeserializer.class)
        String requirement,
    @JsonProperty("turns") List<@Valid Turn> turns,
    @Valid @JsonProperty("simulation") Simulation simulation,
    @Valid @JsonProperty("expect") Expect expect,
    @JsonProperty("metrics") List<@Valid TestMetric> metrics,
    // Bulk create reads "metadata"; POST /tests/ and responses use "test_metadata"
    @JsonProperty("metadata") @JsonAlias("test_metadata") Map<String, Object> metadata,
    @JsonProperty("test_parameters") Map<String, Object> testParameters,
    // "document", "trace", "probe" or "import"; null for a test written by hand or generated
    @JsonProperty("origin") String origin,
    @JsonProperty("language_code") String languageCode,
    // Local paths, uploaded after the test is created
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

  public static class TestBuilder {
    /** A one-turn question; {@code expectedResponse} may be null. */
    public TestBuilder question(String input, String expectedResponse) {
      return turns(List.of(Turn.of(input, expectedResponse)));
    }
  }
}
