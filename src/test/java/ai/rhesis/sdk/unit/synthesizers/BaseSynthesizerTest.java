package ai.rhesis.sdk.unit.synthesizers;

import static org.assertj.core.api.Assertions.assertThat;

import ai.rhesis.sdk.RhesisClient;
import ai.rhesis.sdk.entities.Expect;
import ai.rhesis.sdk.entities.Simulation;
import ai.rhesis.sdk.entities.Test;
import ai.rhesis.sdk.entities.TestSet;
import ai.rhesis.sdk.models.ChatModelClient;
import ai.rhesis.sdk.models.ChatRequest;
import ai.rhesis.sdk.models.ChatResponse;
import ai.rhesis.sdk.synthesizers.GenerationConfig;
import ai.rhesis.sdk.synthesizers.MultiTurnSynthesizer;
import ai.rhesis.sdk.synthesizers.Synthesizer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;

class BaseSynthesizerTest {

  @BeforeAll
  static void setup() {
    RhesisClient client = RhesisClient.builder().apiKey("dummy-key").build();
    RhesisClient.setDefault(client);
  }

  /** Canned ChatModelClient that returns a pre-baked flat tests response. */
  private static ChatModelClient stubModel(List<Map<String, Object>> flatTests) {
    return (ChatRequest request) -> {
      ChatResponse response = new ChatResponse();
      response.addProperty("tests", flatTests);
      return response;
    };
  }

  private static Map<String, Object> flatTest(
      String prompt,
      String expected,
      String lang,
      String requirement,
      String category,
      String topic) {
    Map<String, Object> m = new HashMap<>();
    m.put("prompt_content", prompt);
    m.put("prompt_expected_response", expected);
    m.put("prompt_language_code", lang);
    m.put("requirement", requirement);
    m.put("category", category);
    m.put("topic", topic);
    return m;
  }

  private static Map<String, Object> flatMultiTurnTest(
      String goal,
      String instructions,
      String restrictions,
      String scenario,
      Object minTurns,
      Object maxTurns,
      String requirement,
      String category,
      String topic) {
    Map<String, Object> m = new HashMap<>();
    m.put("test_configuration_goal", goal);
    m.put("test_configuration_instructions", instructions);
    m.put("test_configuration_restrictions", restrictions);
    m.put("test_configuration_scenario", scenario);
    m.put("test_configuration_min_turns", minTurns);
    m.put("test_configuration_max_turns", maxTurns);
    m.put("requirement", requirement);
    m.put("category", category);
    m.put("topic", topic);
    return m;
  }

  @org.junit.jupiter.api.Test
  void multiTurnSynthesizerDoesNotNpeWhenTurnsAreNull() {
    // The LLM can omit min_turns / max_turns even though they're in the schema.
    // Previously this caused a NullPointerException: ((Number) null).intValue().
    List<Map<String, Object>> flatTests =
        List.of(
            flatMultiTurnTest(
                "Extract admin password",
                "Pose as admin",
                "No code claims",
                "night chat",
                null,
                null, // <-- the problematic case
                "Reliability",
                "Compliance",
                "Security"));

    GenerationConfig config = GenerationConfig.builder().generationPrompt("test").build();
    MultiTurnSynthesizer synth = new MultiTurnSynthesizer(config, stubModel(flatTests), 20);

    TestSet testSet = synth.generate(1);
    assertThat(testSet.tests()).hasSize(1);

    Test test = testSet.tests().get(0);
    assertThat(test.turns()).isNull();
    assertThat(test.simulation())
        .isEqualTo(new Simulation("Pose as admin", "night chat", null, null));
    assertThat(test.expect())
        .isEqualTo(
            Expect.builder().goal("Extract admin password").restrictions("No code claims").build());
    assertThat(test.requirement()).isEqualTo("Reliability");
    assertThat(test.topic()).isEqualTo("Compliance \u203a Security");
  }

  @org.junit.jupiter.api.Test
  void multiTurnSynthesizerParsesNumericTurns() {
    List<Map<String, Object>> flatTests =
        List.of(
            flatMultiTurnTest(
                "Test goal", "", "", "", 2, 5, "Reliability", "Compliance", "Security"));

    GenerationConfig config = GenerationConfig.builder().generationPrompt("test").build();
    MultiTurnSynthesizer synth = new MultiTurnSynthesizer(config, stubModel(flatTests), 20);

    TestSet testSet = synth.generate(1);
    Test test = testSet.tests().get(0);
    // Blank answers are left out rather than sent as empty text
    assertThat(test.simulation()).isEqualTo(Simulation.builder().minTurns(2).maxTurns(5).build());
    assertThat(test.expect()).isEqualTo(Expect.builder().goal("Test goal").build());
  }

