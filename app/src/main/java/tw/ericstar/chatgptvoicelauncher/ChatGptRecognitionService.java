package tw.ericstar.chatgptvoicelauncher;

import android.content.Intent;
import android.os.RemoteException;
import android.speech.RecognitionService;
import android.speech.SpeechRecognizer;

/**
 * A no-op recognition endpoint required by VoiceInteractionService metadata.
 * This app delegates speech capture and recognition to the official ChatGPT app.
 */
public class ChatGptRecognitionService extends RecognitionService {
    @Override
    protected void onStartListening(Intent recognizerIntent, Callback listener) {
        try {
            listener.error(SpeechRecognizer.ERROR_RECOGNIZER_BUSY);
        } catch (RemoteException ignored) {
            // The caller has already disconnected.
        }
    }

    @Override
    protected void onStopListening(Callback listener) {
        // This app does not capture audio.
    }

    @Override
    protected void onCancel(Callback listener) {
        // There is no active recording session to cancel.
    }
}
