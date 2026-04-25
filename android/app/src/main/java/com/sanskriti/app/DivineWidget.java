package com.sanskriti.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

public class DivineWidget extends AppWidgetProvider {

    private static final String PREFS_NAME = "CapacitorStorage";
    private static final String CONFIG_PREFS = "WidgetConfig";

    public static void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        SharedPreferences storagePrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences configPrefs = context.getSharedPreferences(CONFIG_PREFS, Context.MODE_PRIVATE);
        
        // Try to get per-instance data first, then fallback to global CapacitorStorage
        String title = configPrefs.getString("title_" + appWidgetId, storagePrefs.getString("_cap_widget_title", "Sanskriti"));
        String deity = configPrefs.getString("deity_" + appWidgetId, storagePrefs.getString("_cap_widget_deity", "Divine Prayer"));
        String contentText = configPrefs.getString("content_" + appWidgetId, storagePrefs.getString("_cap_widget_content", "भगवान की भक्ति का संग्रह..."));
        String trackId = configPrefs.getString("track_id_" + appWidgetId, storagePrefs.getString("_cap_widget_track_id", ""));

        // If even the fallback is empty, try to grab from pending (last requested pin)
        if (trackId.isEmpty() || trackId.equals("")) {
            title = configPrefs.getString("pending_title", title);
            deity = configPrefs.getString("pending_deity", deity);
            contentText = configPrefs.getString("pending_content", contentText);
            trackId = configPrefs.getString("pending_track_id", trackId);
        }

        // Construct the RemoteViews object
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.divine_widget);
        views.setTextViewText(R.id.widget_title, title);
        views.setTextViewText(R.id.widget_deity, deity);
        views.setTextViewText(R.id.widget_content, contentText);

        // Deep link intent
        Intent intent = new Intent(context, MainActivity.class);
        if (trackId != null && !trackId.isEmpty()) {
            intent.putExtra("track_id", trackId);
            intent.setAction("com.sanskriti.app.ACTION_OPEN_TRACK");
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(context, appWidgetId, intent, 
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent);

        appWidgetManager.updateAppWidget(appWidgetId, views);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();

        if ("com.sanskriti.app.ACTION_UPDATE_WIDGET".equals(action)) {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(new ComponentName(context, DivineWidget.class));
            for (int appWidgetId : appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId);
            }
        } else if ("com.sanskriti.app.ACTION_PINNED_WIDGET_CALLBACK".equals(action)) {
            // This is called when a widget is successfully pinned
            int appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            
            SharedPreferences prefs = context.getSharedPreferences(CONFIG_PREFS, Context.MODE_PRIVATE);
            String title = prefs.getString("pending_title", "Sanskriti");
            String deity = prefs.getString("pending_deity", "");
            String content = prefs.getString("pending_content", "");
            String trackId = prefs.getString("pending_track_id", "");

            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("title_" + appWidgetId, title);
                editor.putString("deity_" + appWidgetId, deity);
                editor.putString("content_" + appWidgetId, content);
                editor.putString("track_id_" + appWidgetId, trackId);
                editor.apply();

                // Trigger an update for this new widget immediately
                AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
                updateAppWidget(context, appWidgetManager, appWidgetId);
            }
        }
    }
}
