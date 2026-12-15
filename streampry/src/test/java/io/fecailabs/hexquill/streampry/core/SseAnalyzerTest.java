package io.fecailabs.hexquill.streampry.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SseAnalyzerTest {

    @Test
    void detectsEventStreamContentType() {
        assertTrue(SseAnalyzer.isEventStream("text/event-stream; charset=utf-8"));
        assertFalse(SseAnalyzer.isEventStream("application/json"));
    }

    @Test
    void detectsWildcardCors() {
        assertTrue(SseAnalyzer.readableCrossOrigin("*"));
        assertFalse(SseAnalyzer.readableCrossOrigin("https://trusted.example"));
    }

    @Test
    void findsReflectedTokensInStream() {
        List<SseEvent> events = SseParser.parse("data: welcome canary7788\n\n");
        List<String> candidates = SseAnalyzer.tokens("q=canary7788&lang=en", 6);
        List<String> reflected = SseAnalyzer.reflectedTokens(events, candidates);
        assertTrue(reflected.contains("canary7788"));
    }

    @Test
    void tokenizerRespectsMinLength() {
        assertFalse(SseAnalyzer.tokens("a=b&cd=ef", 6).contains("b"));
    }
}
