package ai.rhesis.sdk.entities;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.Builder;

/**
 * What metrics compare with. {@code response} goes on a turn; goal and restrictions on the test.
 */
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Expect(
    @JsonProperty("response") String response,
    @JsonProperty("tool_calls") List<@Valid ExpectedToolCall> toolCalls,
    @JsonProperty("goal") String goal,
    @JsonProperty("restrictions") String restrictions,
    @JsonProperty("contract") Map<String, Object> contract) {}
