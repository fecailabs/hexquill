package io.fecailabs.hexquill.streampry.core;

public final class SseEvent {

    private final String type;
    private final String data;
    private final String id;
    private final Integer retry;

    public SseEvent(String type, String data, String id, Integer retry) {
        this.type = type;
        this.data = data;
        this.id = id;
        this.retry = retry;
    }

    public String type() {
        return type;
    }

    public String data() {
        return data;
    }

    public String id() {
        return id;
    }

    public Integer retry() {
        return retry;
    }
}
