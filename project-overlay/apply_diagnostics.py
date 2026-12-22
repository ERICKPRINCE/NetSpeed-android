#!/usr/bin/env python3
"""Apply the NetSpeed diagnostics UI to the archive's original Java project."""
from pathlib import Path
import sys

if len(sys.argv) != 2:
    raise SystemExit("Usage: apply_diagnostics.py <NetSpeed-project-root>")

root = Path(sys.argv[1])
activity = root / "app/src/main/java/com/netspeed/meter/MainActivity.java"
manifest = root / "app/src/main/AndroidManifest.xml"

def replace_once(source: str, old: str, new: str, label: str) -> str:
    count = source.count(old)
    if count != 1:
        raise SystemExit(f"Expected exactly one match for {label}; found {count}")
    return source.replace(old, new, 1)

if not activity.is_file() or not manifest.is_file():
    raise SystemExit("The extracted archive does not look like the expected NetSpeed Android project")

s = activity.read_text(encoding="utf-8")
s = replace_once(
    s,
    "import android.content.Intent;\n",
    "import android.content.Intent;\nimport android.content.ClipData;\nimport android.content.ClipboardManager;\n",
    "clipboard imports",
)
s = replace_once(
    s,
    "import android.widget.TextView;\n",
    "import android.widget.TextView;\nimport android.widget.Toast;\n",
    "Toast import",
)
s = replace_once(
    s,
    "        prefs = new Prefs(this);\n        usage = Usage.get(this);",
    "        prefs = new Prefs(this);\n        Diagnostics.record(this, \"Main screen opened\");\n        usage = Usage.get(this);",
    "main screen event",
)
s = replace_once(
    s,
    "        if (code == REQ_NOTIFICATIONS) {\n            pokeService();",
    "        if (code == REQ_NOTIFICATIONS) {\n"
    "            Diagnostics.record(this, results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED\n"
    "                    ? \"Notification permission granted\" : \"Notification permission denied\");\n"
    "            pokeService();",
    "notification permission event",
)
s = replace_once(
    s,
    '        Ui.add(tools, Ui.button(this, "Icon not showing? Read this", v -> showHelp()), 10);',
    '        Ui.add(tools, Ui.button(this, "Icon not showing? Read this", v -> showHelp()), 10);\n'
    '        Ui.add(tools, Ui.button(this, "Diagnostics & export", v -> showDiagnostics()), 10);',
    "diagnostics button",
)
s = replace_once(
    s,
    "        prefs.setEnabled(on);\n        if (on) {",
    '        prefs.setEnabled(on);\n'
    '        Diagnostics.record(this, on ? "Meter enabled by user" : "Meter disabled by user");\n'
    "        if (on) {",
    "meter toggle event",
)
s = replace_once(
    s,
    "            wantOverlay = true;",
    '            Diagnostics.record(this, "Overlay permission requested");\n            wantOverlay = true;',
    "overlay permission event",
)
s = replace_once(
    s,
    "        prefs.setOverlay(on);\n        pokeService();",
    '        prefs.setOverlay(on);\n'
    '        Diagnostics.record(this, on ? "Floating speed enabled" : "Floating speed disabled");\n'
    "        pokeService();",
    "overlay toggle event",
)
s = replace_once(
    s,
    "        } catch (RuntimeException ignored) {",
    "        } catch (RuntimeException e) {\n"
    '            Diagnostics.record(this, "Service start rejected (" + e.getClass().getSimpleName() + ")");',
    "service start failure event",
)
diagnostics_methods = '''
    private void showDiagnostics() {
        final String report = Diagnostics.buildReport(this, prefs, usage);
        TextView body = Ui.text(this, report, 12, Ui.TEXT, false);
        body.setTextIsSelectable(true);
        body.setPadding(Ui.dp(this, 12), Ui.dp(this, 8), Ui.dp(this, 12), Ui.dp(this, 8));
        ScrollView content = new ScrollView(this);
        content.setFillViewport(false);
        content.addView(body, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(this, DIALOG_THEME)
                .setTitle("NetSpeed diagnostics")
                .setView(content)
                .setPositiveButton("Share report", (dialog, which) -> shareDiagnostics(report))
                .setNeutralButton("Copy", (dialog, which) -> copyDiagnostics(report))
                .setNegativeButton("Close", null)
                .show();
    }

    private void shareDiagnostics(String report) {
        Diagnostics.record(this, "Diagnostics report shared by user");
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "NetSpeed diagnostics");
        send.putExtra(Intent.EXTRA_TEXT, report);
        try {
            startActivity(Intent.createChooser(send, "Share NetSpeed diagnostics"));
        } catch (ActivityNotFoundException ignored) {
            Toast.makeText(this, "No app is available to share the report", Toast.LENGTH_LONG).show();
        }
    }

    private void copyDiagnostics(String report) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("NetSpeed diagnostics", report));
            Diagnostics.record(this, "Diagnostics report copied to clipboard");
            Toast.makeText(this, "Diagnostics copied", Toast.LENGTH_SHORT).show();
        }
    }

'''
s = replace_once(
    s,
    "    /** Starts the first intent that some installed app can handle. */",
    diagnostics_methods + "    /** Starts the first intent that some installed app can handle. */",
    "diagnostics screen methods",
)
activity.write_text(s, encoding="utf-8")

m = manifest.read_text(encoding="utf-8")
m = replace_once(
    m,
    '<manifest xmlns:android="http://schemas.android.com/apk/res/android">\n',
    '<manifest xmlns:android="http://schemas.android.com/apk/res/android">\n'
    '\n    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />\n',
    "connectivity permission",
)
manifest.write_text(m, encoding="utf-8")

print("Applied diagnostics source and UI successfully.")
