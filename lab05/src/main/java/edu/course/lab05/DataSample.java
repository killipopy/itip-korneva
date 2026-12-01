package edu.course.lab05;

public final class DataSample {
    private final String id;
    private final String label;
    private final String source;
    private final int featureCount;
    private final SampleStatus status;

    public DataSample(String id, String label, String source,
                      int featureCount, SampleStatus status) {
        this.id = requireText(id, "id");
        this.label = requireText(label, "label");
        this.source = requireText(source, "source");

        if (featureCount <= 0) {
            throw new IllegalArgumentException("featureCount must be positive");
        }
        if (status == null) {
            throw new IllegalArgumentException("status is required");
        }

        this.featureCount = featureCount;
        this.status = status;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value;
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getSource() {
        return source;
    }

    public int getFeatureCount() {
        return featureCount;
    }

    public SampleStatus getStatus() {
        return status;
    }
}