package ai.rhesis.sdk.entities;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import lombok.Builder;

/** A metric that belongs to one test. {@code target} is what it judges, e.g. {@code on: turn}. */
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record TestMetric(
    // Assigned by the platform when left out
    @JsonProperty("id") String id,
    @NotBlank @JsonProperty("name") String name,
    @NotBlank @JsonProperty("class_name") String className,
    @JsonProperty("backend") String backend,
    @JsonProperty("description") String description,
    @JsonProperty("score_type") String scoreType,
    @JsonProperty("metric_type") String metricType,
    @JsonProperty("explanation") String explanation,
    @JsonProperty("requires_ground_truth") Boolean requiresGroundTruth,
    @JsonProperty("requires_context") Boolean requiresContext,
    @JsonProperty("threshold") Double threshold,
    @JsonProperty("threshold_operator") String thresholdOperator,
    @JsonProperty("min_score") Double minScore,
    @JsonProperty("max_score") Double maxScore,
    @JsonProperty("categories") List<String> categories,
    @JsonProperty("passing_categories") List<String> passingCategories,
    @JsonProperty("reference_score") String referenceScore,
    @JsonProperty("evaluation_prompt") String evaluationPrompt,
    @JsonProperty("evaluation_steps") String evaluationSteps,
    @JsonProperty("reasoning") String reasoning,
    @JsonProperty("evaluation_examples") String evaluationExamples,
    @JsonProperty("parameters") Map<String, Object> parameters,
    @JsonProperty("target") Map<String, Object> target) {}
