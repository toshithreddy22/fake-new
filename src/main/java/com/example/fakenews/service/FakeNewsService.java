package com.example.fakenews.service;

import com.example.fakenews.model.NewsArticle;
import com.example.fakenews.repository.NewsArticleRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class FakeNewsService {

    private final NewsArticleRepository repository;

    public FakeNewsService(NewsArticleRepository repository) {
        this.repository = repository;
    }

    public NewsArticle saveArticle(String title, String content, String sourceUrl) {
        // Run classification
        NewsArticle article = analyzeArticle(title, content, sourceUrl);
        return repository.save(article);
    }

    public List<NewsArticle> getAllArticles() {
        return repository.findAll();
    }

    public void deleteArticle(Long id) {
        repository.deleteById(id);
    }

    public StatsResponse getStats() {
        List<NewsArticle> articles = repository.findAll();
        long total = articles.size();
        long real = articles.stream().filter(a -> "REAL".equals(a.getDecision())).count();
        long suspicious = articles.stream().filter(a -> "SUSPICIOUS".equals(a.getDecision())).count();
        long fake = articles.stream().filter(a -> "FAKE".equals(a.getDecision())).count();
        double avgCredibility = articles.stream()
                .mapToDouble(NewsArticle::getCredibilityScore)
                .average()
                .orElse(0.0);
        return new StatsResponse(total, real, suspicious, fake, Math.round(avgCredibility * 10.0) / 10.0);
    }

    public record StatsResponse(
        long totalArticles,
        long realArticles,
        long suspiciousArticles,
        long fakeArticles,
        double averageCredibility
    ) {}

    private NewsArticle analyzeArticle(String title, String content, String sourceUrl) {
        if (title == null) title = "";
        if (content == null) content = "";
        if (sourceUrl == null) sourceUrl = "";

        title = title.trim();
        content = content.trim();
        sourceUrl = sourceUrl.trim();

        List<String> flaggedKeywords = new ArrayList<>();
        
        // 1. Calculate Clickbait Score (0 to 100)
        double clickbaitScore = calculateClickbait(title, content, flaggedKeywords);

        // 2. Calculate Sensationalism Score (0 to 100)
        double sensationalismScore = calculateSensationalism(title, content, flaggedKeywords);

        // 3. Calculate Credibility Score (0 to 100)
        double credibilityScore = calculateCredibility(content, sourceUrl, clickbaitScore, sensationalismScore);

        // Determine Decision
        String decision;
        if (content.isEmpty() && title.isEmpty()) {
            decision = "UNKNOWN";
            credibilityScore = 50.0;
        } else if (credibilityScore >= 70.0) {
            decision = "REAL";
        } else if (credibilityScore >= 40.0) {
            decision = "SUSPICIOUS";
        } else {
            decision = "FAKE";
        }

        // Generate summary explanation
        String summaryAnalysis = generateSummary(decision, credibilityScore, clickbaitScore, sensationalismScore, sourceUrl, content.length());

        return new NewsArticle(
            title,
            content,
            decision,
            credibilityScore,
            clickbaitScore,
            sensationalismScore,
            sourceUrl,
            flaggedKeywords,
            summaryAnalysis,
            Instant.now()
        );
    }

    private double calculateClickbait(String title, String content, List<String> flaggedKeywords) {
        double score = 0.0;
        String titleLower = title.toLowerCase();
        String contentLower = content.toLowerCase();

        String[] clickbaitPhrases = {
            "you won't believe", "what happened next", "shocking truth", "secret code", 
            "what they don't want", "will shock you", "destroy your", "this is how", 
            "everything you know is", "click here", "miraculous trick", "gone wrong", 
            "mind-blowing", "unveils the truth", "exposed!", "is this the end", 
            "will blow your mind", "the real reason", "secret revealed", "do this now"
        };

        for (String phrase : clickbaitPhrases) {
            if (titleLower.contains(phrase)) {
                score += 30.0;
                if (!flaggedKeywords.contains(phrase)) flaggedKeywords.add(phrase);
            } else if (contentLower.contains(phrase)) {
                score += 15.0;
                if (!flaggedKeywords.contains(phrase)) flaggedKeywords.add(phrase);
            }
        }

        // Title ending with a question mark adds to clickbait (common curiosity gap tactic)
        if (title.endsWith("?")) {
            score += 15.0;
        }

        // Check for sensational lists (e.g. "10 reasons why...")
        if (Pattern.compile("^\\d+\\s+(reasons|ways|things|secrets|tricks)\\b").matcher(titleLower).find()) {
            score += 20.0;
            if (!flaggedKeywords.contains("numbered list format")) flaggedKeywords.add("numbered list format");
        }

        return Math.min(score, 100.0);
    }

    private double calculateSensationalism(String title, String content, List<String> flaggedKeywords) {
        double score = 0.0;
        String combined = (title + " " + content).toLowerCase();

        String[] sensationalWords = {
            "miracle", "shocking", "secret", "guaranteed", "unbelievable", "conspiracy", 
            "scam", "apocalypse", "disaster", "exposed", "banned", "illegal", "hidden", 
            "classified", "hushed", "coverup", "devastating", "catastrophic", "terror", 
            "panic", "insane", "bombshell", "prophecy", "miraculous", "fraud", "hoax"
        };

        int wordMatchCount = 0;
        for (String word : sensationalWords) {
            if (combined.contains(word)) {
                wordMatchCount++;
                score += 15.0;
                if (!flaggedKeywords.contains(word)) flaggedKeywords.add(word);
            }
        }

        // Exclamation marks check
        int exclamations = countMatches(content, "!");
        if (exclamations >= 3) {
            score += 20.0;
            if (!flaggedKeywords.contains("excessive exclamation marks")) flaggedKeywords.add("excessive exclamation marks");
        } else if (exclamations > 0) {
            score += 5.0 * exclamations;
        }

        // Capitalized words check (ALL CAPS WORDS)
        int allCapsCount = 0;
        String[] words = content.split("\\s+");
        int validWords = 0;
        for (String word : words) {
            String clean = word.replaceAll("[^a-zA-Z]", "");
            if (clean.length() > 3) {
                validWords++;
                if (clean.equals(clean.toUpperCase())) {
                    allCapsCount++;
                }
            }
        }
        if (validWords > 10) {
            double capsRatio = (double) allCapsCount / validWords;
            if (capsRatio > 0.15) {
                score += 25.0;
                if (!flaggedKeywords.contains("excessive capitalization")) flaggedKeywords.add("excessive capitalization");
            }
        }

        return Math.min(score, 100.0);
    }

    private double calculateCredibility(String content, String sourceUrl, double clickbaitScore, double sensationalismScore) {
        // Base credibility
        double credibility = 100.0;

        // Penalty from Clickbait and Sensationalism
        credibility -= (clickbaitScore * 0.4 + sensationalismScore * 0.4);

        // Content length penalty (extremely short content lacks context)
        if (content.length() < 100) {
            credibility -= 20.0;
        } else if (content.length() < 300) {
            credibility -= 10.0;
        }

        // Source URL validation
        if (!sourceUrl.isEmpty()) {
            String urlLower = sourceUrl.toLowerCase();
            boolean isTrusted = false;
            String[] trustedDomains = {
                "reuters.com", "apnews.com", "bbc.com", "bbc.co.uk", "nytimes.com", 
                "npr.org", "bloomberg.com", "wsj.com", "ft.com", "reuters.co.uk", 
                "theguardian.com", "economist.com", "washingtonpost.com"
            };

            for (String domain : trustedDomains) {
                if (urlLower.contains(domain)) {
                    isTrusted = true;
                    break;
                }
            }

            if (isTrusted) {
                credibility += 20.0; // Trust boost
            } else {
                // Check for suspicious TLDs
                String[] suspiciousTlds = {".xyz", ".club", ".info", ".online", ".top", ".biz", ".click", ".win", ".bid"};
                boolean suspiciousTld = false;
                for (String tld : suspiciousTlds) {
                    if (urlLower.endsWith(tld) || urlLower.contains(tld + "/")) {
                        suspiciousTld = true;
                        break;
                    }
                }
                if (suspiciousTld) {
                    credibility -= 20.0; // Suspicious TLD penalty
                } else {
                    // Regular unknown source
                    credibility -= 5.0; 
                }
            }
        } else {
            // Lacking a source reduces credibility slightly compared to a verified news domain
            credibility -= 10.0;
        }

        // Clamp credibility between 0 and 100
        return Math.max(0.0, Math.min(100.0, credibility));
    }

    private String generateSummary(String decision, double credibility, double clickbait, double sensationalism, String sourceUrl, int contentLength) {
        StringBuilder sb = new StringBuilder();
        sb.append("This article is classified as **").append(decision).append("** with an overall credibility score of ").append(Math.round(credibility)).append("/100. ");

        if (decision.equals("REAL")) {
            sb.append("The text displays a high degree of objectivity with minimal clickbait indicators (Clickbait: ").append(Math.round(clickbait)).append("%, Sensationalism: ").append(Math.round(sensationalism)).append("%). ");
            if (!sourceUrl.isEmpty()) {
                sb.append("The provided source URL points to a recognized and credible domain.");
            } else {
                sb.append("Although no source URL was provided, the writing style aligns with professional journalism standards.");
            }
        } else if (decision.equals("SUSPICIOUS")) {
            sb.append("Caution is advised. ");
            if (clickbait > 50.0 || sensationalism > 50.0) {
                sb.append("The article utilizes sensational terminology (").append(Math.round(sensationalism)).append("%) or clickbait headlines (").append(Math.round(clickbait)).append("%) designed to provoke emotional reactions. ");
            }
            if (contentLength < 300) {
                sb.append("The content is relatively short, which can indicate a lack of depth or factual verification. ");
            }
            if (sourceUrl.isEmpty()) {
                sb.append("No source URL was provided to verify the origin of this news.");
            }
        } else { // FAKE
            sb.append("It contains strong indicators of misinformation. ");
            if (clickbait >= 60.0) {
                sb.append("It features significant clickbait characteristics (").append(Math.round(clickbait)).append("%) designed to exploit curiosity. ");
            }
            if (sensationalism >= 60.0) {
                sb.append("It relies heavily on emotionally charged, sensational vocabulary and informal punctuation (").append(Math.round(sensationalism)).append("%). ");
            }
            if (sourceUrl.toLowerCase().contains(".xyz") || sourceUrl.toLowerCase().contains(".info") || sourceUrl.toLowerCase().contains(".club")) {
                sb.append("The source URL belongs to a top-level domain often associated with low-credibility websites.");
            }
        }

        return sb.toString();
    }

    private int countMatches(String text, String target) {
        if (text == null || text.isEmpty()) return 0;
        int count = 0;
        int idx = 0;
        while ((idx = text.indexOf(target, idx)) != -1) {
            count++;
            idx += target.length();
        }
        return count;
    }
}
