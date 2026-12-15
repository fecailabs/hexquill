package io.fecailabs.hexquill.streampry.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SseParserTest {

    @Test
    void parsesSingleEvent() {
        List<SseEvent> events = SseParser.parse("event: update\ndata: hello\n\n");
        assertEquals(1, events.size());
        assertEquals("update", events.get(0).type());
        assertEquals("hello", events.get(0).data());
    }

    @Test
    void defaultsTypeToMessageAndJoinsMultilineData() {
        List<SseEvent> events = SseParser.parse("data: a\ndata: b\n\n");
        assertEquals(1, events.size());
        assertEquals("message", events.get(0).type());
        assertEquals("a\nb", events.get(0).data());
    }

    @Test
    void ignoresCommentsAndParsesIdAndRetry() {
        List<SseEvent> events = SseParser.parse(": keep-alive\nid: 42\nretry: 3000\ndata: x\n\n");
        assertEquals(1, events.size());
        assertEquals("42", events.get(0).id());
        assertEquals(3000, events.get(0).retry());
    }

    @Test
    void handlesCrlfAndMultipleEvents() {
        List<SseEvent> events = SseParser.parse("data: one\r\n\r\ndata: two\r\n\r\n");
        assertEquals(2, events.size());
        assertTrue(events.get(1).data().equals("two"));
    }
}
