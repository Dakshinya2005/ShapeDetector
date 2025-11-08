package org.opencv.android;

public interface LoaderCallbackInterface {
    int SUCCESS = 0;
    int MARKET_ERROR = 2;
    int INSTALL_CANCELED = 3;
    int INCOMPATIBLE_MANAGER_VERSION = 4;
    int INIT_FAILED = 255;

    void onManagerConnected(int status);
    void onPackageInstall(int operation, InstallCallbackInterface callback);
}
