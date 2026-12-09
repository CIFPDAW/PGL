# 5. Configuración del Manifiesto

## Código completo

**Fuente:** `app/src/main/AndroidManifest.xml` (líneas 1–98)
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- La librería ZXing pide el permiso en tiempo de ejecución -->
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-feature
        android:name="android.hardware.camera"
        android:required="false" />

    <application
        android:name=".StockifyApp"
        android:allowBackup="false"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Stockify">

        <!-- Login es la única pantalla de entrada -->
        <activity
            android:name=".ui.LoginActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity
            android:name=".ui.RegistroActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />

        <activity
            android:name=".ui.MainActivity"
            android:exported="false" />

        <activity
            android:name=".ui.PerfilActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />

        <activity
            android:name=".ui.CategoriasActivity"
            android:exported="false" />

        <activity
            android:name=".ui.ProveedoresActivity"
            android:exported="false" />

        <activity
            android:name=".ui.PapeleraActivity"
            android:exported="false" />

        <activity
            android:name=".ui.ProductosActivity"
            android:exported="false" />

        <activity
            android:name=".ui.ProductoDetalleActivity"
            android:exported="false" />

        <activity
            android:name=".ui.ProductoFormActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />

        <activity
            android:name=".ui.MovimientoFormActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />

        <activity
            android:name=".ui.MovimientosActivity"
            android:exported="false" />

        <!-- Pantalla del escáner: fullSensor para no forzar horizontal -->
        <activity
            android:name=".ui.EscanerActivity"
            android:exported="false"
            android:screenOrientation="fullSensor"
            android:stateNotNeeded="true"
            android:theme="@style/zxing_CaptureTheme" />

        <provider
            android:name="androidx.core.content.FileProvider"
            android:authorities="${applicationId}.fotos"
            android:exported="false"
            android:grantUriPermissions="true">
            <meta-data
                android:name="android.support.FILE_PROVIDER_PATHS"
                android:resource="@xml/rutas_fotos" />
        </provider>
    </application>

</manifest>
```

## 5.1. Permisos

**Fuente:** `app/src/main/AndroidManifest.xml` (líneas 4–9)
```xml
    <!-- La librería ZXing pide el permiso en tiempo de ejecución -->
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-feature
        android:name="android.hardware.camera"
        android:required="false" />
```

- **`CAMERA`:** para las fotos y el escáner. Se pide al usarlo, no al abrir la app.
- **`POST_NOTIFICATIONS`:** necesario desde Android 13 para mostrar notificaciones.
- **`uses-feature` con `required="false"`:** la app se puede instalar en dispositivos sin cámara.
- ⚠️ El comentario sobre ZXing está desactualizado: quien pide el permiso es `Escaner.kt`. Ver `pendientes_y_dudas.md`.

## 5.2. Etiqueta application

**Fuente:** `app/src/main/AndroidManifest.xml` (líneas 11–18)
```xml
    <application
        android:name=".StockifyApp"
        android:allowBackup="false"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Stockify">
```

- **`.StockifyApp`:** clase que se ejecuta al iniciar la app.
- **`allowBackup="false"`:** los datos no se incluyen en las copias de seguridad de Android.
- **`Theme.Stockify`:** tema general.

## 5.3. Actividad de inicio

**Fuente:** `app/src/main/AndroidManifest.xml` (líneas 20–29)
```xml
        <!-- Login es la única pantalla de entrada -->
        <activity
            android:name=".ui.LoginActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
```

- **`MAIN` y `LAUNCHER`:** `LoginActivity` es la pantalla de entrada.
- **`exported="true"`:** solo la tiene esta Activity, porque la abre el sistema. Las demás usan `false` y no se pueden abrir desde otras apps.
- **`adjustResize`:** la pantalla se encoge al salir el teclado. Se usa en todas las que tienen formulario.

## 5.4. Resto de Actividades

**Fuente:** `app/src/main/AndroidManifest.xml` (líneas 31–85)
```xml
        <activity
            android:name=".ui.RegistroActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />

        <activity
            android:name=".ui.MainActivity"
            android:exported="false" />

        <activity
            android:name=".ui.PerfilActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />

        <activity
            android:name=".ui.CategoriasActivity"
            android:exported="false" />

        <activity
            android:name=".ui.ProveedoresActivity"
            android:exported="false" />

        <activity
            android:name=".ui.PapeleraActivity"
            android:exported="false" />

        <activity
            android:name=".ui.ProductosActivity"
            android:exported="false" />

        <activity
            android:name=".ui.ProductoDetalleActivity"
            android:exported="false" />

        <activity
            android:name=".ui.ProductoFormActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />

        <activity
            android:name=".ui.MovimientoFormActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />

        <activity
            android:name=".ui.MovimientosActivity"
            android:exported="false" />

        <!-- Pantalla del escáner: fullSensor para no forzar horizontal -->
        <activity
            android:name=".ui.EscanerActivity"
            android:exported="false"
            android:screenOrientation="fullSensor"
            android:stateNotNeeded="true"
            android:theme="@style/zxing_CaptureTheme" />
```

- **Total:** 13 Activities declaradas, todas alcanzables (ver `navegacion.md`).
- **`EscanerActivity`:** usa `fullSensor` para girar libremente y el tema propio de la librería.

## 5.5. Proveedor de archivos

**Fuente:** `app/src/main/AndroidManifest.xml` (líneas 87–95)
```xml
        <provider
            android:name="androidx.core.content.FileProvider"
            android:authorities="${applicationId}.fotos"
            android:exported="false"
            android:grantUriPermissions="true">
            <meta-data
                android:name="android.support.FILE_PROVIDER_PATHS"
                android:resource="@xml/rutas_fotos" />
        </provider>
```

- **`FileProvider`:** comparte con la cámara, de forma segura, el archivo donde debe guardar la foto.

