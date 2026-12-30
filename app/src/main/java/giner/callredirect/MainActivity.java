package giner.callredirect;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.role.RoleManager;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends Activity {

    private CheckBox enabled;
    private EditText pattern;
    private EditText replacement;
    private Button enable;
    private TextView status;
    private TextView last;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        int pad = Math.round(16 * getResources().getDisplayMetrics().density);

        LinearLayout fit = new LinearLayout(this);
        fit.setFitsSystemWindows(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        fit.addView(root, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));

        enabled = new CheckBox(this);
        enabled.setText("Enable rewrite");
        enabled.setChecked(prefs.getBoolean("enabled", true));
        root.addView(enabled);

        pattern = new EditText(this);
        pattern.setHint("Regex, e.g. ^(.*)$");
        pattern.setText(prefs.getString("pattern", ""));
        root.addView(pattern);

        replacement = new EditText(this);
        replacement.setHint("Replacement, e.g. +44$1");
        replacement.setText(prefs.getString("replacement", ""));
        root.addView(replacement);

        Button examples = new Button(this);
        examples.setText("Examples");
        examples.setOnClickListener(v -> showExamples());
        root.addView(examples);

        enable = new Button(this);
        enable.setText("Enable call redirection");
        enable.setOnClickListener(v -> startActivityForResult(
                getSystemService(RoleManager.class)
                        .createRequestRoleIntent(RoleManager.ROLE_CALL_REDIRECTION), 1));
        root.addView(enable);

        status = new TextView(this);
        status.setPadding(0, pad, 0, 0);
        root.addView(status);

        last = new TextView(this);
        last.setPadding(0, pad, 0, 0);
        root.addView(last);

        enabled.setOnCheckedChangeListener((buttonView, isChecked) -> updateStatus());

        setContentView(fit);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        last.setText(prefs.getLong("lastAt", 0) == 0
                ? "No outgoing call has reached this app yet. Make a call, then reopen this screen."
                : "Last call seen: " + prefs.getString("lastFrom", "") + " → "
                        + prefs.getString("lastTo", "") + " (" + prefs.getString("lastAction", "") + ")");
    }

    private void updateStatus() {
        boolean active = getSystemService(RoleManager.class).isRoleHeld(RoleManager.ROLE_CALL_REDIRECTION);
        enable.setVisibility(active ? View.GONE : View.VISIBLE);
        pattern.setEnabled(enabled.isChecked());
        replacement.setEnabled(enabled.isChecked());
        status.setText(!active
                ? "Inactive. Tap the button and choose this app as the call redirection app."
                : enabled.isChecked()
                ? "Active. Outgoing calls matching the regex are placed to the redirected number; dialer and call log still show the number you dialed."
                : "Redirection is enabled, but rewriting is disabled, so outgoing calls pass through unchanged.");
    }

    @Override
    protected void onPause() {
        super.onPause();
        getSharedPreferences("prefs", MODE_PRIVATE).edit()
                .putBoolean("enabled", enabled.isChecked())
                .putString("pattern", pattern.getText().toString())
                .putString("replacement", replacement.getText().toString())
                .apply();
    }

    private void showExamples() {
        List<String[]> examples = readExamples();
        if (examples.isEmpty()) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Fill the fields with an example")
                .setAdapter(new BaseAdapter() {
                    @Override
                    public int getCount() {
                        return examples.size();
                    }

                    @Override
                    public String[] getItem(int position) {
                        return examples.get(position);
                    }

                    @Override
                    public long getItemId(int position) {
                        return position;
                    }

                    @Override
                    public View getView(int position, View convertView, ViewGroup parent) {
                        View view = convertView != null ? convertView
                                : getLayoutInflater().inflate(android.R.layout.simple_list_item_2, parent, false);
                        String[] example = examples.get(position);
                        ((TextView) view.findViewById(android.R.id.text1)).setText(example[0]);
                        ((TextView) view.findViewById(android.R.id.text2)).setText(example[1] + " → " + example[2]);
                        return view;
                    }
                }, (dialog, which) -> {
                    pattern.setText(examples.get(which)[1]);
                    replacement.setText(examples.get(which)[2]);
                })
                .show();
    }

    private List<String[]> readExamples() {
        List<String[]> out = new ArrayList<>();
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                getAssets().open("examples.json"), StandardCharsets.UTF_8))) {
            for (String raw = reader.readLine(); raw != null; raw = reader.readLine()) {
                text.append(raw);
            }
            JSONArray array = new JSONArray(text.toString());
            for (int i = 0; i < array.length(); i++) {
                JSONObject example = array.getJSONObject(i);
                out.add(new String[]{
                        example.getString("name"),
                        example.getString("pattern"),
                        example.getString("replacement")});
            }
        } catch (IOException | JSONException e) {
            // Examples are optional; a malformed file leaves the fields untouched.
        }
        out.sort((a, b) -> a[0].compareToIgnoreCase(b[0]));
        return out;
    }
}
