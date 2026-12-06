# Agent cancellation hardening

- Re-throw coroutine CancellationException from the suspending result-verification callback so task cancellation reaches AgentTaskExecutor's cancellation handler.
- Add regression coverage proving cancellation during verification emits TASK_CANCELLED and does not emit TASK_FAILED.
- Preserve existing behavior for ordinary verifier exceptions: they still produce an unverified result and fail the task.
- No tool authorization, owner-session, approval, or execution semantics are relaxed.
