package com.learning.ratingservice.dto;

public class RatingStatsResponse {
    private long totalRatings;
    private double averageStars;
    private long fiveStarCount;
    private long fourStarCount;
    private long threeStarCount;
    private long twoStarCount;
    private long oneStarCount;

    public RatingStatsResponse() {}

    public RatingStatsResponse(long totalRatings, double averageStars, long fiveStarCount, long fourStarCount,
                               long threeStarCount, long twoStarCount, long oneStarCount) {
        this.totalRatings = totalRatings;
        this.averageStars = averageStars;
        this.fiveStarCount = fiveStarCount;
        this.fourStarCount = fourStarCount;
        this.threeStarCount = threeStarCount;
        this.twoStarCount = twoStarCount;
        this.oneStarCount = oneStarCount;
    }

    public long getTotalRatings() { return totalRatings; }
    public void setTotalRatings(long totalRatings) { this.totalRatings = totalRatings; }

    public double getAverageStars() { return averageStars; }
    public void setAverageStars(double averageStars) { this.averageStars = averageStars; }

    public long getFiveStarCount() { return fiveStarCount; }
    public void setFiveStarCount(long fiveStarCount) { this.fiveStarCount = fiveStarCount; }

    public long getFourStarCount() { return fourStarCount; }
    public void setFourStarCount(long fourStarCount) { this.fourStarCount = fourStarCount; }

    public long getThreeStarCount() { return threeStarCount; }
    public void setThreeStarCount(long threeStarCount) { this.threeStarCount = threeStarCount; }

    public long getTwoStarCount() { return twoStarCount; }
    public void setTwoStarCount(long twoStarCount) { this.twoStarCount = twoStarCount; }

    public long getOneStarCount() { return oneStarCount; }
    public void setOneStarCount(long oneStarCount) { this.oneStarCount = oneStarCount; }
}
