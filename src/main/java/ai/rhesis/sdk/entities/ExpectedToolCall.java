package ai.rhesis.sdk.entities;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;
import lombok.Builder;

/** A tool call a test expects: the tool's name, and optionally the arguments that matter. */
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ExpectedToolCall(
    @NotBlank @JsonProperty("name") String name,
    @JsonProperty("arguments") Map<String, Object> arguments) {}
