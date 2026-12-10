package tw.ericstar.chatgptvoicelauncher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.Arrays;

public class LaunchTargetTest {
    private static final String OWN_PACKAGE = "tw.ericstar.chatgptvoicelauncher";

    @Test
    public void oldInstallsUseTheVerifiedDefault() {
        LaunchTarget target = LaunchTarget.DEFAULT;
        assertNull(target.validate(OWN_PACKAGE));
        assertEquals("android.intent.action.VIEW", target.action());
        assertEquals("com.openai.chatgpt", target.packageName());
        assertEquals("https://chatgpt.com/voice", target.uri());
        assertEquals("", target.activityClass());
    }

    @Test
    public void supportsExplicitActivitiesAndOptionalUri() {
        LaunchTarget target = new LaunchTarget("org.example.app", "android.intent.action.MAIN",
                "", ".MainActivity", "android.intent.category.LAUNCHER, org.example.CUSTOM",
                "");
        assertNull(target.validate(OWN_PACKAGE));
        assertEquals("org.example.app.MainActivity", target.componentClass());
        assertEquals(Arrays.asList("android.intent.category.LAUNCHER", "org.example.CUSTOM"),
                target.categoryNames());
    }

    @Test
    public void rejectsSelfRoutingAndMismatchedComponents() {
        assertEquals(LaunchTarget.InvalidField.SELF,
                new LaunchTarget(OWN_PACKAGE, "android.intent.action.VIEW", "", "", "", "")
                        .validate(OWN_PACKAGE));
        assertEquals(LaunchTarget.InvalidField.ACTIVITY,
                new LaunchTarget("org.example", "android.intent.action.MAIN", "",
                        "org.other.MainActivity", "", "").validate(OWN_PACKAGE));
    }

    @Test
    public void rejectsMalformedFieldsAndAcceptsDataWithMime() {
        assertEquals(LaunchTarget.InvalidField.URI,
                new LaunchTarget("org.example", "android.intent.action.VIEW", "https://bad uri",
                        "", "", "").validate(OWN_PACKAGE));
        assertEquals(LaunchTarget.InvalidField.MIME,
                new LaunchTarget("org.example", "android.intent.action.VIEW", "",
                        "", "", "*/plain").validate(OWN_PACKAGE));
        assertNull(new LaunchTarget("org.example", "android.intent.action.VIEW",
                "content://org.example/document/1", "", "", "text/plain").validate(OWN_PACKAGE));
    }
}
