package com.chaquo.python.utils;

import static java.lang.Integer.parseInt;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.preference.PreferenceManager;
import android.provider.DocumentsContract;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;


public class JavaScriptInterface {
    Context mContext;
    ConsoleActivity.Task mtask;
    ActivityResultLauncher<Intent> launcher;

    /** Instantiate the interface and set the context */
    JavaScriptInterface(Context c, ConsoleActivity.Task task, ActivityResultLauncher<Intent> l) {
        mContext = c;
        mtask = task;
        launcher = l;
    }

    @JavascriptInterface
    public void pickLocation(String pickerInitialUri){
        // Choose a directory using the system's file picker.
        var intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        if (pickerInitialUri != null && !pickerInitialUri.isEmpty()
                && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, Uri.parse(pickerInitialUri));
        }

        launcher.launch(intent);
    }

    @JavascriptInterface
    public void receiveConfig(String conf, String port) {
        // save cookies
        CookieManager.getInstance().flush();

        var configFile = new File(mContext.getFilesDir(), "copyparty.conf");
        try {
            FileWriter w1 = new FileWriter(configFile);
            w1.write(conf);
            w1.close();


            var settings = PreferenceManager.getDefaultSharedPreferences(mContext);
            var e = settings.edit();
            e.putInt("port", parseInt(port));
            e.commit();
        } catch (IOException e) {
            Toast.makeText(mContext, "Config save error.", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }

        mtask.stop(mContext);
        mtask.start();
    }
}
