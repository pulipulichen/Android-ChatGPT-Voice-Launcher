package tw.ericstar.chatgptvoicelauncher;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** The locally configured Activity target. No incoming Intent supplies these values. */
record LaunchTarget(String packageName, String action, String uri, String activityClass,
                    String categories, String mimeType) {
    private static final String IDENTIFIER = "[A-Za-z_$][A-Za-z0-9_$]*";
    private static final String CHOICE = "[A-Za-z0-9_$]+(?:[.-][A-Za-z0-9_$]+)*";
    private static final String MIME_TOKEN = "[A-Za-z0-9!#$&^_.+-]+";

    static final LaunchTarget DEFAULT = new LaunchTarget(
            ChatGptVoiceIntentFactory.CHATGPT_PACKAGE, "android.intent.action.VIEW",
            ChatGptVoiceIntentFactory.VOICE_URL, "", "", "");

    LaunchTarget {
        packageName = packageName.trim();
        action = action.trim();
        uri = uri.trim();
        activityClass = activityClass.trim();
        categories = categories.trim();
        mimeType = mimeType.trim();
    }

    enum InvalidField { PACKAGE, SELF, ACTION, URI, ACTIVITY, CATEGORIES, MIME }

    InvalidField validate(String ownPackage) {
        if (!packageName.matches(IDENTIFIER + "(?:\\." + IDENTIFIER + ")*")) {
            return InvalidField.PACKAGE;
        }
        if (packageName.equals(ownPackage)) {
            return InvalidField.SELF;
        }
        if (!action.matches(CHOICE)) {
            return InvalidField.ACTION;
        }
        if (!uri.isEmpty()) {
            try {
                if (!new URI(uri).isAbsolute()) {
                    return InvalidField.URI;
                }
            } catch (URISyntaxException exception) {
                return InvalidField.URI;
            }
        }
        if (!activityClass.isEmpty() && (!componentClass().startsWith(packageName + ".")
                || !componentClass().matches(IDENTIFIER + "(?:\\." + IDENTIFIER + ")+"))) {
            return InvalidField.ACTIVITY;
        }
        if (categoryNames().stream().anyMatch(category -> !category.matches(CHOICE))) {
            return InvalidField.CATEGORIES;
        }
        if (!mimeType.isEmpty() && (!mimeType.matches("(?:" + MIME_TOKEN + "|\\*)/(?:"
                + MIME_TOKEN + "|\\*)")
                || mimeType.startsWith("*/") && !mimeType.equals("*/*"))) {
            return InvalidField.MIME;
        }
        return null;
    }

    String componentClass() {
        return activityClass.startsWith(".") ? packageName + activityClass : activityClass;
    }

    List<String> categoryNames() {
        return categories.isEmpty() ? Collections.emptyList() : Arrays.asList(categories.split("[,\\s]+", -1));
    }
}
