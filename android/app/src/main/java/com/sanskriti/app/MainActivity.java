package com.sanskriti.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.webkit.JavascriptInterface;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    // Static variable to survive until the bridge is ready to pull it
    private static String launchTrackId = null;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Register a direct JavascriptInterface to bypass Capacitor plugin issues
        getBridge().getWebView().addJavascriptInterface(new SanskritiBridge(this), "SanskritiBridge");
        
        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent != null && "com.sanskriti.app.ACTION_OPEN_TRACK".equals(intent.getAction())) {
            String trackId = intent.getStringExtra("track_id");
            if (trackId != null) {
                launchTrackId = trackId; // Store for app to pull on mount
                Log.d("MainActivity", "Stored launchTrackId for cold start: " + trackId);
                
                // Also attempt immediate dispatch if the app is already running
                String js = "window.dispatchEvent(new CustomEvent('open-track-from-widget', { detail: { id: '" + trackId + "' } }));";
                getBridge().getWebView().evaluateJavascript(js, null);
            }
        }
    }

    /**
     * Direct bridge for Sanskriti app to handle native calls like Widget Pinning.
     */
    public class SanskritiBridge {
        Context mContext;

        SanskritiBridge(Context c) {
            mContext = c;
        }

        @JavascriptInterface
        public String getLaunchData() {
            // Returns the stored launch ID and clears it
            String data = launchTrackId;
            launchTrackId = null;
            Log.d("SanskritiBridge", "getLaunchData called, returning: " + data);
            return data;
        }

        @JavascriptInterface
        public void pinWidget(String title, String deity, String content, String trackId) {
            Log.d("SanskritiBridge", "pinWidget called for: " + title);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                AppWidgetManager appWidgetManager = mContext.getSystemService(AppWidgetManager.class);
                ComponentName myProvider = new ComponentName(mContext, DivineWidget.class);

                if (appWidgetManager != null && appWidgetManager.isRequestPinAppWidgetSupported()) {
                    // Update metadata for the upcoming widget
                    SharedPreferences prefs = mContext.getSharedPreferences("WidgetConfig", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("pending_title", title);
                    editor.putString("pending_deity", deity);
                    editor.putString("pending_content", content);
                    editor.putString("pending_track_id", trackId);
                    editor.apply();

                    Intent pinnedWidgetCallbackIntent = new Intent(mContext, DivineWidget.class);
                    pinnedWidgetCallbackIntent.setAction("com.sanskriti.app.ACTION_PINNED_WIDGET_CALLBACK");
                    pinnedWidgetCallbackIntent.putExtra("pending_track_id", trackId);
                    
                    int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
                    PendingIntent successCallback = PendingIntent.getBroadcast(mContext, 0, pinnedWidgetCallbackIntent, flags);

                    appWidgetManager.requestPinAppWidget(myProvider, null, successCallback);
                }
            }
        }
    }
}
