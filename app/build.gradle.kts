import java.util.Properties
plugins { id("com.android.application") }
val local = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
android {
    namespace = "my.edu.uitm.pawsmap"
    compileSdk { version = release(37) }
    defaultConfig {
        applicationId = "my.edu.uitm.pawsmap"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        manifestPlaceholders["mapsKey"] = local.getProperty("MAPS_API_KEY", "")
        buildConfigField("boolean", "HAS_MAP_KEY", (!local.getProperty("MAPS_API_KEY").isNullOrBlank()).toString())
        buildConfigField("String", "SERVER", "\""+local.getProperty("REPORT_SERVER", "").trimEnd('/')+"\"")
    }
    // Optional local student details override the public About page for assessment.
    sourceSets.getByName("debug").res.srcDir("local-team")
    sourceSets.getByName("release").res.srcDir("local-team")
    buildFeatures { buildConfig = true }
}
dependencies {
    implementation("com.google.android.gms:play-services-maps:20.0.0")
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("com.android.volley:volley:1.2.1")
}

local.getProperty("LOCAL_BUILD_DIR")?.let { layout.buildDirectory.set(file(it)) }

