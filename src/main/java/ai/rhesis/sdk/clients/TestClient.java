package ai.rhesis.sdk.clients;

import ai.rhesis.sdk.entities.File;
import ai.rhesis.sdk.entities.Test;
import ai.rhesis.sdk.http.InternalHttpClient;
import ai.rhesis.sdk.models.FileUpload;
import com.fasterxml.jackson.core.type.TypeReference;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class TestClient {
  private final InternalHttpClient httpClient;

  public TestClient(InternalHttpClient httpClient) {
    this.httpClient = httpClient;
  }

  public Test get(String id) {
    return httpClient.get("/tests/" + id, Test.class);
  }

  public List<Test> list() {
    return httpClient.get("/tests/", new TypeReference<List<Test>>() {});
  }

  public Test create(Test test) {
    Test created = httpClient.post("/tests/", requestBody(test), Test.class);

    if (test.files() != null && !test.files().isEmpty()) {
      List<FileUpload> fileUploads =
          test.files().stream()
              .map(
                  pathStr -> {
                    Path path = Paths.get(pathStr);
                    FileUpload upload = FileUpload.fromPath(path);
                    String contentType = upload.getContentType();
                    if ("text/plain".equals(contentType)
                        || "application/octet-stream".equals(contentType)) {
                      contentType = "image/png";
                    }
                    return new FileUpload(upload.getFilename(), contentType, upload.getContent());
                  })
              .toList();
      addFiles(created.id(), fileUploads);
    }

    return created;
  }

  public Test update(Test test) {
    if (test.id() == null) {
      throw new IllegalArgumentException("Cannot update a Test without an ID");
    }
    return httpClient.put("/tests/" + test.id(), requestBody(test), Test.class);
  }

  // POST and PUT /tests/ read test_metadata; only the bulk routes read metadata
  private static Map<String, Object> requestBody(Test test) {
    Map<String, Object> body = test.toMap();
    body.remove("files"); // uploaded once the test exists
    body.put("test_metadata", body.remove("metadata"));
    body.values().removeIf(Objects::isNull);
    return body;
  }

  public void delete(String id) {
    httpClient.delete("/tests/" + id);
  }

  public List<File> addFiles(String testId, List<FileUpload> files) {
    return new FileClient(httpClient).upload(files, testId, "Test");
  }

  public List<File> addFile(String testId, Path path) {
    return addFiles(testId, List.of(FileUpload.fromPath(path)));
  }

  public List<File> addFile(String testId, java.io.File fileUpload) {
    return addFiles(testId, List.of(FileUpload.fromFile(fileUpload)));
  }

  public List<File> addFileFromBase64(
      String testId, String filename, String contentType, String base64Data) {
    return addFiles(testId, List.of(FileUpload.fromBase64(filename, contentType, base64Data)));
  }

  public List<File> getFiles(String testId) {
    return httpClient.get("/tests/" + testId + "/files", new TypeReference<List<File>>() {});
  }

  public void deleteFile(String fileId) {
    new FileClient(httpClient).delete(fileId);
  }
}
