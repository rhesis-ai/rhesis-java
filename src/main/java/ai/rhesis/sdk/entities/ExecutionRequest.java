package ai.rhesis.sdk.entities;

import ai.rhesis.sdk.enums.ExecutionMode;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;
import lombok.Builder;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ExecutionRequest(
    @JsonProperty("execution_options") ExecutionOptions executionOptions,
    @JsonProperty("metrics") List<Map<String, Object>> metrics) {

  @Builder
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record ExecutionOptions(@JsonProperty("execution_mode") ExecutionMode executionMode) {}

  public static ExecutionRequest forExecution(
      ExecutionMode mode, List<Map<String, Object>> metrics) {
    return ExecutionRequest.builder()
        .executionOptions(ExecutionOptions.builder().executionMode(mode).build())
        .metrics(metrics)
        .build();
  }
}
