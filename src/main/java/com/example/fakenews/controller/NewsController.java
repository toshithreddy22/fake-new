package com.example.fakenews.controller;

import com.example.fakenews.model.NewsArticle;
import com.example.fakenews.service.FakeNewsService;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/articles")
@CrossOrigin(origins = "*")
public class NewsController {

    private final FakeNewsService fakeNewsService;

    public NewsController(FakeNewsService fakeNewsService) {
        this.fakeNewsService = fakeNewsService;
    }

    @GetMapping
    public List<NewsArticle> getArticles() {
        return fakeNewsService.getAllArticles();
    }

    @GetMapping("/stats")
    public FakeNewsService.StatsResponse getStats() {
        return fakeNewsService.getStats();
    }

    @PostMapping
    public NewsArticle submitArticle(@RequestBody ArticleRequest request) {
        return fakeNewsService.saveArticle(request.title(), request.content(), request.sourceUrl());
    }

    @DeleteMapping("/{id}")
    public void deleteArticle(@PathVariable Long id) {
        fakeNewsService.deleteArticle(id);
    }

    public record ArticleRequest(String title, String content, String sourceUrl) {
    }
}
