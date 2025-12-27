package com.quimsoft.kspos;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.RemoteException;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.sr.SrPrinter;
import com.sunmi.peripheral.printer.InnerPrinterCallback;
import com.sunmi.peripheral.printer.InnerPrinterException;
import com.sunmi.peripheral.printer.InnerPrinterManager;
import com.sunmi.peripheral.printer.InnerResultCallback;
import com.sunmi.peripheral.printer.SunmiPrinterService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class MainActivityImpresion extends AppCompatActivity {

    private WebView webView;
    private SunmiPrinterService sunmiPrinterService;
    private static final int PERMISSION_REQUEST_CODE = 1;
    ImageView imagenImprimri ;
    private final InnerPrinterCallback innerPrinterCallback = new InnerPrinterCallback() {
        @Override
        protected void onConnected(SunmiPrinterService service) {
            sunmiPrinterService = service;
            Toast.makeText(MainActivityImpresion.this, "Printer connected", Toast.LENGTH_SHORT).show();
        }

        @Override
        protected void onDisconnected() {
            sunmiPrinterService = null;
            Toast.makeText(MainActivityImpresion.this, "Printer disconnected", Toast.LENGTH_SHORT).show();
        }
    };


    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);



        imagenImprimri = findViewById(R.id.imagenImprimri);

        //validarAcceso();
        initializeWebView();


    }


    private boolean checkPermission() {
        int result = ContextCompat.checkSelfPermission(MainActivityImpresion.this, Manifest.permission.WRITE_EXTERNAL_STORAGE);
        return result == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                //Toast.makeText(this, "Permission Granted", Toast.LENGTH_SHORT).show();
                initializeWebView();
            } else {
               // Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show();
                initializeWebView();
            }
        }
    }
    @SuppressLint("SetJavaScriptEnabled")
    private void initializeWebView() {
        webView = findViewById(R.id.webview);

        // Habilitar JavaScript y el almacenamiento en caché
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setCacheMode(WebSettings.LOAD_DEFAULT);

        // Agregar un interfaz JavaScript para la comunicación con Android
        webView.addJavascriptInterface(new WebAppInterface(MainActivityImpresion.this), "Android");

        // Configurar el WebViewClient para cargar el código JavaScript después de cargar la página
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);

                // Cargar y ejecutar el código JavaScript después de cargar la página
                String javascriptCode = "javascript:(function() {" +
                        "document.querySelector('.print-button').onclick = function() {" +
                        "    var onclickAttr = this.getAttribute('onclick');" +
                        "    var url = onclickAttr.match(/'(.*?)'/)[1];" + // Extraer la URL del atributo 'onclick'
                        "    window.Android.showToast(url);" +
                        "    window.Android.showToastFromJS('Llamada a imprimir con URL: ' + url);" +
                        "};" +
                        "})()";

                webView.loadUrl(javascriptCode);
            }
        });

        // Cargar la página web
        webView.loadUrl("https://camipos.com/apktest/printbase64.php");

        // Inicializar la conexión con la impresora Sunmi

    }

    public class WebAppInterface {
        Context mContext;

        WebAppInterface(Context context) {
            mContext = context;
        }

        @JavascriptInterface
        public void showToast(String url) {
            //printFormattedText(url);
        }

        @JavascriptInterface
        public void printText(String text) {

        }

        @JavascriptInterface
        public void showToastFromJS(String text) {

        }

        @JavascriptInterface
        public void printsv2(String url) {
                ((MainActivityImpresion) mContext).printFormattedText(url); // Llama a tu método de impresión con la URL después de 1 segundo
        }

        @JavascriptInterface
        public void printgen(String url) {
            try {
                byte[] decodedBytes = Base64.decode(url, Base64.DEFAULT);
                Bitmap bitmap= BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        imagenImprimri.setImageBitmap(bitmap);
                        SrPrinter.getInstance(getApplicationContext()).printBitmap(bitmap);
                        SrPrinter.getInstance(getApplicationContext()).printText("\n");
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }


        }
    }


    public void printFormattedText(String imageUrl) {

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {


                    String uniqueImageUrl = imageUrl + "?timestamp=" + System.currentTimeMillis();
                    final Bitmap bitmap = downloadImage(uniqueImageUrl);

                    if (bitmap == null) {
                        runOnUiThread(() -> Toast.makeText(getApplicationContext(), "Error al descargar la imagen", Toast.LENGTH_SHORT).show());
                        return;
                    }

                    runOnUiThread(() -> {
                        imagenImprimri.setImageBitmap(bitmap); // Mostrar la imagen en el ImageView

                        // Capturar el bitmap del ImageView
                        Bitmap imagenAImprimir = ((BitmapDrawable) imagenImprimri.getDrawable()).getBitmap();


                        if (sunmiPrinterService == null) {
                            Toast.makeText(MainActivityImpresion.this, "Servicio de impresora no conectado", Toast.LENGTH_SHORT).show();
                            return;
                        }


                            try {
                                sunmiPrinterService.printBitmap(imagenAImprimir, new InnerResultCallback() {
                                    @Override
                                    public void onRunResult(boolean isSuccess) throws RemoteException {
                                        runOnUiThread(() -> {
                                            if (isSuccess) {
                                                Toast.makeText(getApplicationContext(), "Impresión completada con éxito", Toast.LENGTH_SHORT).show();
                                            } else {
                                                Toast.makeText(getApplicationContext(), "Error durante la impresión", Toast.LENGTH_SHORT).show();
                                            }

                                        });
                                    }

                                    @Override
                                    public void onReturnString(String result) throws RemoteException {}

                                    @Override
                                    public void onRaiseException(int code, String msg) throws RemoteException {
                                        runOnUiThread(() -> {
                                            Toast.makeText(getApplicationContext(), "Error al imprimir: " + msg, Toast.LENGTH_SHORT).show();
                                        });
                                    }

                                    @Override
                                    public void onPrintResult(int code, String msg) throws RemoteException {
                                        runOnUiThread(() -> {
                                            if (code == 0) {
                                                Toast.makeText(getApplicationContext(), "Impresión exitosa", Toast.LENGTH_SHORT).show();
                                            } else {
                                                Toast.makeText(getApplicationContext(), "Error al imprimir: " + msg, Toast.LENGTH_SHORT).show();
                                            }

                                        });
                                    }
                                });
                            }catch (Exception e){

                            }



                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> Toast.makeText(getApplicationContext(), "Excepción durante la descarga de la imagen", Toast.LENGTH_SHORT).show());

                }
            }
        }).start();
    }


    private Bitmap downloadImage(String imageUrl) {
        Bitmap bitmap = null;
        try {
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setUseCaches(false);  // Deshabilitar caché
            connection.setRequestProperty("Cache-Control", "no-cache");  // Deshabilitar caché
            connection.setRequestProperty("Pragma", "no-cache");  // Deshabilitar caché
            connection.setDoInput(true);
            connection.connect();
            InputStream inputStream = connection.getInputStream();
            bitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();
            connection.disconnect();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bitmap;
    }

    private void clearApplicationCache() {
        File cache = getCacheDir();
        File appDir = new File(cache.getParent());
        if (appDir.exists()) {
            String[] children = appDir.list();
            for (String s : children) {
                if (!s.equals("lib")) {
                    deleteDir(new File(appDir, s));
                }
            }
        }
    }

    public static boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            for (int i = 0; i < children.length; i++) {
                boolean success = deleteDir(new File(dir, children[i]));
                if (!success) {
                    return false;
                }
            }
        }
        return dir.delete();
    }


    private void saveImageToGallery(Bitmap bitmap, String fileName) {
        String savedImagePath = MediaStore.Images.Media.insertImage(
                getContentResolver(),
                bitmap,
                fileName,
                "Captura de RecyclerView"
        );

        if (savedImagePath != null) {
            Toast.makeText(this, "Imagen guardada en: " + savedImagePath, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error al guardar la imagen", Toast.LENGTH_SHORT).show();
        }
    }


    private void bindPrinterService() throws InnerPrinterException {
        boolean result = InnerPrinterManager.getInstance().bindService(this, innerPrinterCallback);
        if (!result) {
          //  Toast.makeText(this, "Failed to bind printer service", Toast.LENGTH_SHORT).show();
        }
    }

    private void unbindPrinterService() throws InnerPrinterException {
        InnerPrinterManager.getInstance().unBindService(this, innerPrinterCallback);
    }




    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unbindPrinterService();
        } catch (InnerPrinterException e) {
            throw new RuntimeException(e);
        }
    }
}