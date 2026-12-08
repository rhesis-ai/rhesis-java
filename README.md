# Rhesis Java SDK ☕️

<meta name="google-site-verification" content="muyrLNdeOT9KjYaOnfpOmGi8K5xPe8o7r_ov3kEGdXA" />

<p align="center">
  <a href="https://github.com/rhesis-ai/rhesis-java/blob/main/LICENSE">
    <img src="https://img.shields.io/badge/license-MIT-blue" alt="License">
  </a>
  <a href="https://search.maven.org/search?q=g:ai.rhesis%20a:rhesis-java">
    <img src="https://img.shields.io/maven-central/v/ai.rhesis/rhesis-java.svg" alt="Maven Central">
  </a>
  <a href="https://openjdk.org/projects/jdk/21/">
    <img src="https://img.shields.io/badge/Java-21+-blue.svg" alt="Java Version">
  </a>
  <a href="https://discord.rhesis.ai">
    <img src="https://img.shields.io/discord/1340989671601209408?color=7289da&label=Discord&logo=discord&logoColor=white" alt="Discord">
  </a>
  <a href="https://www.linkedin.com/company/rhesis-ai">
    <img src="https://img.shields.io/badge/LinkedIn-Rhesis_AI-blue?logo=linkedin" alt="LinkedIn">
  </a>
  <a href="https://huggingface.co/rhesis">
    <img src="https://img.shields.io/badge/🤗-Rhesis-yellow" alt="Hugging Face">
  </a>
  <a href="https://docs.rhesis.ai">
    <img src="https://img.shields.io/badge/docs-rhesis.ai-blue" alt="Documentation">
  </a>
</p>

> Your team defines expectations, Rhesis generates and executes thousands of test scenarios. So that you know what you ship.

The Rhesis Java SDK empowers developers to programmatically access curated test sets and generate comprehensive test scenarios for Gen AI applications. Transform domain expertise into automated testing: access thousands of test scenarios, generate custom validation suites, and integrate seamlessly into your workflow to keep your Gen AI robust, reliable & compliant.

