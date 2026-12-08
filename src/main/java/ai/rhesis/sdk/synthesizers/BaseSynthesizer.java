package ai.rhesis.sdk.synthesizers;

import ai.rhesis.sdk.RhesisClient;
import ai.rhesis.sdk.entities.Test;
import ai.rhesis.sdk.entities.TestSet;
import ai.rhesis.sdk.models.ChatModelClient;
import ai.rhesis.sdk.models.ChatRequest;
import ai.rhesis.sdk.models.ChatResponse;
import com.hubspot.jinjava.Jinjava;
import com.hubspot.jinjava.loader.ResourceLocator;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public abstract class BaseSynthesizer {
  private static final int MAX_TURNS = 50;
  private static final int DEFAULT_MAX_TURNS = 10;
  private static final String TOPIC_SEPARATOR = " \u203a ";
  // A typed path splits on "\u203a" or " > " only; "/" can be part of a level's name.
  private static final Pattern LEVEL_BREAK = Pattern.compile("\u203a|\\s+>\\s+");

  protected final Jinjava jinjava;
  protected final int batchSize;
  protected final ChatModelClient modelClient;

  public BaseSynthesizer(ChatModelClient modelClient, int batchSize) {
    this.modelClient = modelClient != null ? modelClient : RhesisClient.getDefault().models();
    this.jinjava = new Jinjava();
    this.jinjava.setResourceLocator(
        new ResourceLocator() {
          @Override
          public String getString(
              String fullName,
              java.nio.charset.Charset encoding,
              com.hubspot.jinjava.interpret.JinjavaInterpreter interpreter)
              throws IOException {
            try (InputStream is = getClass().getResourceAsStream("/templates/" + fullName)) {
              if (is == null) throw new IOException("Template not found: " + fullName);
              return new String(is.readAllBytes(), encoding);
            }
          }
        });
    this.batchSize = batchSize;
  }

  public BaseSynthesizer(int batchSize) {
    this(null, batchSize);
  }

  protected String renderTemplate(String templateName, Map<String, Object> context) {
    String templatePath = "/templates/" + templateName;
    try (InputStream is = getClass().getResourceAsStream(templatePath)) {
      if (is == null) {
        throw new IllegalArgumentException("Template not found: " + templatePath);
      }
      String template = new String(is.readAllBytes(), StandardCharsets.UTF_8);
      return jinjava.render(template, context);
    } catch (Exception e) {
      throw new RuntimeException("Failed to render template", e);
    }
  }

  protected List<Test> generateSingleTurnBatch(String renderedPrompt) {
    Map<String, Object> rootSchema = SchemaBuilder.buildSingleTurnSchema();
    ChatRequest request = new ChatRequest(renderedPrompt, 0.7, 4000, rootSchema);
    ChatResponse response = modelClient.chat(request);

    List<Test> tests = new ArrayList<>();
    Map<String, Object> props = response.getProperties();

    if (!props.containsKey("tests")) {
      return tests;
    }

    @SuppressWarnings("unchecked")
    List<Map<String, Object>> flatTests = (List<Map<String, Object>>) props.get("tests");

    for (Map<String, Object> flat : flatTests) {
      String input = text(flat.get("prompt_content"));
      if (input == null) {
        continue; // the platform can't save a turn without input
      }
      tests.add(
          Test.builder()
              .question(input, text(flat.get("prompt_expected_response")))
              .languageCode(text(flat.get("prompt_language_code")))
              .requirement(text(flat.get("requirement")))
              .topic(topicPath(flat.get("category"), flat.get("topic")))
              .build());
    }
    return tests;
  }

  /** A model's answer as text, or null when it left it blank. */
  protected static String text(Object value) {
    return value instanceof String s && !s.isBlank() ? s.strip() : null;
  }

  /** One topic path with the category as its first level ({@code Harmful \u203a Jailbreak}). */
  protected static String topicPath(Object category, Object topic) {
    List<String> levels = new ArrayList<>();
    for (String level : LEVEL_BREAK.split(topic instanceof String s ? s : "")) {
      if (!level.isBlank()) {
        levels.add(level.strip());
      }
    }
    String first = text(category);
    if (first != null && (levels.isEmpty() || !levels.get(0).equals(first))) {
      levels.add(0, first);
    }
    return levels.isEmpty() ? null : String.join(TOPIC_SEPARATOR, levels);
  }

  /** Whether the platform accepts these turn bounds; its default max is 10. */
  protected static boolean validTurnBounds(Integer minTurns, Integer maxTurns) {
    int max = maxTurns != null ? maxTurns : DEFAULT_MAX_TURNS;
    return max >= 1 && max <= MAX_TURNS && (minTurns == null || (minTurns >= 1 && minTurns <= max));
  }

  public abstract TestSet generate(int numTests);
}
