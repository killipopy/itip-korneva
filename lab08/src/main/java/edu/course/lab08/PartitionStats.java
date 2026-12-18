package edu.course.lab08;

public record PartitionStats(double sum, double average) {
    public static PartitionStats calculate(double[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Partition must contain at least one value");
        }
        double sum = 0;
        for (double value : values) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Values must be finite");
            }
            sum += value;
        }
        if (!Double.isFinite(sum)) {
            throw new ArithmeticException("Sum overflow");
        }
        return new PartitionStats(sum, sum / values.length);
    }
}
