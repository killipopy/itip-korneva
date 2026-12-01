package edu.course.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class SampleFileLoader {
    private static final String HEADER = "id;label;source;featureCount;status";
    private static final String[] FIELD_NAMES = {
            "id", "label", "source", "featureCount", "status"
    };

    public LoadResult load(Path path) {
        List<DataSample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (!HEADER.equals(header)) {
                errors.add(new ValidationError(1, "header", "Expected " + HEADER));
                return new LoadResult(samples, errors);
            }

            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!line.isBlank()) {
                    parseLine(line, lineNumber, samples, errors);
                }
            }
        } catch (IOException cause) {
            throw new DataLoadingException("Cannot read " + path, cause);
        }

        return new LoadResult(samples, errors);
    }

    private void parseLine(String line, int lineNumber, List<DataSample> samples,
                           List<ValidationError> errors) {
        String[] fields = line.split(";", -1);
        if (fields.length != FIELD_NAMES.length) {
            errors.add(new ValidationError(lineNumber, "row",
                    "Expected " + FIELD_NAMES.length + " columns"));
            return;
        }

        for (int index = 0; index < fields.length; index++) {
            fields[index] = fields[index].strip();
            if (fields[index].isEmpty()) {
                errors.add(new ValidationError(lineNumber, FIELD_NAMES[index],
                        "Field is required"));
                return;
            }
        }

        int featureCount;
        try {
            featureCount = Integer.parseInt(fields[3]);
        } catch (NumberFormatException exception) {
            errors.add(new ValidationError(lineNumber, "featureCount",
                    "Expected an integer"));
            return;
        }

        if (featureCount <= 0) {
            errors.add(new ValidationError(lineNumber, "featureCount",
                    "Expected a positive value"));
            return;
        }

        SampleStatus status;
        try {
            status = SampleStatus.valueOf(fields[4]);
        } catch (IllegalArgumentException exception) {
            errors.add(new ValidationError(lineNumber, "status",
                    "Unknown status: " + fields[4]));
            return;
        }

        samples.add(new DataSample(fields[0], fields[1], fields[2], featureCount, status));
    }
}