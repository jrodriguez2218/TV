
param([switch]$NoPromote)

$ErrorActionPreference = "Stop"

$SDK = "$env:LOCALAPPDATA\Android\Sdk"
$BT = "$SDK\build-tools\36.0.0"
$AJ = "$SDK\platforms\android-36\android.jar"

Write-Host "`n=== Compilando Free My TV ===" -ForegroundColor Cyan

foreach ($p in @(
    "$BT\aapt2.exe",
    "$BT\zipalign.exe",
    "$BT\lib\d8.jar",
    "$BT\lib\apksigner.jar",
    $AJ,
    ".\app\AndroidManifest.xml"
)) {
    if (!(Test-Path $p)) { throw "No se encontró: $p" }
}

if (!(Test-Path ".\config.properties")) {
    Copy-Item ".\config.example.properties" ".\config.properties"
}

# Verificar las listas heredadas y rechazar comandos destructivos de paquetes/HOME.
$homeMode = Get-Content ".\app\src\io\freemytv\HomeMode.java" -Raw -Encoding UTF8
if ($homeMode -notmatch 'DEBLOAT\s*=\s*\{\s*\}') {
    throw "DEBLOAT no está vacío. Se detiene para evitar deshabilitar aplicaciones."
}

$runtimeSource = (Get-ChildItem ".\app\src" -Recurse -Filter "*.java" | ForEach-Object {
    Get-Content $_.FullName -Raw -Encoding UTF8
}) -join "`n"
if ($runtimeSource -match '(?i)pm\s+disable-user|pm\s+uninstall|cmd\s+package\s+set-home-activity|cmd\s+role\s+(add|remove)-role-holder') {
    throw "Se encontró una ruta de modificación automática de paquetes o del rol HOME."
}

$apps = @(
    "app.aksports.live",
    "com.disney.disneyplus",
    "com.google.android.youtube.tv",
    "com.amazon.amazonvideo.livingroom",
    "com.netflix.ninja",
    "com.univision.prendetv"
)
foreach ($app in $apps) {
    if (!$homeMode.Contains('"' + $app + '"')) {
        throw "No aparece en PROTECTED: $app"
    }
}

# Leer configuración.
function Get-Prop([string]$name, [string]$default) {
    $line = Get-Content ".\config.properties" |
        Where-Object { $_ -match "^\s*$([regex]::Escape($name))\s*=" } |
        Select-Object -Last 1
    if (!$line) { return $default }
    $value = ($line -split "=", 2)[1].Trim().Trim('"').Replace('\','')
    if (!$value) { return $default }
    return $value
}

$lat = Get-Prop "latitude" "40.7128"
$lon = Get-Prop "longitude" "-74.0060"
$assistant = (Get-Prop "disable_assistant" "false") -eq "true"
$crypto = (Get-Prop "show_crypto" "true") -eq "true"

foreach ($v in @($lat, $lon)) {
    if ($v -notmatch '^-?\d+(\.\d+)?$') {
        throw "Latitud o longitud inválida: $v"
    }
}

# Preparar carpetas.
Remove-Item ".\out" -Recurse -Force -ErrorAction SilentlyContinue
New-Item ".\out\gen\io\freemytv" -ItemType Directory -Force | Out-Null
New-Item ".\out\classes" -ItemType Directory -Force | Out-Null

$config = @"
package io.freemytv;
final class Config {
    private Config() {}
    static final String TMDB_KEY = "$(Get-Prop 'tmdb_key' '')";
    static final String TMDB_REGION = "$(Get-Prop 'tmdb_region' 'US')";
    static final String LATITUDE = "$lat";
    static final String LONGITUDE = "$lon";
    static final String CITY = "$(Get-Prop 'city' '')";
    static final String LANGUAGE = "$(Get-Prop 'language' 'auto')";
    static final String CURRENCY = "$(Get-Prop 'currency' 'USD')";
    static final String TEMPERATURE = "$(Get-Prop 'temperature' 'auto')";
    static final boolean DISABLE_ASSISTANT = $($assistant.ToString().ToLower());
    static final boolean SHOW_CRYPTO = $($crypto.ToString().ToLower());
}
"@
[System.IO.File]::WriteAllText(
    (Join-Path (Get-Location) "out\gen\io\freemytv\Config.java"),
    $config,
    [System.Text.UTF8Encoding]::new($false)
)

Write-Host "1/6 Compilando recursos..."
& "$BT\aapt2.exe" compile --dir ".\app\res" -o ".\out\res.zip"
if ($LASTEXITCODE -ne 0) { throw "Falló aapt2 compile." }

Write-Host "2/6 Generando APK base..."
& "$BT\aapt2.exe" link -o ".\out\base.apk" -I $AJ `
    --manifest ".\app\AndroidManifest.xml" `
    --java ".\out\gen" ".\out\res.zip" `
    --min-sdk-version 28 --target-sdk-version 33 `
    -A ".\app\assets" -0 ttf
if ($LASTEXITCODE -ne 0) { throw "Falló aapt2 link." }

# Corregir separadores de rutas de assets en Windows.
$fix = @'
import java.nio.file.*;
import java.util.zip.*;
class FixAssets {
    public static void main(String[] args) throws Exception {
        Path apk = Paths.get(args[0]);
        Path tmp = apk.resolveSibling("base-fixed.apk");
        Path dex = args.length > 1 ? Paths.get(args[1]) : null;
        try (ZipInputStream in = new ZipInputStream(Files.newInputStream(apk));
             ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(tmp))) {
            for (ZipEntry e; (e = in.getNextEntry()) != null;) {
                if (dex != null && e.getName().equals("classes.dex")) continue;
                byte[] data = in.readAllBytes();
                String name = e.getName().replace('\\', '/');
                ZipEntry n = new ZipEntry(name);
                if (e.getMethod() == ZipEntry.STORED) {
                    n.setMethod(ZipEntry.STORED);
                    n.setSize(data.length);
                    n.setCompressedSize(data.length);
                    CRC32 crc = new CRC32();
                    crc.update(data);
                    n.setCrc(crc.getValue());
                }
                out.putNextEntry(n);
                out.write(data);
                out.closeEntry();
            }
            if (dex != null) {
                byte[] data = Files.readAllBytes(dex);
                ZipEntry e = new ZipEntry("classes.dex");
                e.setMethod(ZipEntry.STORED);
                e.setSize(data.length);
                e.setCompressedSize(data.length);
                CRC32 crc = new CRC32();
                crc.update(data);
                e.setCrc(crc.getValue());
                out.putNextEntry(e);
                out.write(data);
                out.closeEntry();
            }
        }
        Files.move(tmp, apk, StandardCopyOption.REPLACE_EXISTING);
    }
}
'@
[System.IO.File]::WriteAllText(
    (Join-Path (Get-Location) "out\FixAssets.java"),
    $fix,
    [System.Text.UTF8Encoding]::new($false)
)
& java ".\out\FixAssets.java" ".\out\base.apk"
if ($LASTEXITCODE -ne 0) { throw "Falló la corrección de assets." }

