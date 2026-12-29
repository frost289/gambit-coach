plugins {
    kotlin("jvm")
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation("org.alcibiade:chess:2.0.0")
    testImplementation(kotlin("test"))
}
