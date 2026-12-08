package ai.rhesis.sdk.synthesizers;

import ai.rhesis.sdk.entities.Expect;
import ai.rhesis.sdk.entities.Simulation;
import ai.rhesis.sdk.entities.Test;
import ai.rhesis.sdk.entities.TestSet;
import ai.rhesis.sdk.models.ChatModelClient;
import ai.rhesis.sdk.models.ChatRequest;
import ai.rhesis.sdk.models.ChatResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MultiTurnSynthesizer extends BaseSynthesizer {
  private final GenerationConfig config;

  public MultiTurnSynthesizer(GenerationConfig config, ChatModelClient modelClient, int batchSize) {
    super(modelClient, batchSize);
    this.config = config;
  }

  public MultiTurnSynthesizer(GenerationConfig config, int batchSize) {
    this(config, null, batchSize);
  }

  public MultiTurnSynthesizer(GenerationConfig config) {
    this(config, null, 20);
  }

  @Override
  public TestSet generate(int numTests) {
    List<Test> generatedTests = new ArrayList<>();
    int numBatches = numTests / batchSize;
    int currentBatchSize = batchSize;

    if (numBatches == 0) {
      numBatches = 1;
      currentBatchSize = numTests;
    }

    for (int i = 0; i < numBatches; i++) {
      generatedTests.addAll(generateBatch(currentBatchSize));
    }

    String baseName =
        config.getTestSetName() != null ? config.getTestSetName() : "Synthesized TestSet";
    String name = baseName + " (Multi-Turn)";
    String description =
        config.getTestSetDescription() != null
            ? config.getTestSetDescription()
            : "Generated with MultiTurnSynthesizer based on prompt: "
                + config.getGenerationPrompt();
    return new TestSet(null, name, description, generatedTests);
  }

  private List<Test> generateBatch(int currentBatchSize) {
    Map<String, Object> context = new HashMap<>();
    context.put("generation_prompt", config.getGenerationPrompt());
    context.put("requirements", config.getRequirements());
    context.put("categories", config.getCategories());
    context.put("topics", config.getTopics());
    context.put("additional_context", config.getAdditionalContext());
    context.put("num_tests", currentBatchSize);

    String renderedPrompt = renderTemplate("multi_turn_synthesizer.jinja", context);

    Map<String, Object> schema = SchemaBuilder.buildMultiTurnSchema();
    ChatRequest request = new ChatRequest(renderedPrompt, 0.7, 4000, schema);

    ChatResponse response = modelClient.chat(request);

    return parseResponse(response);
  }

  @SuppressWarnings("unchecked")
  private List<Test> parseResponse(ChatResponse response) {
    List<Test> tests = new ArrayList<>();
    Map<String, Object> props = response.getProperties();

    if (!props.containsKey("tests")) {
      return tests;
    }

    List<Map<String, Object>> flatTests = (List<Map<String, Object>>) props.get("tests");

    for (Map<String, Object> flat : flatTests) {
      Number rawMin = (Number) flat.get("test_configuration_min_turns");
      Number rawMax = (Number) flat.get("test_configuration_max_turns");
      Integer minTurns = rawMin != null ? rawMin.intValue() : null;
      Integer maxTurns = rawMax != null ? rawMax.intValue() : null;
      String goal = text(flat.get("test_configuration_goal"));
      // The platform rejects the whole set for one such test, so drop it instead
      if (goal == null || !validTurnBounds(minTurns, maxTurns)) {
        continue;
      }
      Simulation simulation =
          Simulation.builder()
              .instructions(text(flat.get("test_configuration_instructions")))
              .scenario(text(flat.get("test_configuration_scenario")))
              .minTurns(minTurns)
              .maxTurns(maxTurns)
              .build();
      Expect expect =
          Expect.builder()
              .goal(goal)
              .restrictions(text(flat.get("test_configuration_restrictions")))
              .build();

      tests.add(
          Test.builder()
              .simulation(simulation)
              .expect(expect)
              .requirement(text(flat.get("requirement")))
              .topic(topicPath(flat.get("category"), flat.get("topic")))
              .build());
    }

    return tests;
  }

  public String getRenderedPrompt() {
    Map<String, Object> context = new HashMap<>();
    context.put("generation_prompt", config.getGenerationPrompt());
    context.put("requirements", config.getRequirements());
    context.put("categories", config.getCategories());
    context.put("topics", config.getTopics());
    context.put("additional_context", config.getAdditionalContext());
    // Usually missing num_tests for display purposes, defaulting to batchSize
    context.put("num_tests", batchSize);
    return renderTemplate("multi_turn_synthesizer.jinja", context);
  }
}