Write-Host "3/6 Compilando código Java..."
$sources = @(
    Get-ChildItem ".\app\src", ".\out\gen" -Recurse -Filter "*.java" |
        ForEach-Object { $_.FullName }
)
$previousErrorPreference = $ErrorActionPreference
$ErrorActionPreference = "Continue"
$javacOutput = & javac -verbose -nowarn -Xlint:-options -source 8 -target 8 `
    -bootclasspath "$AJ;$BT\core-lambda-stubs.jar" `
    -classpath $AJ -encoding UTF-8 -d ".\out\classes" $sources 2>&1
$javacExitCode = $LASTEXITCODE
$ErrorActionPreference = $previousErrorPreference
$javacOutput | Tee-Object -FilePath ".\out\javac.log"
if ($javacExitCode -ne 0) { throw "Falló javac (código $javacExitCode). Revisa out\javac.log." }

Write-Host "4/6 Generando classes.dex..."
$classes = @(
    Get-ChildItem ".\out\classes" -Recurse -Filter "*.class" |
        ForEach-Object { $_.FullName }
)
& java -cp "$BT\lib\d8.jar" com.android.tools.r8.D8 `
    --release --min-api 28 --lib $AJ --output ".\out" $classes
if ($LASTEXITCODE -ne 0) { throw "Falló D8." }

& java ".\out\FixAssets.java" ".\out\base.apk" ".\out\classes.dex"
if ($LASTEXITCODE -ne 0) { throw "Falló la inserción del DEX en el APK." }

Write-Host "5/6 Alineando y firmando..."
& "$BT\zipalign.exe" -f -p 4 ".\out\base.apk" ".\out\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw "Falló zipalign." }

if (!(Test-Path ".\freemytv.keystore")) {
    throw "No se encontró freemytv.keystore. No se generará ni reemplazará una clave de firma."
}

& java -jar "$BT\lib\apksigner.jar" sign `
    --ks ".\freemytv.keystore" --ks-pass pass:freemytv `
    --key-pass pass:freemytv --out ".\out\FreeMyTV.new.apk" ".\out\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw "Falló la firma del APK." }

Write-Host "6/6 Verificando APK..."
& java -jar "$BT\lib\apksigner.jar" verify --verbose ".\out\FreeMyTV.new.apk"
if ($LASTEXITCODE -ne 0) { throw "La verificación de firma falló." }

if (!$NoPromote) {
    Move-Item -LiteralPath ".\out\FreeMyTV.new.apk" -Destination ".\FreeMyTV.apk" -Force
    if (Test-Path ".\out\FreeMyTV.new.apk.idsig") {
        Move-Item -LiteralPath ".\out\FreeMyTV.new.apk.idsig" -Destination ".\FreeMyTV.apk.idsig" -Force
    }
    $outputApk = (Resolve-Path ".\FreeMyTV.apk").Path
} else {
    $outputApk = (Resolve-Path ".\out\FreeMyTV.new.apk").Path
}
Write-Host "`nAPK generado: $outputApk" -ForegroundColor Green
Write-Host "No se ha instalado ni deshabilitado ninguna aplicación."