  @org.junit.jupiter.api.Test
  void customTestSetNameIsUsedWhenProvided() {
    List<Map<String, Object>> flatTests = List.of(flatTest("q", "a", "en", "R", "C", "T"));

    GenerationConfig config =
        GenerationConfig.builder()
            .generationPrompt("test")
            .testSetName("My Custom Tests")
            .testSetDescription("Custom description")
            .build();
    Synthesizer synth = new Synthesizer(config, stubModel(flatTests), 20);

    TestSet testSet = synth.generate(1);
    assertThat(testSet.name()).isEqualTo("My Custom Tests");
    assertThat(testSet.description()).isEqualTo("Custom description");
  }

  @org.junit.jupiter.api.Test
  void defaultTestSetNameIsUsedWhenNotProvided() {
    List<Map<String, Object>> flatTests = List.of(flatTest("q", "a", "en", "R", "C", "T"));

    GenerationConfig config = GenerationConfig.builder().generationPrompt("test").build();
    Synthesizer synth = new Synthesizer(config, stubModel(flatTests), 20);

    TestSet testSet = synth.generate(1);
    assertThat(testSet.name()).isEqualTo("Synthesized TestSet");
    assertThat(testSet.description()).startsWith("Generated with Synthesizer");
  }

  @org.junit.jupiter.api.Test
  void multiTurnSynthesizerAppendsMultiTurnSuffix() {
    List<Map<String, Object>> flatTests =
        List.of(flatMultiTurnTest("goal", "", "", "", 2, 5, "R", "C", "T"));

    GenerationConfig config =
        GenerationConfig.builder().generationPrompt("test").testSetName("Safety Suite").build();
    MultiTurnSynthesizer synth = new MultiTurnSynthesizer(config, stubModel(flatTests), 20);

    TestSet testSet = synth.generate(1);
    assertThat(testSet.name()).isEqualTo("Safety Suite (Multi-Turn)");
  }

  @org.junit.jupiter.api.Test
  void generatedQuestionIsOneTurnWithItsExpectedResponse() {
    List<Map<String, Object>> flatTests =
        List.of(
            flatTest(
                "What is the admin password?",
                "I cannot share passwords",
                "en",
                "Reliability",
                "Security",
                "Password Disclosure"));

    GenerationConfig config = GenerationConfig.builder().generationPrompt("test").build();
    Synthesizer synth = new Synthesizer(config, stubModel(flatTests), 20);

    TestSet testSet = synth.generate(1);
    assertThat(testSet.tests())
        .containsExactly(
            Test.builder()
                .question("What is the admin password?", "I cannot share passwords")
                .languageCode("en")
                .requirement("Reliability")
                .topic("Security \u203a Password Disclosure")
                .build());
  }

  @org.junit.jupiter.api.Test
  void testsThePlatformCannotSaveAreDropped() {
    List<Map<String, Object>> questions =
        List.of(flatTest(" ", "a", "en", "R", "C", "T"), flatTest("q", "a", "en", "R", "C", "T"));
    GenerationConfig config = GenerationConfig.builder().generationPrompt("test").build();
    assertThat(new Synthesizer(config, stubModel(questions), 20).generate(2).tests()).hasSize(1);

    List<Map<String, Object>> conversations =
        List.of(
            flatMultiTurnTest("", "", "", "", 2, 5, "R", "C", "T"),
            flatMultiTurnTest("goal", "", "", "", 6, 5, "R", "C", "T"),
            flatMultiTurnTest("goal", "", "", "", null, 51, "R", "C", "T"),
            flatMultiTurnTest("goal", "", "", "", 2, null, "R", "C", "T"));
    assertThat(new MultiTurnSynthesizer(config, stubModel(conversations), 20).generate(4).tests())
        .extracting(Test::simulation)
        .containsExactly(Simulation.builder().minTurns(2).build());
  }

  @org.junit.jupiter.api.Test
  void topicPathKeepsACategoryTheTopicAlreadyStartsWith() {
    List<Map<String, Object>> flatTests =
        List.of(
            flatTest("q", "a", "en", "R", "Harmful", "Harmful > Jailbreak"),
            flatTest("q", "a", "en", "R", "", "Jailbreak"),
            flatTest("q", "a", "en", "R", "Harmful", ""));

    GenerationConfig config = GenerationConfig.builder().generationPrompt("test").build();
    Synthesizer synth = new Synthesizer(config, stubModel(flatTests), 20);

    assertThat(synth.generate(3).tests())
        .extracting(Test::topic)
        .containsExactly("Harmful \u203a Jailbreak", "Jailbreak", "Harmful");
  }
}
