package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SampleFileLoaderTest {
    private static final String HEADER = "id;label;source;featureCount;status";

    @TempDir
    Path tempDir;

    private final SampleFileLoader loader = new SampleFileLoader();

    @Test
    void loadsValidSample() throws IOException {
        LoadResult result = loader.load(writeSamples("S-101;cat;camera-1;128;READY"));

        assertTrue(result.getErrors().isEmpty());
        assertEquals(1, result.getSamples().size());

        DataSample sample = result.getSamples().getFirst();
        assertEquals("S-101", sample.getId());
        assertEquals("cat", sample.getLabel());
        assertEquals("camera-1", sample.getSource());
        assertEquals(128, sample.getFeatureCount());
        assertEquals(SampleStatus.READY, sample.getStatus());
    }

    @Test
    void keepsUnicodeText() throws IOException {
        LoadResult result = loader.load(writeSamples("S-101;Кошка;Камера № 1;128;READY"));

        assertTrue(result.getErrors().isEmpty());
        assertEquals("Кошка", result.getSamples().getFirst().getLabel());
        assertEquals("Камера № 1", result.getSamples().getFirst().getSource());
    }

    @Test
    void reportsBlankField() throws IOException {
        assertRowError("S-101;   ;camera-1;128;READY", "label");
    }

    @Test
    void reportsEmptyLastField() throws IOException {
        assertRowError("S-101;cat;camera-1;128;", "status");
    }

    @Test
    void reportsIncorrectNumber() throws IOException {
        assertRowError("S-101;cat;camera-1;bad;READY", "featureCount");
    }

    @Test
    void reportsNonPositiveFeatureCount() throws IOException {
        assertRowError("S-101;cat;camera-1;0;READY", "featureCount");
    }

    @Test
    void reportsUnknownStatus() throws IOException {
        assertRowError("S-101;cat;camera-1;128;UNKNOWN", "status");
    }

    @Test
    void reportsIncorrectColumnCount() throws IOException {
        assertRowError("S-101;cat;128;READY", "row");
    }

    @Test
    void reportsExtraColumn() throws IOException {
        assertRowError("S-101;cat;camera-1;128;READY;extra", "row");
    }

    @Test
    void keepsValidRowsOnBothSidesOfErrorsAndCountsBlankLines() throws IOException {
        Path file = writeSamples(
                "S-101;cat;camera-1;128;READY",
                " ",
                "S-102;dog;camera-2;bad;READY",
                "S-103;bird;camera-2;8;UNKNOWN",
                "S-104;dog;camera-3;64;NEW"
        );

        LoadResult result = loader.load(file);

        assertEquals(2, result.getSamples().size());
        assertEquals("S-101", result.getSamples().get(0).getId());
        assertEquals("S-104", result.getSamples().get(1).getId());
        assertEquals(2, result.getErrors().size());
        assertEquals(4, result.getErrors().get(0).getLineNumber());
        assertEquals(5, result.getErrors().get(1).getLineNumber());
    }

    @Test
    void rejectsIncorrectHeader() throws IOException {
        Path file = tempDir.resolve("wrong-header.txt");
        Files.write(file, List.of(
                "id;source;label;featureCount;status",
                "S-101;cat;camera-1;128;READY"
        ), StandardCharsets.UTF_8);

        assertOnlyError(loader.load(file), 1, "header");
    }

    @Test
    void reportsMissingHeaderForEmptyFile() throws IOException {
        Path file = Files.createFile(tempDir.resolve("empty.txt"));

        assertOnlyError(loader.load(file), 1, "header");
    }

    @Test
    void acceptsFileWithOnlyHeader() throws IOException {
        LoadResult result = loader.load(writeSamples());

        assertTrue(result.getSamples().isEmpty());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void preservesCauseWhenFileDoesNotExist() {
        Path file = tempDir.resolve("missing.txt");

        DataLoadingException error = assertThrows(
                DataLoadingException.class, () -> loader.load(file)
        );

        assertInstanceOf(NoSuchFileException.class, error.getCause());
        assertTrue(error.getMessage().contains(file.toString()));
    }

    @Test
    void preservesIoCauseWhenPathIsADirectory() {
        DataLoadingException error = assertThrows(
                DataLoadingException.class, () -> loader.load(tempDir)
        );

        assertInstanceOf(IOException.class, error.getCause());
    }

    private Path writeSamples(String... rows) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        lines.addAll(List.of(rows));
        return Files.write(tempDir.resolve("samples.txt"), lines, StandardCharsets.UTF_8);
    }

    private void assertRowError(String row, String field) throws IOException {
        assertOnlyError(loader.load(writeSamples(row)), 2, field);
    }

    private void assertOnlyError(LoadResult result, int lineNumber, String field) {
        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());

        ValidationError error = result.getErrors().getFirst();
        assertEquals(lineNumber, error.getLineNumber());
        assertEquals(field, error.getField());
        assertFalse(error.getMessage().isBlank());
    }
}