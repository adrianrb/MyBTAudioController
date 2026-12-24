package com.peining.peip9001;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.widget.Button;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class MainActivityRobolectricSmokeTest {

    @Test
    public void launchesWithDefaultState() {
        MainActivity activity = Robolectric.buildActivity(MainActivity.class).setup().get();
        assertNotNull(activity);
        Button scan = activity.findViewById(R.id.scan_button);
        assertEquals(activity.getString(R.string.scan), scan.getText().toString());
    }
}
