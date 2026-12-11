plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

subprojects {
    configurations.configureEach {
        resolutionStrategy.eachDependency {
            val version = requested.version.orEmpty()
            if (requested.group == "io.netty" && version.startsWith("4.1.")) {
                useVersion(libs.versions.netty.get())
                because("CVEs corrigidas a partir de 4.1.137 (dependencia das ferramentas do AGP)")
            }
            if (requested.group == "org.bouncycastle" && requested.name.endsWith("-jdk18on")) {
                useVersion(libs.versions.bouncycastle.get())
                because("CVEs corrigidas a partir de 1.85 (dependencia das ferramentas do AGP)")
            }
            if (requested.group == "com.google.protobuf" && requested.name == "protobuf-javalite" && version.startsWith("4.")) {
                useVersion(libs.versions.protobufJavalite.get())
                because("DoS corrigido a partir de 4.28.2 (dependencia do MediaPipe)")
            }
            if (requested.group == "com.google.guava" && requested.name == "guava" && version.endsWith("-android")) {
                useVersion(libs.versions.guavaAndroid.get())
                because("CVEs corrigidas a partir de 32.0.0-android")
            }
            if (requested.group == "org.apache.httpcomponents" && requested.name == "httpclient") {
                useVersion(libs.versions.httpclient.get())
                because("CVE corrigida a partir de 4.5.13 (dependencia das ferramentas do AGP)")
            }
            if (requested.group == "org.apache.commons" && requested.name == "commons-lang3") {
                useVersion(libs.versions.commonsLang3.get())
                because("CVE corrigida a partir de 3.18.0 (dependencia das ferramentas do AGP)")
            }        }
    }
}