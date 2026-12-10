package tw.ericstar.chatgptvoicelauncher;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textview.MaterialTextView;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

final class InstalledAppPicker {
    private record App(String label, String packageName, ResolveInfo info) {}

    private final HomeActivity activity;
    private final PackageManager packageManager;

    InstalledAppPicker(HomeActivity activity) {
        this.activity = activity;
        packageManager = activity.getPackageManager();
    }

    void show(Consumer<String> onSelected) {
        LinearLayout content = activity.column();
        content.setPadding(activity.dp(20), activity.dp(8), activity.dp(20), 0);
        TextInputLayout search = new TextInputLayout(activity, null,
                com.google.android.material.R.attr.textInputOutlinedStyle);
        search.setHint(activity.getString(R.string.target_search_apps));
        TextInputEditText input = new TextInputEditText(search.getContext());
        input.setSingleLine();
        search.addView(input, new LinearLayout.LayoutParams(-1, -2));
        activity.add(content, search, 0);

        MaterialTextView empty = activity.text(R.string.target_no_apps,
                com.google.android.material.R.attr.textAppearanceBodyMedium);
        activity.add(content, empty, 12);
        ListView list = new ListView(activity);
        content.addView(list, new LinearLayout.LayoutParams(-1, activity.dp(280)));
        list.setEmptyView(empty);

        List<App> apps = launchableApps();
        ArrayAdapter<App> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1) {
            @Override
            public View getView(int position, View converted, ViewGroup parent) {
                MaterialTextView row = converted instanceof MaterialTextView
                        ? (MaterialTextView) converted
                        : activity.text(0, com.google.android.material.R.attr.textAppearanceBodyMedium);
                App app = getItem(position);
                row.setText(activity.getString(R.string.target_app_row, app.label(), app.packageName()));
                row.setMinHeight(activity.dp(56));
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                row.setPaddingRelative(activity.dp(8), activity.dp(4), activity.dp(8), activity.dp(4));
                android.graphics.drawable.Drawable icon = app.info().loadIcon(packageManager);
                icon.setBounds(0, 0, activity.dp(32), activity.dp(32));
                row.setCompoundDrawablesRelative(icon, null, null, null);
                row.setCompoundDrawablePadding(activity.dp(12));
                return row;
            }
        };
        adapter.addAll(apps);
        list.setAdapter(adapter);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                String query = text.toString().trim().toLowerCase(Locale.ROOT);
                Collection<App> matches = new ArrayList<>();
                for (App app : apps) {
                    if (app.label().toLowerCase(Locale.ROOT).contains(query)
                            || app.packageName().toLowerCase(Locale.ROOT).contains(query)) {
                        matches.add(app);
                    }
                }
                adapter.setNotifyOnChange(false);
                adapter.clear();
                adapter.addAll(matches);
                adapter.notifyDataSetChanged();
            }
            @Override public void afterTextChanged(Editable text) {}
        });

        content.setFocusableInTouchMode(true);
        content.requestFocus();
        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.target_pick_app)
                .setView(content)
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        list.setOnItemClickListener((parent, view, position, id) -> {
            onSelected.accept(adapter.getItem(position).packageName());
            dialog.dismiss();
        });
        dialog.show();
    }

    private List<App> launchableApps() {
        Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<App> apps = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        seen.add(activity.getPackageName());
        for (ResolveInfo info : packageManager.queryIntentActivities(launcher, 0)) {
            String packageName = info.activityInfo.packageName;
            if (seen.add(packageName)) {
                String label = info.activityInfo.applicationInfo.loadLabel(packageManager).toString();
                apps.add(new App(label, packageName, info));
            }
        }
        apps.sort(Comparator.comparing(App::label, java.text.Collator.getInstance())
                .thenComparing(App::packageName));
        return apps;
    }
}
