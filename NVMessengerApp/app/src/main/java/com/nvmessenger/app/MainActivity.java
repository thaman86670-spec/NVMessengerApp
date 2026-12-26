package com.nvmessenger.app;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.GeolocationPermissions;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class MainActivity extends AppCompatActivity {

    private static final String APP_URL = "https://nvmessenger.lovable.app";
    private static final String CHANNEL_MESSAGES = "nv_messages";
    private static final String CHANNEL_CALLS = "nv_calls";
    private static final int PERMISSION_REQUEST_CODE = 1001;

    private final AtomicInteger notificationId = new AtomicInteger(100);
    private WebView webView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        createNotificationChannels();
        requestRequiredPermissions();

        webView = findViewById(R.id.webView);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setGeolocationEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        webView.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String host = uri.getHost();
                if (host != null && host.contains("nvmessenger.lovable.app")) {
                    return false;
                }
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                injectWatermarkRemovalAndNotificationBridge(view);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                runOnUiThread(() -> request.grant(request.getResources()));
            }

            @Override
            public void onGeolocationPermissionsShowPrompt(
                    String origin,
                    GeolocationPermissions.Callback callback
            ) {
                callback.invoke(origin, true, false);
            }
        });

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(APP_URL);
        }
    }

    private void injectWatermarkRemovalAndNotificationBridge(WebView view) {
        String js = "(function() {" +
                "  function hideLovableBadge() {" +
                "    var badge = document.getElementById('lovable-badge');" +
                "    if (badge) { badge.style.setProperty('display', 'none', 'important'); badge.remove(); }" +
                "    var selectors = ['a[href*=\"lovable.dev\"]', 'aside#lovable-badge', '[id*=\"lovable-badge\"]'];" +
                "    selectors.forEach(function(sel) {" +
                "      document.querySelectorAll(sel).forEach(function(el) {" +
                "        if (el.textContent && el.textContent.toLowerCase().includes('lovable')) {" +
                "          el.style.setProperty('display', 'none', 'important');" +
                "        }" +
                "      });" +
                "    });" +
                "  }" +
                "  hideLovableBadge();" +
                "  var obs = new MutationObserver(hideLovableBadge);" +
                "  obs.observe(document.documentElement, { childList: true, subtree: true });" +
                "  if (!window.__nvNotifPatched) {" +
                "    window.__nvNotifPatched = true;" +
                "    var NativeNotification = function(title, options) {" +
                "      var body = (options && options.body) ? options.body : '';" +
                "      var isCall = /call|incoming|ringing/i.test(title + ' ' + body);" +
                "      if (window.AndroidBridge && window.AndroidBridge.showNotification) {" +
                "        window.AndroidBridge.showNotification(String(title || 'NV Messenger'), String(body), isCall);" +
                "      }" +
                "    };" +
                "    NativeNotification.permission = 'granted';" +
                "    NativeNotification.requestPermission = function(cb) {" +
                "      if (cb) cb('granted');" +
                "      return Promise.resolve('granted');" +
                "    };" +
                "    window.Notification = NativeNotification;" +
                "  }" +
                "})();";
        view.evaluateJavascript(js, null);
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager == null) return;

            NotificationChannel messagesChannel = new NotificationChannel(
                    CHANNEL_MESSAGES,
                    "Messages",
                    NotificationManager.IMPORTANCE_HIGH
            );
            messagesChannel.setDescription("Notifications for incoming messages");
            messagesChannel.enableVibration(true);
            manager.createNotificationChannel(messagesChannel);

            NotificationChannel callsChannel = new NotificationChannel(
                    CHANNEL_CALLS,
                    "Calls",
                    NotificationManager.IMPORTANCE_HIGH
            );
            callsChannel.setDescription("Notifications for incoming calls");
            callsChannel.enableVibration(true);
            callsChannel.setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),
                    null
            );
            manager.createNotificationChannel(callsChannel);
        }
    }

    private void requestRequiredPermissions() {
        List<String> needed = new ArrayList<>();
        String[] basePermissions = new String[]{
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        };
        for (String perm : basePermissions) {
            if (ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED) {
                needed.add(perm);
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                needed.add(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
        if (!needed.isEmpty()) {
            ActivityCompat.requestPermissions(
                    this,
                    needed.toArray(new String[0]),
                    PERMISSION_REQUEST_CODE
            );
        }
    }

    private void showNativeNotification(String title, String body, boolean isCall) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String channelId = isCall ? CHANNEL_CALLS : CHANNEL_MESSAGES;
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.sym_action_chat)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(isCall ? NotificationCompat.CATEGORY_CALL : NotificationCompat.CATEGORY_MESSAGE)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        if (isCall) {
            builder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE));
            builder.setFullScreenIntent(pendingIntent, true);
        }

        NotificationManagerCompat.from(this).notify(notificationId.incrementAndGet(), builder.build());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) {
            webView.saveState(outState);
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    public class AndroidBridge {
        @JavascriptInterface
        public void showNotification(String title, String body, boolean isCall) {
            runOnUiThread(() -> showNativeNotification(title, body, isCall));
        }
    }
}
