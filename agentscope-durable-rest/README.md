
1. 调用 API：提交 Turn 任务

```shell
curl -X POST 'http://127.0.0.1:8080/api' \
  -H 'Content-Type: application/json' \
  -d '{
    "version": "durable.v1",
    "operation": "submit",
    "payload": {
      "session": {
        "namespace": "demo",
        "sessionId": "test-session-001"
      },
      "threadId": "main",
      "requestId": "request-002",
      "input": {
        "schemaVersion": "1",
        "content": [
          {
            "type": "text",
            "text": "你好，请介绍一下 AgentScope Durable"
          }
        ]
      }
    }
  }'
```

2. 调用 SSE：监听 Session 事件
```shell
curl -N -X GET \
  'http://127.0.0.1:8080/events?namespace=demo&sessionId=test-session-001&threadId=main' \
  -H 'Accept: text/event-stream' \
  -H 'Cache-Control: no-cache'
```
