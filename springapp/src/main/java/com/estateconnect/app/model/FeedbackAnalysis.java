package com.estateconnect.app.model;

import java.util.List;

public class FeedbackAnalysis {

    private String sentiment;
    private Double sentimentScore;
    private List<String> tags;

    public FeedbackAnalysis() {
    }

    public FeedbackAnalysis(
            final String sentiment,
            final Double sentimentScore,
            final List<String> tags) {

        this.sentiment = sentiment;
        this.sentimentScore = sentimentScore;
        this.tags = tags;
    }

    public String getSentiment() {
        return sentiment;
    }

    public void setSentiment(
            final String sentiment) {

        this.sentiment = sentiment;
    }

    public Double getSentimentScore() {
        return sentimentScore;
    }

    public void setSentimentScore(
            final Double sentimentScore) {

        this.sentimentScore = sentimentScore;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(
            final List<String> tags) {

        this.tags = tags;
    }
}