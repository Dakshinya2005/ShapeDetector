package com.dakshinya.shapedetector;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.SurfaceView;
import android.Manifest;
import android.content.pm.PackageManager;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.opencv.android.CameraBridgeViewBase;
import org.opencv.android.OpenCVLoader;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint;
import org.opencv.core.MatOfPoint2f;
import org.opencv.core.Point;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements CameraBridgeViewBase.CvCameraViewListener2 {

    private CameraBridgeViewBase cameraView;
    private OverlayView overlayView;
    private static final int CAMERA_PERMISSION_REQUEST = 1;

    static {
        if (!OpenCVLoader.initDebug()) {
            System.loadLibrary("opencv_java4");
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ✅ Request camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST);
        }

        cameraView = findViewById(R.id.cameraView);
        overlayView = findViewById(R.id.overlay);

        cameraView.setVisibility(SurfaceView.VISIBLE);
        cameraView.setCameraIndex(CameraBridgeViewBase.CAMERA_ID_BACK); // use back camera
        cameraView.setCvCameraViewListener(this);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                cameraView.enableView();
            } else {
                Toast.makeText(this, "Camera permission required!", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onCameraViewStarted(int width, int height) {}

    @Override
    public void onCameraViewStopped() {}

    @Override
    public Mat onCameraFrame(CameraBridgeViewBase.CvCameraViewFrame inputFrame) {
        Mat rgba = inputFrame.rgba();
        Mat gray = new Mat();

        // Convert to grayscale and apply Gaussian blur
        Imgproc.cvtColor(rgba, gray, Imgproc.COLOR_RGBA2GRAY);
        Imgproc.GaussianBlur(gray, gray, new Size(5, 5), 0);

        // Edge detection
        Imgproc.Canny(gray, gray, 50, 150);

        // Find contours
        List<MatOfPoint> contours = new ArrayList<>();
        Imgproc.findContours(gray, contours, new Mat(), Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE);

        List<Rect> detectedShapes = new ArrayList<>();

        for (MatOfPoint contour : contours) {
            double area = Imgproc.contourArea(contour);
            if (area < 500) continue;

            // Approximate contour
            MatOfPoint2f contour2f = new MatOfPoint2f(contour.toArray());
            double peri = Imgproc.arcLength(contour2f, true);
            MatOfPoint2f approxCurve = new MatOfPoint2f();
            Imgproc.approxPolyDP(contour2f, approxCurve, 0.04 * peri, true);

            int vertices = (int) approxCurve.total();
            Rect rect = Imgproc.boundingRect(new MatOfPoint(approxCurve.toArray()));

            String shapeType;

            if (vertices == 3) {
                shapeType = "Triangle";
            } else if (vertices == 4) {
                double aspectRatio = (double) rect.width / rect.height;
                shapeType = (aspectRatio >= 0.9 && aspectRatio <= 1.1) ? "Square" : "Rectangle";
            } else {
                double circularity = 4 * Math.PI * (area / (peri * peri));
                shapeType = (circularity > 0.7) ? "Circle" : "Polygon";
            }

            Imgproc.rectangle(rgba, rect, new Scalar(0, 255, 0), 3);
            Imgproc.putText(rgba, shapeType, new Point(rect.x, rect.y - 10),
                    Imgproc.FONT_HERSHEY_SIMPLEX, 0.8, new Scalar(255, 0, 0), 2);

            detectedShapes.add(rect);
        }

        runOnUiThread(() -> overlayView.setShapes(detectedShapes));
        return rgba;
    }

    // ✅ Fixed onResume()
    @Override
    protected void onResume() {
        super.onResume();
        if (!OpenCVLoader.initDebug()) {
            Toast.makeText(this, "OpenCV failed to load!", Toast.LENGTH_SHORT).show();
        } else {
            cameraView.enableView();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (cameraView != null)
            cameraView.disableView();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraView != null)
            cameraView.disableView();
    }
}
