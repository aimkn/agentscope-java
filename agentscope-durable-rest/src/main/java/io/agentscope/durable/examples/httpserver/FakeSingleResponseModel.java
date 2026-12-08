/*
 * Copyright 2024-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.agentscope.durable.examples.httpserver;

import io.agentscope.core.message.Msg;
import io.agentscope.core.message.TextBlock;
import io.agentscope.core.model.ChatResponse;
import io.agentscope.core.model.GenerateOptions;
import io.agentscope.core.model.Model;
import io.agentscope.core.model.ToolSchema;
import java.util.List;
import java.util.UUID;
import reactor.core.publisher.Flux;

/** Offline model that emits the complete sample text in one response. */
public final class FakeSingleResponseModel implements Model {
    @Override
    public String getModelName() {
        return "fake-single-response";
    }

    @Override
    public Flux<ChatResponse> stream(
            List<Msg> messages, List<ToolSchema> tools, GenerateOptions options) {
        TextBlock text = TextBlock.builder().text("Hello from the fake streaming model.").build();
        return Flux.defer(
                () ->
                        Flux.just(
                                ChatResponse.builder()
                                        .id(UUID.randomUUID().toString())
                                        .content(List.of(text))
                                        .build()));
    }
}
