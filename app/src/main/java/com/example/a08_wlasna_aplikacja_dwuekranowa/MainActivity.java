
package com.example.a08_wlasna_aplikacja_dwuekranowa;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {

    private final ActivityResultLauncher<Intent> summaryLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK
                                && result.getData() != null) {

                            String number = result.getData().getStringExtra(
                                    SummaryActivity.EXTRA_NUMBER
                            );

                            Snackbar.make(
                                    findViewById(R.id.main),
                                    getString(R.string.order_number, number),
                                    Snackbar.LENGTH_LONG
                            ).show();
                        }
                    });

    private Spinner spSize;
    private CheckBox cbCheese, cbMushroom, cbSalami;
    private EditText etAddress;

    private ScrollView sectionForm;
    private ScrollView sectionSettings;
    private Toolbar toolbar;

    private SwitchCompat switchNotifications;
    private SwitchCompat switchDarkMode;
    private SwitchCompat switchSound;
    private SwitchCompat switchAutoSave;

    private TextView tvSettingsSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle("Zamówienie pizzy");

        spSize = findViewById(R.id.spSize);
        cbCheese = findViewById(R.id.cbCheese);
        cbMushroom = findViewById(R.id.cbMushroom);
        cbSalami = findViewById(R.id.cbSalami);
        etAddress = findViewById(R.id.etAddress);

        sectionForm = findViewById(R.id.sectionForm);
        sectionSettings = findViewById(R.id.sectionSettings);

        switchNotifications = findViewById(R.id.switchNotifications);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        switchSound = findViewById(R.id.switchSound);
        switchAutoSave = findViewById(R.id.switchAutoSave);

        tvSettingsSummary = findViewById(R.id.tvSettingsSummary);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.sizes,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spSize.setAdapter(adapter);

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            if (etAddress.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, "Podaj adres", Toast.LENGTH_SHORT).show();
                return;
            }

            openSummary();
        });

        findViewById(R.id.btnAbout).setOnClickListener(v -> {
            startActivity(new Intent(this, AboutActivity.class));
        });

        setUpBottomNavigation();
        setUpSettingsListeners();
        updateSettingsSummary();
    }

    private void setUpBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_form) {
                sectionForm.setVisibility(View.VISIBLE);
                sectionSettings.setVisibility(View.GONE);
                setTitle("Zamówienie pizzy");
                return true;
            }

            if (item.getItemId() == R.id.nav_settings) {
                sectionForm.setVisibility(View.GONE);
                sectionSettings.setVisibility(View.VISIBLE);
                setTitle("Ustawienia");
                return true;
            }

            return false;
        });
    }

    private void setUpSettingsListeners() {
        switchNotifications.setOnCheckedChangeListener(
                (buttonView, isChecked) -> updateSettingsSummary()
        );

        switchDarkMode.setOnCheckedChangeListener(
                (buttonView, isChecked) -> updateSettingsSummary()
        );

        switchSound.setOnCheckedChangeListener(
                (buttonView, isChecked) -> updateSettingsSummary()
        );

        switchAutoSave.setOnCheckedChangeListener(
                (buttonView, isChecked) -> updateSettingsSummary()
        );
    }

    private void updateSettingsSummary() {
        StringBuilder summary = new StringBuilder(
                "Włączone ustawienia:\n"
        );

        if (switchNotifications.isChecked()) {
            summary.append("• Powiadomienia\n");
        }

        if (switchDarkMode.isChecked()) {
            summary.append("• Tryb ciemny\n");
        }

        if (switchSound.isChecked()) {
            summary.append("• Dźwięki\n");
        }

        if (switchAutoSave.isChecked()) {
            summary.append("• Automatyczny zapis\n");
        }

        if (summary.toString().equals("Włączone ustawienia:\n")) {
            summary.append("Brak");
        }

        tvSettingsSummary.setText(summary.toString());
    }

    private void resetSettings() {
        switchNotifications.setChecked(true);
        switchDarkMode.setChecked(false);
        switchSound.setChecked(true);
        switchAutoSave.setChecked(false);

        updateSettingsSummary();

        Toast.makeText(
                this,
                "Przywrócono ustawienia domyślne",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void showResetConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Przywróć ustawienia")
                .setMessage(
                        "Czy na pewno chcesz przywrócić ustawienia domyślne?"
                )
                .setPositiveButton("Tak", (dialog, which) -> resetSettings())
                .setNegativeButton("Anuluj", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_clear) {
            clearForm();
            return true;
        }

        if (id == R.id.action_share) {
            shareApp();
            return true;
        }

        if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }

        if (id == R.id.action_reset_settings) {
            showResetConfirmation();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void clearForm() {
        spSize.setSelection(0);
        cbCheese.setChecked(false);
        cbMushroom.setChecked(false);
        cbSalami.setChecked(false);
        etAddress.setText("");

        Toast.makeText(
                this,
                "Formularz wyczyszczony",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void shareApp() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(
                Intent.EXTRA_TEXT,
                "Zamów pyszną pizzę w naszej aplikacji!"
        );

        startActivity(Intent.createChooser(intent, "Udostępnij przez"));
    }

    private void openSummary() {
        StringBuilder toppings = new StringBuilder();

        if (cbCheese.isChecked()) {
            toppings.append("ser ");
        }

        if (cbMushroom.isChecked()) {
            toppings.append("pieczarki ");
        }

        if (cbSalami.isChecked()) {
            toppings.append("salami ");
        }

        if (toppings.length() == 0) {
            toppings.append("brak");
        }

        int price = 20 + (spSize.getSelectedItemPosition() * 5);

        if (cbCheese.isChecked()) {
            price += 3;
        }

        if (cbMushroom.isChecked()) {
            price += 4;
        }

        if (cbSalami.isChecked()) {
            price += 5;
        }

        Intent intent = new Intent(this, SummaryActivity.class);

        intent.putExtra(
                SummaryActivity.EXTRA_SIZE,
                spSize.getSelectedItem().toString()
        );

        intent.putExtra(
                SummaryActivity.EXTRA_TOPPINGS,
                toppings.toString().trim()
        );

        intent.putExtra(
                SummaryActivity.EXTRA_ADDRESS,
                etAddress.getText().toString().trim()
        );

        intent.putExtra(SummaryActivity.EXTRA_PRICE, price);

        summaryLauncher.launch(intent);
    }
}
