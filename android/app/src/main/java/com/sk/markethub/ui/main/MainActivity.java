package com.sk.markethub.ui.main;

import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.sk.markethub.R;
import com.sk.markethub.api.ApiClient;
import com.sk.markethub.ui.cart.CartFragment;
import com.sk.markethub.ui.catalog.CatalogFragment;
import com.sk.markethub.ui.orders.OrdersFragment;
import com.sk.markethub.ui.portals.PortalsFragment;
import com.sk.markethub.util.UpdateManager;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);

        replaceFragment(new CatalogFragment());

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_catalog) {
                replaceFragment(new CatalogFragment());
                return true;
            } else if (id == R.id.nav_cart) {
                replaceFragment(new CartFragment());
                return true;
            } else if (id == R.id.nav_orders) {
                replaceFragment(new OrdersFragment());
                return true;
            } else if (id == R.id.nav_portals) {
                replaceFragment(new PortalsFragment());
                return true;
            }
            return false;
        });

        checkForAppUpdatesAndMaintenance();
        startKeepAlivePinger();
    }

    private void startKeepAlivePinger() {
        new Thread(() -> {
            while (!isFinishing()) {
                try {
                    ApiClient.getService().getCategories().execute();
                    Thread.sleep(240000); // Ping every 4 minutes to keep Render container awake
                } catch (Exception ignored) {}
            }
        }).start();
    }

    private void checkForAppUpdatesAndMaintenance() {
        UpdateManager.checkDeploymentAndUpdates(this, new UpdateManager.UpdateCheckCallback() {
            @Override
            public void onMaintenanceActive(String message) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("🇮🇳 SK-MarketHub Server Maintenance")
                        .setMessage(message != null ? message : "SK-MarketHub is being updated. Please wait while we deploy the latest improvements.")
                        .setCancelable(false)
                        .setPositiveButton("Retry Status", (dialog, which) -> checkForAppUpdatesAndMaintenance())
                        .show();
            }

            @Override
            public void onUpdateAvailable(String versionName, String releaseNotes, String downloadUrl) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("🚀 Update Available: v" + versionName)
                        .setMessage(releaseNotes != null ? releaseNotes : "A new version of SK-MarketHub is available!")
                        .setCancelable(false)
                        .setPositiveButton("Update Now", (dialog, which) -> {
                            UpdateManager.startApkDownload(MainActivity.this, downloadUrl);
                        })
                        .setNegativeButton("Later", null)
                        .show();
            }

            @Override
            public void onNormalOperation() {}
        });
    }

    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.mainContainer, fragment)
                .commit();
    }
}
