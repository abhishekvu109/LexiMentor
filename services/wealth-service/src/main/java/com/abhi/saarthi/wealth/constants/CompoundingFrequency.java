package com.abhi.saarthi.wealth.constants;

public enum CompoundingFrequency {
    MONTHLY(12), QUARTERLY(4), HALF_YEARLY(2), YEARLY(1), SIMPLE(0);

    private final int timesPerYear;

    CompoundingFrequency(int timesPerYear) {
        this.timesPerYear = timesPerYear;
    }

    public int getTimesPerYear() {
        return timesPerYear;
    }
}
