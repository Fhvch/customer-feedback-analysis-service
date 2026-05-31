package com.coursework.feedback.service;

public interface TextAnalysisService {

    TextAnalysisResult analyze(String text);

    TextAnalysisResult analyze(String text, Integer rating);
}
