package com.chaquo.python.console;

import android.app.*;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import com.chaquo.python.utils.*;

import java.io.File;

public class MainActivity extends PythonConsoleActivity {

    // On API level 31 and higher, pressing Back in a launcher activity sends it to the back by
    // default, but that would make it difficult to restart the activity.
    @Override public void onBackPressed() {
        finish();
    }

    @Override protected Class<? extends Task> getTaskClass() {
        return Task.class;
    }

    public static class Task extends PythonConsoleActivity.Task {
        public Task(Application app) {
            super(app);
        }

        @Override public void run() {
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
        }
        public void stop(Context c) {
            try{
                py.getModule("server").callAttr("stop");
            }
            catch(Exception e){
                var b = e;
                if(c != null)
                    triggerRebirth(c);
            }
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

    }
}
