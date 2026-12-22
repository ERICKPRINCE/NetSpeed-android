package com.netspeed.meter;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.TrafficStats;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Local-only diagnostic collection and a short, user-shareable event history. */
final class Diagnostics {
    private static final String STORE = "diagnostics";
    private static final String EVENTS = "events";
    private static final int MAX_EVENTS = 40;

    private Diagnostics() {}

    static synchronized void record(Context context, String event) {
        if (context == null || event == null || event.trim().isEmpty()) return;
        SharedPreferences sp = context.getApplicationContext()
                .getSharedPreferences(STORE, Context.MODE_PRIVATE);
        String existing = sp.getString(EVENTS, "");
        List<String> rows = new ArrayList<>();
        if (!existing.isEmpty()) {
            for (String row : existing.split("\\n")) {
                if (!row.trim().isEmpty()) rows.add(row);
            }
        }
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
                .format(new Date());
        rows.add(time + "  " + event.replace('\n', ' '));
        while (rows.size() > MAX_EVENTS) rows.remove(0);
        StringBuilder value = new StringBuilder();
        for (String row : rows) {
            if (value.length() > 0) value.append('\n');
            value.append(row);
        }
        sp.edit().putString(EVENTS, value.toString()).apply();
    }

    static String buildReport(Context context, Prefs prefs, Usage usage) {
        StringBuilder out = new StringBuilder();
        out.append("NetSpeed diagnostics\n");
        out.append("Generated: ").append(new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss z", Locale.US).format(new Date())).append("\n\n");

        out.append("APP\n");
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            out.append("Package: ").append(context.getPackageName()).append('\n');
            out.append("Version: ").append(info.versionName == null ? "unknown" : info.versionName)
                    .append(" (code ").append(Build.VERSION.SDK_INT >= 28
                            ? info.getLongVersionCode() : info.versionCode).append(")\n");
        } catch (PackageManager.NameNotFoundException e) {
            out.append("Package info: unavailable\n");
        }
        boolean debuggable = (context.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        out.append("Build: ").append(debuggable ? "debuggable" : "non-debuggable").append("\n\n");

        out.append("DEVICE\n");
        out.append("Manufacturer/model: ").append(Build.MANUFACTURER).append(" / ")
                .append(Build.MODEL).append('\n');
        out.append("Android: ").append(Build.VERSION.RELEASE)
                .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        if (Build.VERSION.SDK_INT >= 23) {
            out.append("Security patch: ").append(Build.VERSION.SECURITY_PATCH).append('\n');
        }
        out.append("Locale: ").append(Locale.getDefault().toLanguageTag()).append("\n\n");

        out.append("PERMISSIONS / SYSTEM\n");
        out.append("Notifications enabled: ").append(notificationsEnabled(context)).append('\n');
        if (Build.VERSION.SDK_INT >= 33) {
            out.append("POST_NOTIFICATIONS: ").append(
                    context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                            == PackageManager.PERMISSION_GRANTED ? "granted" : "not granted").append('\n');
        } else {
            out.append("POST_NOTIFICATIONS: not required on this Android version\n");
        }
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        NotificationChannel channel = nm == null ? null : nm.getNotificationChannel(SpeedService.CHANNEL);
        out.append("Notification channel: ");
        if (channel == null) {
            out.append("missing\n");
        } else {
            out.append("present, importance=").append(channel.getImportance()).append('\n');
        }
        out.append("Display over other apps: ").append(
                Settings.canDrawOverlays(context) ? "granted" : "not granted").append('\n');
        PowerManager pm = context.getSystemService(PowerManager.class);
        out.append("Ignoring battery optimizations: ").append(pm != null
                && pm.isIgnoringBatteryOptimizations(context.getPackageName()) ? "yes" : "no").append('\n');
        out.append("Power saver: ").append(pm != null && pm.isPowerSaveMode() ? "on" : "off/unknown")
                .append("\n\n");

        out.append("CONNECTIVITY (no addresses or network names collected)\n");
        appendConnectivity(out, context);
        out.append("\nTRAFFIC COUNTERS\n");
        out.append("Total RX/TX counters: ").append(TrafficStats.getTotalRxBytes() != TrafficStats.UNSUPPORTED
                && TrafficStats.getTotalTxBytes() != TrafficStats.UNSUPPORTED ? "supported" : "unsupported")
                .append('\n');
        out.append("Mobile RX/TX counters: ").append(TrafficStats.getMobileRxBytes() != TrafficStats.UNSUPPORTED
                && TrafficStats.getMobileTxBytes() != TrafficStats.UNSUPPORTED ? "supported" : "unsupported")
                .append("\n\n");

        out.append("NETSPEED SETTINGS\n");
        out.append("Meter enabled in settings: ").append(prefs.enabled()).append('\n');
        out.append("Floating speed enabled in settings: ").append(prefs.overlay()).append('\n');
        out.append("Overlay permission: ").append(Settings.canDrawOverlays(context)).append('\n');
        out.append("Overlay position locked: ").append(prefs.lock()).append('\n');
        out.append("Start on boot: ").append(prefs.boot()).append('\n');
        out.append("Units: ").append(prefs.bits() ? "bits/s" : "bytes/s").append('\n');
        String[] modes = {"download", "upload", "total"};
        int mode = prefs.iconMode();
        out.append("Status icon mode: ").append(mode >= 0 && mode < modes.length ? modes[mode] : "unknown")
                .append('\n');
        long[] totals = usage.today();
        out.append("Today's measured traffic: down ").append(Fmt.size(totals[0]))
                .append(", up ").append(Fmt.size(totals[1])).append('\n');
        out.append("Today's mobile traffic: down ").append(Fmt.size(totals[2]))
                .append(", up ").append(Fmt.size(totals[3])).append("\n\n");

        out.append("RECENT APP EVENTS (latest ").append(MAX_EVENTS).append(")\n");
        String events = context.getSharedPreferences(STORE, Context.MODE_PRIVATE).getString(EVENTS, "");
        out.append(events.isEmpty() ? "No recorded events." : events).append('\n');
        out.append("\nPrivacy: this report does not include IP addresses, Wi-Fi names, contacts, or browsing data.\n");
        out.append("NetSpeed does not request the INTERNET permission; sharing happens only after you choose an app.\n");
        return out.toString();
    }

    private static boolean notificationsEnabled(Context context) {
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        return nm != null && nm.areNotificationsEnabled();
    }

    private static void appendConnectivity(StringBuilder out, Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            out.append("Connectivity service: unavailable\n");
            return;
        }
        Network active = cm.getActiveNetwork();
        NetworkCapabilities caps = active == null ? null : cm.getNetworkCapabilities(active);
        if (caps == null) {
            out.append("Active network: none / unavailable\n");
            return;
        }
        List<String> transports = new ArrayList<>();
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) transports.add("Wi-Fi");
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) transports.add("cellular");
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) transports.add("Ethernet");
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) transports.add("VPN");
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH)) transports.add("Bluetooth");
        if (transports.isEmpty()) transports.add("other");
        out.append("Active transport: ").append(String.join(", ", transports)).append('\n');
        out.append("Internet capability: ").append(caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
                .append('\n');
        out.append("Validated by Android: ").append(caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
                .append('\n');
        out.append("Metered: ").append(cm.isActiveNetworkMetered()).append('\n');
    }
}
