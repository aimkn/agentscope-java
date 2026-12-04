package io.agentscope.durable.examples.httpserver;

import io.agentscope.durable.DurableJson;
import io.agentscope.durable.DurableTypes.LiveEvent;
import io.agentscope.durable.DurableTypes.PublicEvent;
import io.agentscope.durable.DurableTypes.Snapshot;
import io.agentscope.durable.SessionEventStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** Spring MVC SSE framing that acknowledges an event only after a successful send. */
final class SpringSseWriter implements SessionEventStream.Sink {
    private final SseEmitter emitter;
    private String acknowledged;

    SpringSseWriter(SseEmitter emitter) {
        this.emitter = emitter;
    }

    @Override
    public void accept(PublicEvent event) {
        String cursor = valid(event.cursor());
        send(
                SseEmitter.event()
                        .id(cursor)
                        .name("durable")
                        .data(DurableJson.value(event).toString()));
        acknowledged = cursor;
    }

    @Override
    public void live(LiveEvent event) {
        send(SseEmitter.event().name("live").data(DurableJson.value(event).toString()));
    }

    @Override
    public void cursor(String cursor) {
        String value = valid(cursor);
        if (value.equals(acknowledged)) return;
        send(SseEmitter.event().id(value).name("cursor").data("{}"));
        acknowledged = value;
    }

    @Override
    public void idle() {
        send(SseEmitter.event().comment("heartbeat"));
    }

    @Override
    public void reset(Snapshot snapshot) {
        send(SseEmitter.event().name("resync").data("{\"code\":\"CURSOR_EXPIRED\"}"));
    }

    void complete() {
        emitter.complete();
    }

    private void send(SseEmitter.SseEventBuilder event) {
        try {
            emitter.send(event);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    private static String valid(String cursor) {
        Objects.requireNonNull(cursor);
        if (cursor.indexOf('\r') >= 0 || cursor.indexOf('\n') >= 0)
            throw new IllegalArgumentException("Invalid SSE cursor");
        return cursor;
    }
}
