package com.chaquo.python.console;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import android.widget.Toast;

import com.chaquo.python.Python;

import java.io.File;

public class LocalService extends Service {
    private NotificationManager mNM;

    // Unique Identification Number for the Notification.
    // We use it on Notification start, and to cancel it.
    private int NOTIFICATION = R.string.local_service_started;

    /**
     * Class for clients to access.  Because we know this service always
     * runs in the same process as its clients, we don't need to deal with
     * IPC.
     */
    public class LocalBinder extends Binder {
        public LocalService getService() {
            return LocalService.this;
        }
    }

    @Override
    public void onCreate() {
        mNM = (NotificationManager)getSystemService(NOTIFICATION_SERVICE);

        py = Python.getInstance();

        baseDir = this.getFilesDir().getPath();
        filesDir = this.getFilesDir().getPath() + "/" + "copyparty_storage";

        // Display a notification about us starting.  We put an icon in the status bar.
        showNotification();
    }

    Python py;
    public static String baseDir;
    public static String filesDir;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.i("LocalService", "Received start id " + startId + ": " + intent);

        try{
            var configFile = new File(baseDir, "copyparty.conf");
            py.getModule("server").callAttr("set_dir", baseDir);
            if (configFile.exists())
                py.getModule("server").callAttr("start", configFile.getAbsolutePath());
            else
                py.getModule("server").callAttr("start", filesDir);
        }
        catch(Exception e){
            var b = e;
        }

        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        // Cancel the persistent notification.
        mNM.cancel(NOTIFICATION);

        try{
            py.getModule("server").callAttr("stop");
        }
        catch(Exception e){
            var b = e;
            triggerRebirth(this);
        }

        // Tell the user we stopped.
        Toast.makeText(this, R.string.local_service_stopped, Toast.LENGTH_SHORT).show();
    }

    // Source - https://stackoverflow.com/a/46848226
    // Posted by android_dev, modified by community. See post 'Timeline' for change history
    // Retrieved 2026-12-17, License - CC BY-SA 4.0
    public void triggerRebirth(Context context) {
        PackageManager packageManager = context.getPackageManager();
        Intent intent = packageManager.getLaunchIntentForPackage(context.getPackageName());
        ComponentName componentName = intent.getComponent();
        Intent mainIntent = Intent.makeRestartActivityTask(componentName);
        // Required for API 34 and later
        // Ref: https://developer.android.com/about/versions/14/behavior-changes-14#safer-intents
        mainIntent.setPackage(context.getPackageName());
        context.startActivity(mainIntent);
        Runtime.getRuntime().exit(0);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }

    // This is the object that receives interactions from clients.  See
    // RemoteService for a more complete example.
    private final IBinder mBinder = new LocalBinder();

    /**
     * Show a notification while this service is running.
     */
    private void showNotification() {
        // In this sample, we'll use the same text for the ticker and the expanded notification
        CharSequence text = getText(R.string.local_service_started);

        // The PendingIntent to launch our activity if the user selects this notification
        PendingIntent contentIntent = PendingIntent.getActivity(this, 0,
                new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Create the NotificationChannel.
            var mChannel = new NotificationChannel("ServerNotifs", "server status", NotificationManager.IMPORTANCE_DEFAULT);
            mChannel.setDescription("service state notif");
            // Register the channel with the system. You can't change the importance
            // or other notification behaviors after this.
            var notificationManager =
                    this.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(mChannel);

            Notification notification = new Notification.Builder(this, "ServerNotifs")
                    .setSmallIcon(R.drawable.play_arrow_24px)  // the status icon
                    .setTicker(text)  // the status text
                    .setWhen(System.currentTimeMillis())  // the time stamp
                    .setContentTitle(getText(R.string.local_service_label))  // the label of the entry
                    .setContentText(text)  // the contents of the entry
                    .setContentIntent(contentIntent)  // The intent to send when the entry is clicked
                    .build();

            mNM.notify(NOTIFICATION, notification);
        }
        else{
            // Set the info for the views that show in the notification panel.
            Notification notification = new Notification.Builder(this)
                    .setSmallIcon(R.drawable.play_arrow_24px)  // the status icon
                    .setTicker(text)  // the status text
                    .setWhen(System.currentTimeMillis())  // the time stamp
                    .setContentTitle(getText(R.string.local_service_label))  // the label of the entry
                    .setContentText(text)  // the contents of the entry
                    .setContentIntent(contentIntent)  // The intent to send when the entry is clicked
                    .build();

            // Send the notification.
            mNM.notify(NOTIFICATION, notification);
        }
    }
}