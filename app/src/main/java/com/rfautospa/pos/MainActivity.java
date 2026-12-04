package com.rfautospa.pos;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private static final int FILE_CHOOSER_REQ = 1001;
    private static final String STATE_CAMERA_URI = "rf_camera_image_uri";

    private WebView webView;
    private ValueCallback<Uri[]> filePathCallback;
    private Uri cameraImageUri;

    @SuppressLint({"SetJavaScriptEnabled", "Deprecation"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState != null) {
            cameraImageUri = savedInstanceState.getParcelable(STATE_CAMERA_URI);
        }

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#111215"));
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(
                    WebView view,
                    ValueCallback<Uri[]> callback,
                    FileChooserParams params
            ) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                    filePathCallback = null;
                }
                filePathCallback = callback;
                cameraImageUri = null;

                Intent contentIntent;
                try {
                    contentIntent = params.createIntent();
                } catch (Exception e) {
                    contentIntent = new Intent(Intent.ACTION_GET_CONTENT);
                    contentIntent.addCategory(Intent.CATEGORY_OPENABLE);
                    contentIntent.setType("image/*");
                }
                if (contentIntent.getType() == null || contentIntent.getType().isEmpty()) {
                    contentIntent.setType("image/*");
                }

                Intent captureIntent = createCameraCaptureIntent(params);
                Intent chooser = Intent.createChooser(contentIntent, "Select GCash Proof or Take Photo");
                if (captureIntent != null) {
                    chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{captureIntent});
                }

                try {
                    startActivityForResult(chooser, FILE_CHOOSER_REQ);
                } catch (Exception e) {
                    cleanupPendingCameraUri();
                    if (filePathCallback != null) {
                        filePathCallback.onReceiveValue(null);
                        filePathCallback = null;
                    }
                    return false;
                }
                return true;
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return false;
            }
        });

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl("file:///android_asset/rf_android_ui.html");
        }
    }

    private Intent createCameraCaptureIntent(WebChromeClient.FileChooserParams params) {
        try {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (takePictureIntent.resolveActivity(getPackageManager()) == null) {
                return null;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q || params.isCaptureEnabled()) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, "RF_GCASH_" + System.currentTimeMillis() + ".jpg");
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/RFAutoSpa");
                }
                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    cameraImageUri = uri;
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, uri);
                    takePictureIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                }
            }
            return takePictureIntent;
        } catch (Exception ignored) {
            cameraImageUri = null;
            return null;
        }
    }

    private void cleanupPendingCameraUri() {
        if (cameraImageUri != null) {
            try {
                getContentResolver().delete(cameraImageUri, null, null);
            } catch (Exception ignored) {
            }
            cameraImageUri = null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == FILE_CHOOSER_REQ) {
            if (filePathCallback != null) {
                Uri[] results = null;
                if (resultCode == Activity.RESULT_OK) {
                    if (data != null && (data.getData() != null || data.getClipData() != null)) {
                        results = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
                        cleanupPendingCameraUri();
                    } else if (cameraImageUri != null) {
                        results = new Uri[]{cameraImageUri};
                        cameraImageUri = null;
                    }
                } else {
                    cleanupPendingCameraUri();
                }
                filePathCallback.onReceiveValue(results);
                filePathCallback = null;
            } else {
                cleanupPendingCameraUri();
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
        }
    }

    @Override
    protected void onPause() {
        if (webView != null) {
            webView.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (cameraImageUri != null) {
            outState.putParcelable(STATE_CAMERA_URI, cameraImageUri);
        }
        if (webView != null) {
            webView.saveState(outState);
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (webView == null) {
            super.onBackPressed();
            return;
        }
        String js = "(function(){"
            + "var pzm=document.getElementById('proofZoomModal');"
            + "if(pzm&&pzm.style.display==='flex'){closeProofZoom();return 'handled';}"
            + "var gcm=document.getElementById('gcashModal');"
            + "if(gcm&&gcm.style.display==='flex'){closeGcashModal();return 'handled';}"
            + "var rm=document.getElementById('receiptModal');"
            + "if(rm&&rm.style.display==='flex'){closeReceipt();return 'handled';}"
            + "var em=document.getElementById('endShiftModal');"
            + "if(em&&em.style.display==='flex'){closeEndShift();return 'handled';}"
            + "var nm=document.getElementById('newShiftModal');"
            + "if(nm&&nm.style.display==='flex'){closeNewShift();return 'handled';}"
            + "var tp=document.getElementById('tabPending');"
            + "if(tp&&tp.style.display==='none'){setTab('pending');return 'handled';}"
            + "return 'exit';"
            + "})();";
        webView.evaluateJavascript(js, new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String value) {
                if (value == null || !value.contains("handled")) {
                    MainActivity.super.onBackPressed();
                }
            }
        });
    }
}
