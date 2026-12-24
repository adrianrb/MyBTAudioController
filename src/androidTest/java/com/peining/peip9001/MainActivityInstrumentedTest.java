package com.peining.peip9001;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.Intents.intending;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.app.Activity;
import android.app.Instrumentation;
import android.app.UiAutomation;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.ParcelFileDescriptor;
import android.provider.Settings;
import android.widget.TextView;
import android.widget.LinearLayout;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.GrantPermissionRule;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;

/**
 * On-device UI and lifecycle tests for {@link MainActivity}.
 *
 * <p>Bluetooth permissions are granted by {@link GrantPermissionRule}; the tests
 * that talk to the real Bluetooth stack save and restore the adapter state.
 */
@RunWith(AndroidJUnit4.class)
public class MainActivityInstrumentedTest {

    @Rule
    public GrantPermissionRule permissions = GrantPermissionRule.grant(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT);

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    private Context context;
    private BluetoothAdapter adapter;
    private boolean bluetoothWasEnabled;
    private boolean bluetoothChanged;

    @Before
    public void setUp() throws Exception {
        context = ApplicationProvider.getApplicationContext();
        BluetoothManager manager =
                (BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE);
        adapter = manager == null ? null : manager.getAdapter();
        if (adapter != null) {
            bluetoothWasEnabled = adapter.isEnabled();
        }
        Intents.init();
    }

    @After
    public void tearDown() throws Exception {
        Intents.release();
        if (bluetoothChanged && adapter != null) {
            setBluetoothState(bluetoothWasEnabled);
        }
    }

    @Test
    public void launch_showsDefaultUiAndStrings() {
        assertEquals(context.getString(R.string.ready), viewText(R.id.status_text));
        assertEquals(context.getString(R.string.disconnected),
                viewText(R.id.connection_text));
        assertEquals(context.getString(R.string.battery_unknown),
                viewText(R.id.battery_text));
        assertEquals(context.getString(R.string.scan), viewText(R.id.scan_button));
        assertEquals(context.getString(R.string.disconnect),
                viewText(R.id.disconnect_button));
        assertEquals(context.getString(R.string.previous), viewText(R.id.previous_button));
        assertEquals(context.getString(R.string.play_pause),
                viewText(R.id.play_pause_button));
        assertEquals(context.getString(R.string.next), viewText(R.id.next_button));
        assertEquals(context.getString(R.string.volume_down),
                viewText(R.id.volume_down_button));
        assertEquals(context.getString(R.string.volume_up), viewText(R.id.volume_up_button));
        assertEquals(context.getString(R.string.bluetooth_settings),
                viewText(R.id.bluetooth_settings_button));

        onView(withId(R.id.status_text)).check(matches(withText(R.string.ready)));
        onView(withId(R.id.connection_text))
                .check(matches(withText(R.string.disconnected)));
        onView(withId(R.id.scan_button)).check(matches(withText(R.string.scan)));

        activityRule.getScenario().onActivity(activity -> {
            assertEquals(0, ((LinearLayout) activity.findViewById(R.id.device_list))
                    .getChildCount());
            assertEquals(0, ((LinearLayout) activity.findViewById(R.id.gatt_list))
                    .getChildCount());
        });
    }

    @Test
    public void mediaButtons_clickWithoutCrashingOrChangingStatus() {
        onView(withId(R.id.previous_button)).perform(scrollTo(), click());
        onView(withId(R.id.play_pause_button)).perform(scrollTo(), click());
        onView(withId(R.id.next_button)).perform(scrollTo(), click());

        assertEquals(context.getString(R.string.ready), viewText(R.id.status_text));
        onView(withId(R.id.status_text)).check(matches(isDisplayed()));
    }

