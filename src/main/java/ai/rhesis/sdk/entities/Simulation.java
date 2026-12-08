package ai.rhesis.sdk.entities;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

/** Continues the conversation after the last written turn, toward the test's goal. */
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Simulation(
    @JsonProperty("instructions") String instructions,
    @JsonProperty("scenario") String scenario,
    @JsonProperty("min_turns") Integer minTurns,
    @JsonProperty("max_turns") Integer maxTurns) {}
