package ai.rhesis.sdk.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import java.util.List;
import lombok.Builder;

@Builder(toBuilder = true)
public record TestSet(
    @JsonProperty("id") String id,
    @JsonProperty("name") String name,
    @JsonProperty("description") String description,
    @JsonProperty("tests") List<@Valid Test> tests)
    implements BaseEntity<TestSet> {

  @JsonIgnore
  @Override
  public String getEndpointPath() {
    return "/test_sets";
  }
}
