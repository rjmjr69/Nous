"""Small structural checks for the extracted Compose Chat destination."""


def has_chat_content_invocation(activity: str) -> bool:
    """Require ChatTabContent() inside the Chat destination, not just its declaration."""
    branch_start = activity.find('"Chat" -> Column(Modifier.fillMaxSize()) {')
    if branch_start < 0:
        return False
    next_destination = activity.find('"Tasks" ->', branch_start)
    branch = activity[branch_start:next_destination] if next_destination >= 0 else activity[branch_start:]
    return "ChatTabContent()" in branch
