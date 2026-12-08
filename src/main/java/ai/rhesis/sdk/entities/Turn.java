package ai.rhesis.sdk.entities;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Builder;

/** One written user message. With a {@code reply} it is given history: never sent, never judged. */
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Turn(
    @NotBlank @JsonProperty("input") String input,
    // Ids of files already on the platform
    @JsonProperty("files") List<String> files,
    @JsonProperty("reply") String reply,
    @Valid @JsonProperty("expect") Expect expect) {

  /** A turn expecting {@code expectedResponse} as the answer (null for none). */
  public static Turn of(String input, String expectedResponse) {
    Expect expect =
        expectedResponse == null ? null : Expect.builder().response(expectedResponse).build();
    return new Turn(input, null, null, expect);
  }
}
