package com.example;


import io.agentscope.core.ReActAgent;
import io.agentscope.core.model.Model;
import io.agentscope.durable.DurableRuntime;
import io.agentscope.durable.DurableSession;
import io.agentscope.durable.DurableTurn;
import io.agentscope.durable.DurableTypes.SessionKey;
import io.agentscope.durable.EventStreamOptions;
import io.agentscope.durable.SessionBackend;
import io.agentscope.durable.SessionEventSubscription;
import io.agentscope.durable.SessionStreamEvent;
import io.agentscope.durable.agentscope.AgentScopeAdapter;
import io.agentscope.durable.examples.httpserver.FakeStreamingModel;
import io.agentscope.extensions.durable.jdbc.LocalBackend;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

public class TestDurable {
    public static void main(String[] args) {
        runLocal(Path.of("test_data"), new FakeStreamingModel());

    }

    static void runLocal(Path directory, Model model) {
        var adapter = AgentScopeAdapter.forReAct(
                binding -> ReActAgent.builder().name("assistant").model(model), Map.of());
        try (SessionBackend backend = LocalBackend.open(directory);
             DurableRuntime runtime = DurableRuntime.builder().backend(backend)
                     .harness("assistant", "v1", adapter).build()) {
            SessionKey key = new SessionKey("demo", "workspace-review");
            DurableSession session = runtime.createSession(key, "assistant");
            try (SessionEventSubscription events = session.subscribeEvents(
                    EventStreamOptions.builder().fromSnapshot().build(),
                    event -> {
                        if (event instanceof SessionStreamEvent.SnapshotReset reset) {
                            System.out.println("Turns in snapshot: " + reset.snapshot().turns().size());
                        } else if (event instanceof SessionStreamEvent.Committed committed) {
                            System.out.println(committed.event().type());
                        }
                    })) {
                DurableTurn turn = session.submit("review-1", "Reply with a short greeting.");
                runtime.start();
                var outcome = turn.await(Duration.ofSeconds(60)).toCompletableFuture().join();
                System.out.println(turn.turnId() + " " + outcome.status());
            }
        }
    }
}
