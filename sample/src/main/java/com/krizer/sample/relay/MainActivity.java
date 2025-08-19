package com.krizer.sample.relay;

import android.os.Bundle;
import android.util.Log;
import android.widget.ToggleButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.krizer.gpio.Gpio;
import com.krizer.gpio.GpioController;

import java.util.concurrent.TimeoutException;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private GpioController gpioController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ToggleButton toggleButton = findViewById(R.id.tgRelay);
        toggleButton.setOnCheckedChangeListener((buttonView, isChecked) -> changeGpio(isChecked));

        gpioController = GpioController.getInstance(this);
        Gpio relay = gpioController.create("a1", "", 1); // name:whatever, address:for gpio-in, num:gpio index(important)
        relay.init();

        try {
            gpioController.writeAll();
        } catch (InterruptedException | TimeoutException e) {
            Log.e(TAG, "onCreate: ", e);
        }
    }

    private void changeGpio(boolean b) {
        Gpio gpio = gpioController.getGpio("a1");
        gpio.setActive(b ? Gpio.ACTIVE_HIGH : Gpio.ACTIVE_LOW);
        try {
            gpioController.writeOnce(gpio);
        } catch (InterruptedException | TimeoutException e) {
            Log.e(TAG, "changeGpio: ", e);
        }
    }
}