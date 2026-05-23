package com.example.fakenews.model;

import java.time.Instant;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "articles")
public class NewsArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(length = 10000)
    private String content;
    private String decision; // REAL, SUSPICIOUS, FAKE, UNKNOWN
    private double credibilityScore; // 0 to 100
    private double clickbaitScore; // 0 to 100
    private double sensationalismScore; // 0 to 100
    private String sourceUrl;
    @ElementCollection
    private List<String> flaggedKeywords;
    @Column(length = 2000)
    private String summaryAnalysis;
    private Instant createdAt;

    public NewsArticle() {
    }

    public NewsArticle(String title, String content, String decision, double credibilityScore,
                       double clickbaitScore, double sensationalismScore, String sourceUrl,
                       List<String> flaggedKeywords, String summaryAnalysis, Instant createdAt) {
        this.title = title;
        this.content = content;
        this.decision = decision;
        this.credibilityScore = credibilityScore;
        this.clickbaitScore = clickbaitScore;
        this.sensationalismScore = sensationalismScore;
        this.sourceUrl = sourceUrl;
        this.flaggedKeywords = flaggedKeywords;
        this.summaryAnalysis = summaryAnalysis;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public double getCredibilityScore() {
        return credibilityScore;
    }

    public void setCredibilityScore(double credibilityScore) {
        this.credibilityScore = credibilityScore;
    }

    public double getClickbaitScore() {
        return clickbaitScore;
    }

    public void setClickbaitScore(double clickbaitScore) {
        this.clickbaitScore = clickbaitScore;
    }

    public double getSensationalismScore() {
        return sensationalismScore;
    }

    public void setSensationalismScore(double sensationalismScore) {
        this.sensationalismScore = sensationalismScore;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public List<String> getFlaggedKeywords() {
        return flaggedKeywords;
    }

    public void setFlaggedKeywords(List<String> flaggedKeywords) {
        this.flaggedKeywords = flaggedKeywords;
    }

    public String getSummaryAnalysis() {
        return summaryAnalysis;
    }

    public void setSummaryAnalysis(String summaryAnalysis) {
        this.summaryAnalysis = summaryAnalysis;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
