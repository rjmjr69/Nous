import unittest

from chat_compose_contract import has_chat_content_invocation


class ChatComposeContractTests(unittest.TestCase):
    def test_accepts_invocation_inside_chat_branch(self):
        source = '''
        fun ColumnScope.ChatTabContent() {}
        when (destination) {
            "Chat" -> Column(Modifier.fillMaxSize()) {
                ChatTabContent()
            }
            "Tasks" -> TasksContent()
        }
        '''
        self.assertTrue(has_chat_content_invocation(source))

    def test_rejects_declaration_without_chat_branch_invocation(self):
        source = '''
        fun ColumnScope.ChatTabContent() {}
        when (destination) {
            "Chat" -> Column(Modifier.fillMaxSize()) {
                Text("Missing actual content")
            }
            "Tasks" -> TasksContent()
        }
        '''
        self.assertFalse(has_chat_content_invocation(source))

    def test_rejects_missing_chat_destination(self):
        self.assertFalse(has_chat_content_invocation('"Tasks" -> TasksContent()'))


if __name__ == "__main__":
    unittest.main()
