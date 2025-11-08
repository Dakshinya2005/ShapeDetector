package org.opencv.android;

import android.content.Context;
import android.util.Log;

public class BaseLoaderCallback implements LoaderCallbackInterface {
    protected static final String TAG = "OpenCV/BaseLoaderCallback";
    protected Context mAppContext;

    public BaseLoaderCallback(Context appContext) {
        mAppContext = appContext;
    }

    @Override
    public void onManagerConnected(int status) {
        switch (status) {
            case SUCCESS:
                Log.i(TAG, "OpenCV loaded successfully");
                break;
            default:
                Log.e(TAG, "OpenCV loading failed!");
                break;
        }
    }

    @Override
    public void onPackageInstall(int operation, InstallCallbackInterface callback) {
        Log.i(TAG, "OpenCV package install requested");
    }
}