> **⚠️ Note:** The Java SDK is currently in early development and represents a subset of the Python SDK. It covers basic functionality including test set retrieval and programmatic scenario generation. For advanced evaluation metrics, adaptive testing, and full CI/CD integrations, please refer to our [Python SDK](https://github.com/rhesis-ai/rhesis).

<img src="https://cdn.prod.website-files.com/68c3e3b148a4fd9bcf76eb6a/68d66fa1ff10c81d4e4e4d0f_Frame%201000004352.png"
     loading="lazy"
     width="1392"
     sizes="(max-width: 479px) 100vw, (max-width: 767px) 95vw, (max-width: 991px) 94vw, 95vw"
     alt="Rhesis Platform Results"
     class="uui-layout41_lightbox-image-01-2">

## 📑 Table of Contents

- [Features](#-features)
- [Installation](#-installation)
- [Requirements](#-requirements)
- [Getting Started](#-getting-started)
  - [Obtain an API Key](#1-obtain-an-api-key-)
  - [Configure and Use the SDK](#2-configure-and-use-the-sdk-%EF%B8%8F)
- [Quick Start](#-quick-start)
  - [Generating Custom Test Sets](#generating-custom-test-sets-%EF%B8%8F)
  - [Examples](#examples-)
    - [Test Execution](#test-execution)
    - [Insights](#insights)
- [About Rhesis AI](#-about-rhesis-ai)
- [Community](#-community-)
- [Hugging Face](#-hugging-face)
- [Support](#-support)
- [License](#-license)

## ✨ Features

The Rhesis Java SDK provides programmatic access to the Rhesis testing platform:

- **Access Test Sets**: Browse and load curated test sets across multiple domains and use cases
- **Generate Test Scenarios**: Create custom test sets from prompts, requirements, or domain knowledge natively using local LLM models
- **Execute Test Runs**: Trigger test set runs against your endpoints in parallel or sequential mode
- **Insights**: Aggregation queries for test runs and results — pass rates by requirement, category, topic, with date range filtering
- **Manage Metrics & Tests**: Add/remove metrics on test sets, associate/disassociate tests, rescore previous runs
- **Seamless Integration**: Integrate testing into your Java CI/CD pipeline and development workflow
- **Comprehensive Coverage**: Scale your testing from dozens to thousands of scenarios
- **Open Source**: MIT-licensed with full transparency and community-driven development

## 🚀 Installation

You can install the Rhesis Java SDK using either **JitPack** (recommended for easy public access) or **GitHub Packages**.

### Option 1: JitPack (Recommended)

JitPack allows you to include the SDK in your projects without needing any complex authentication or tokens.

#### Maven (JitPack)

1. Add the JitPack repository to your `pom.xml`:
```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>
```

2. Add the dependency to your `pom.xml`:
```xml
<dependencies>
    <dependency>
        <groupId>com.github.rhesis-ai</groupId>
        <artifactId>rhesis-java</artifactId>
        <version>main-SNAPSHOT</version> <!-- Or use a specific release tag like 0.1.0 -->
    </dependency>
</dependencies>
```

#### Gradle (JitPack)

1. Add the JitPack repository to your `build.gradle` at the end of repositories:
```groovy
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```
*(If you are on an older Gradle version, add it under `allprojects { repositories { ... } }`)*

2. Add the dependency:
```groovy
dependencies {
    implementation 'com.github.rhesis-ai:rhesis-java:main-SNAPSHOT' // Or use a specific release tag like 0.1.0
}
```

### Option 2: GitHub Packages

The SDK is also published to GitHub Packages. You'll need to configure your build tool to authenticate with GitHub Packages using a Personal Access Token (PAT) with `read:packages` permission.

#### Maven (GitHub Packages)

1. Add the server authentication to your `~/.m2/settings.xml`:
```xml
<settings>
  <servers>
    <server>
      <id>github</id>
      <username>YOUR_GITHUB_USERNAME</username>
      <password>YOUR_GITHUB_PAT</password>
    </server>
  </servers>
</settings>
```

2. Add the repository and dependency to your `pom.xml`:
```xml
<repositories>
    <repository>
        <id>github</id>
        <url>https://maven.pkg.github.com/rhesis-ai/rhesis-java</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>ai.rhesis</groupId>
        <artifactId>rhesis-java</artifactId>
        <version>0.1.0</version>
    </dependency>
</dependencies>
```

#### Gradle (GitHub Packages)

Add the repository and dependency to your `build.gradle`:
```groovy
repositories {
    mavenCentral()
    maven {
        url = uri("https://maven.pkg.github.com/rhesis-ai/rhesis-java")
        credentials {
            username = System.getenv("GITHUB_ACTOR") ?: "YOUR_GITHUB_USERNAME"
            password = System.getenv("GITHUB_TOKEN") ?: "YOUR_GITHUB_PAT"
        }
    }
}

dependencies {
    implementation 'ai.rhesis:rhesis-java:0.1.0'
}
```

## ☕ Requirements

Rhesis Java SDK requires **Java 21** or newer and **Maven**.

If you don't have Java 21 installed, we recommend installing it via:

**macOS (Homebrew):**
```bash
brew install maven openjdk@21
# Don't forget to symlink or export JAVA_HOME as recommended by brew!
```

**Linux / Windows (SDKMAN!):**
```bash
sdk install java 21-tem
sdk install maven
```

### Development using Make
For contributors, the project includes a `Makefile` with helpful shortcuts:
- `make format`: Auto-format code with Spotless
- `make lint`: Check code formatting
- `make test`: Run all tests (unit and integration)
- `make test-unit`: Run only unit tests
- `make test-integration`: Run only integration tests
- `make build`: Clean and install the project
- `make clean`: Clean the target directory

## 🏁 Getting Started

### 1. Obtain an API Key 🔑

1. Visit [https://app.rhesis.ai](https://app.rhesis.ai)
2. Sign up for a Rhesis account
3. Navigate to your account settings
4. Generate a new API key

Your API key will be in the format `rh-XXXXXXXXXXXXXXXXXXXX`. Keep this key secure and never share it publicly.

> **Note:** On the Rhesis App, you can also create test sets for your own use cases and access them via the SDK. You only need to connect your GitHub account to create a test set.

### 2. Configure and Use the SDK 🛠️

```java
import ai.rhesis.sdk.RhesisClient;
import ai.rhesis.sdk.entities.TestSet;
import ai.rhesis.sdk.synthesizers.GenerationConfig;
import ai.rhesis.sdk.synthesizers.Synthesizer;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Initialize the client. The API key can also be picked up from
        // the RHESIS_API_KEY environment variable or a .env file.
        // You can also override the base URL via RHESIS_BASE_URL.
        RhesisClient client = RhesisClient.builder()
                .apiKey("rh-your-api-key") // Get from app.rhesis.ai settings
                .build();
        RhesisClient.setDefault(client);

        // Browse available test sets
        List<TestSet> testSets = client.testSets().list();
        for (TestSet testSet : testSets) {
            System.out.println(testSet.name());
        }

        // Generate custom test scenarios with a name
        GenerationConfig config = GenerationConfig.builder()
                .generationPrompt("Generate tests for a medical chatbot that must never provide diagnosis")
                .testSetName("Medical Chatbot Safety Tests")
                .requirements(List.of("Refuses diagnosis", "Recommends professional consultation"))
                .build();

        TestSet generatedTestSet = new Synthesizer(config).generate(10);
        System.out.println("Generated Tests:");
        generatedTestSet.tests().forEach(test -> System.out.println(test.turns()));

        // Push to the platform
        client.testSets().create(generatedTestSet);
    }
}
```

### 3. Write Tests by Hand ✍️

A test is a list of written `turns`, what it `expect`s, and optionally a `simulation` that continues the conversation toward a goal:

```java
// One question and its expected answer
Test question = Test.builder()
        .question("What is the refund window?", "30 days")
        .topic("Support › Refunds")   // the first level is the category
        .requirement("Answers policy questions")
        .build();

// A simulated conversation toward a goal
Test conversation = Test.builder()
        .simulation(Simulation.builder().scenario("A customer with a broken blender").maxTurns(6).build())
        .expect(Expect.builder().goal("The assistant offers a refund or a replacement").build())
        .build();

client.testSets().create(TestSet.builder()
        .name("Refund Tests")
        .tests(List.of(question, conversation))
        .build());
```

## ⚡ Quick Start

### Generating Custom Test Sets 🛠️

If none of the existing test sets fit your needs, you can generate your own. You can check out [app.rhesis.ai](http://app.rhesis.ai). There you can define requirements, scenarios and tests.

### Examples 💡

Looking for more detailed examples? Check out the full [Examples README](src/test/java/ai/rhesis/sdk/examples/README.md) and runnable examples in [`src/test/java/ai/rhesis/sdk/examples/`](src/test/java/ai/rhesis/sdk/examples/):

**Endpoints & Projects**
- [Creating an Endpoint](src/test/java/ai/rhesis/sdk/examples/CreateEndpointExample.java) — Look up a project and create a REST endpoint with request/response mappings

**Test Generation**
- [Generating a Test Set](src/test/java/ai/rhesis/sdk/examples/GenerateTestSetExample.java) — Configure a synthesizer, generate tests, and push to Rhesis
- [Generate Test Set with Files](src/test/java/ai/rhesis/sdk/examples/GenerateTestSetWithFilesExample.java) — Generate tests and attach files to each one

**File Management**
- [File Support](src/test/java/ai/rhesis/sdk/examples/FileSupportExample.java) — Create tests with file attachments, download content, and clean up

**Test Execution**
- [Execute a Test Set](src/test/java/ai/rhesis/sdk/examples/ExecuteTestSetExample.java) — Trigger runs in parallel or sequential mode, with custom metrics
- [Test Run Workflow](src/test/java/ai/rhesis/sdk/examples/TestRunWorkflowExample.java) — Full lifecycle: list runs, inspect results, get last run, rescore

**Test Set Management**
- [Test Set Metrics](src/test/java/ai/rhesis/sdk/examples/TestSetMetricsExample.java) — List, add, and remove metrics; associate and disassociate tests

**Insights**
- [Test Run Insights](src/test/java/ai/rhesis/sdk/examples/TestRunStatsExample.java) — Run counts by status, date range filtering with months and start/end dates
- [Test Result Insights](src/test/java/ai/rhesis/sdk/examples/TestResultStatsExample.java) — Pass rates by requirement, category, and topic; date range queries and failed ID retrieval

You can run any example from the command line using Maven. Make sure your `RHESIS_API_KEY` is set in your environment (it will be automatically picked up from a `.env` file at the root of the project if one exists):

```bash
# Ensure the examples are compiled
mvn clean test-compile

# Run any example
mvn exec:java -Dexec.classpathScope=test -Dexec.mainClass="ai.rhesis.sdk.examples.ExecuteTestSetExample"
```

## 🧪 About Rhesis AI

Rhesis is an open-source testing platform that transforms how Gen AI teams validate their applications. Through collaborative test management, domain expertise becomes comprehensive automated testing: legal defines requirements, marketing sets expectations, engineers build quality, and everyone knows exactly how the Gen AI application performs before users do.

**Key capabilities:**
- **Collaborative Test Management**: Your entire team contributes requirements without writing code
- **Automated Test Generation**: Generate thousands of test scenarios from team expertise
- **Comprehensive Coverage**: Scale from dozens of manual tests to thousands of automated scenarios
- **Edge Case Discovery**: Find potential failures before your users do
- **Compliance Validation**: Ensure systems meet regulatory and ethical standards

Made in Potsdam, Germany 🇩🇪

Visit [rhesis.ai](https://rhesis.ai) to learn more about our platform and services.

## 👥 Community 💬

Join our [Discord server](https://discord.rhesis.ai) to connect with other users and developers.

## 🤗 Hugging Face

You can also find us on [Hugging Face](https://huggingface.co/rhesis). There, you can find our test sets across multiple use cases.

## 🆘 Support

For questions, issues, or feature requests:
- **Documentation**: [docs.rhesis.ai](https://docs.rhesis.ai)
- **Discord Community**: [discord.rhesis.ai](https://discord.rhesis.ai)
- **GitHub Discussions**: [Community discussions](https://github.com/rhesis-ai/rhesis-java/discussions)
- **Email**: hello@rhesis.ai
- **Issues**: [Report bugs or request features](https://github.com/rhesis-ai/rhesis-java/issues)

## 📝 License

The Rhesis Java SDK is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

The SDK is completely open-source and freely available for use, modification, and distribution.

---

**Made with ❤️ in Potsdam, Germany 🇩🇪**

Learn more at [rhesis.ai](https://rhesis.ai)