    @Test
    public void volumeButtons_adjustMusicStreamAndPreserveOriginalVolume()
            throws Exception {
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        int original = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
        int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int min = 0;
        int target = Math.max(min, Math.min(max, Math.max(min + 1, original)));
        if (target >= max) {
            target = Math.max(min, max - 1);
        }
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0);
        try {
            int beforeUp = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
            onView(withId(R.id.volume_up_button)).perform(scrollTo(), click());
            int afterUp = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
            if (beforeUp < max) {
                assertTrue("Volume up should raise STREAM_MUSIC", afterUp > beforeUp);
            } else {
                assertEquals(beforeUp, afterUp);
            }

            onView(withId(R.id.volume_down_button)).perform(scrollTo(), click());
            int afterDown = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
            assertTrue("Volume down should lower STREAM_MUSIC", afterDown < afterUp);
        } finally {
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, original, 0);
        }
        assertEquals(original, audio.getStreamVolume(AudioManager.STREAM_MUSIC));
    }

    @Test
    public void disconnectButton_resetsUiState() {
        onView(withId(R.id.disconnect_button)).perform(scrollTo(), click());

        assertEquals(context.getString(R.string.disconnected),
                viewText(R.id.connection_text));
        assertEquals(context.getString(R.string.battery_unknown),
                viewText(R.id.battery_text));
        activityRule.getScenario().onActivity(activity -> {
            assertEquals(0, ((LinearLayout) activity.findViewById(R.id.gatt_list))
                    .getChildCount());
        });
    }

    @Test
    public void bluetoothSettingsButton_opensBluetoothSettingsIntent() {
        intending(hasAction(Settings.ACTION_BLUETOOTH_SETTINGS))
                .respondWith(new Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null));

        onView(withId(R.id.bluetooth_settings_button)).perform(scrollTo(), click());

        intended(hasAction(Settings.ACTION_BLUETOOTH_SETTINGS));
    }

    @Test
    public void onActivityResult_bluetoothEnableCanceled_showsDisabled() {
        activityRule.getScenario().onActivity(activity -> activity.onActivityResult(
                101,
                Activity.RESULT_CANCELED,
                null));

        assertEquals(context.getString(R.string.bluetooth_disabled),
                viewText(R.id.status_text));
    }

    @Test
    public void onActivityResult_wrongRequestCode_isIgnored() {
        activityRule.getScenario().onActivity(activity -> activity.onActivityResult(
                999,
                Activity.RESULT_OK,
                null));

        assertEquals(context.getString(R.string.ready), viewText(R.id.status_text));
    }

    @Test
    public void scanButton_realScanStartsAndStops() throws Exception {
        assertTrue("Bluetooth is required for the scan test", adapter != null);
        if (!adapter.isEnabled()) {
            setBluetoothStateAfterSetUp(true);
        }
        assertTrue("Bluetooth must be enabled", adapter.isEnabled());

        onView(withId(R.id.scan_button)).perform(scrollTo(), click());

        // With permissions and Bluetooth enabled the button must enter scanning state.
        String scanningLabel = context.getString(R.string.stop_scan);
        String scanLabel = context.getString(R.string.scan);
        long deadline = System.currentTimeMillis() + 5_000;
        while (System.currentTimeMillis() < deadline
                && !scanningLabel.equals(viewText(R.id.scan_button))) {
            Thread.sleep(100);
        }
        assertEquals(scanningLabel, viewText(R.id.scan_button));
        String statusWhileScanning = viewText(R.id.status_text);
        assertTrue(
                "Unexpected scanning status: " + statusWhileScanning,
                statusWhileScanning.equals(context.getString(R.string.scanning_all))
                        || statusWhileScanning.equals(
                                context.getString(R.string.scanning_classic))
                        || statusWhileScanning.equals(
                                context.getString(R.string.scanning_ble)));

        // Tapping again stops both scans and shows the results summary.
        onView(withId(R.id.scan_button)).perform(scrollTo(), click());
        assertEquals(scanLabel, viewText(R.id.scan_button));
        String summary = viewText(R.id.status_text);
        assertTrue(
                "Unexpected post-scan status: " + summary,
                summary.equals(context.getString(R.string.no_devices_found))
                        || summary.contains("dispositivo")
                        || summary.equals(context.getString(R.string.permission_required))
                        || summary.equals(context.getString(R.string.scanner_unavailable)));
        onView(withId(R.id.scan_button)).check(matches(withText(R.string.scan)));
    }

    @Test
    public void recreate_afterLaunch_showsDefaultState() {
        activityRule.getScenario().recreate();

        assertEquals(context.getString(R.string.ready), viewText(R.id.status_text));
        assertEquals(context.getString(R.string.disconnected),
                viewText(R.id.connection_text));
        assertEquals(context.getString(R.string.scan), viewText(R.id.scan_button));
        onView(withId(R.id.scan_button)).check(matches(withText(R.string.scan)));
    }

    // ------------------------------------------------------------- helpers

    private String viewText(int id) {
        final String[] result = new String[1];
        activityRule.getScenario().onActivity(activity -> result[0] =
                ((TextView) activity.findViewById(id)).getText().toString());
        return result[0];
    }

    private void setBluetoothStateAfterSetUp(boolean enabled) throws Exception {
        bluetoothChanged = true;
        setBluetoothState(enabled);
    }

    private void setBluetoothState(boolean enabled) throws Exception {
        UiAutomation automation =
                androidx.test.platform.app.InstrumentationRegistry
                        .getInstrumentation().getUiAutomation();
        runShell(automation, "cmd bluetooth_manager " + (enabled ? "enable" : "disable"));
        long deadline = System.currentTimeMillis() + 15_000;
        while (System.currentTimeMillis() < deadline && adapter.isEnabled() != enabled) {
            Thread.sleep(200);
        }
    }

    private static String runShell(UiAutomation automation, String command)
            throws Exception {
        try (ParcelFileDescriptor descriptor =
                     automation.executeShellCommand(command);
             FileInputStream input = new FileInputStream(descriptor.getFileDescriptor())) {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return output.toString(StandardCharsets.UTF_8.name());
        }
    }
}
