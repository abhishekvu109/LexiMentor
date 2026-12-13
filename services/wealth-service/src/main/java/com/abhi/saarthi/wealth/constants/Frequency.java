package com.abhi.saarthi.wealth.constants;

public enum Frequency {
    MONTHLY(12), QUARTERLY(4), HALF_YEARLY(2), ANNUAL(1), ONE_TIME(0);

    private final int timesPerYear;

    Frequency(int timesPerYear) {
        this.timesPerYear = timesPerYear;
    }

    public int getTimesPerYear() {
        return timesPerYear;
    }
}
