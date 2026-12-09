package tw.ericstar.chatgptvoicelauncher;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ChatGptVoiceIntentFactoryTest {
    @Test
    public void targetsTheVerifiedOfficialChatGptVoiceEntryPoint() {
        assertEquals("com.openai.chatgpt", ChatGptVoiceIntentFactory.CHATGPT_PACKAGE);
        assertEquals("https://chatgpt.com/voice", ChatGptVoiceIntentFactory.VOICE_URL);
    }

    @Test
    public void exposesAStableCustomIntentAction() {
        assertEquals(
                "tw.ericstar.chatgptvoicelauncher.OPEN_VOICE",
                ChatGptVoiceIntentFactory.ACTION_OPEN_VOICE);
    }
}
