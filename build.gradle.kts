plugins {
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}

allprojects {
    group = "net.exoad.radox"
    version = "0.1.0-SNAPSHOT"
}
