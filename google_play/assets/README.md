# Google Play graphic assets

## Prepared assets

- `app-icon-512.png` — 512 × 512 RGBA PNG (4 KB), within Google's 1 MB limit. Alt text: “A white speech bubble containing a microphone and broadcast waves on a teal background.”
- `../../assets/google_play_feature_cover.png` — existing 1024 × 500 RGB PNG with no transparency. Alt text: “Voice Launch Assistant; a phone and speech icon illustrate one-tap access to voice chat.” The current headline is “Voice Launch Assistant” and the artwork includes a phone mock-up. Align the headline with the final approved Play listing title before publication; Google Play recommends avoiding device imagery in feature graphics.

The artwork uses an original microphone/speech-bubble motif and does not use the OpenAI logo, ChatGPT logo, or third-party brand artwork. The source icon at `../../assets/icon.png` is 1226 × 1229 and is not itself a Play Console upload asset; use the prepared 512 × 512 file instead.

## Screenshots still required

Google Play requires at least two screenshots across the supported device types. Capture them from the actual signed release build as JPEG or 24-bit PNG without alpha, with each dimension between 320 and 3840 pixels and the long side no more than twice the short side. For stronger phone listing eligibility, provide at least four portrait screenshots at 1080 × 1920 or higher (9:16), or four landscape screenshots at 1920 × 1080 or higher (16:9). Tablet listings have separate requirements, including at least four tablet screenshots if tablet distribution is enabled. Each screenshot must show the real app experience, not a fabricated mock-up.

Suggested capture plan:

1. Main screen showing the “Open voice mode” and “Set as default digital assistant” actions.
2. Android system's default digital assistant selection screen with Voice Mode Launcher selected (capture on a real supported device; make clear that this is a system settings step).
3. Optional: the app's actual hand-off to the installed official ChatGPT app's voice screen, only if the screenshot can be captured without exposing account or personal information and the third-party app's branding is used appropriately.
4. Optional: a real automation app invoking the custom action, if the actual supported integration is available.

Do not submit screenshots of screens that are not implemented or that imply this app records audio, listens for a hotword, or provides the ChatGPT service itself.
