package tw.ericstar.chatgptvoicelauncher;

import android.service.voice.VoiceInteractionService;

/**
 * Registers this app as a selectable Android digital assistant.
 *
 * This service intentionally does not run hotword detection. It stays lightweight;
 * the actual hand-off happens in ChatGptVoiceInteractionSession.
 */
public class ChatGptVoiceInteractionService extends VoiceInteractionService {
}
