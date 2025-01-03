description = "eSeal Signer Service"

plugins {
    id("com.github.johnrengelman.shadow") version "8.1.1"

    id("ecmr.coverage-conventions")
    id("ecmr.spring-conventions")
    id("ecmr.maven-publish-conventions")
}

dependencies {
    implementation(libs.bundles.springBasics)
    implementation(libs.bundles.springRest)

    implementation(libs.springdoc.openapi)

    implementation(libs.dss.utils.apache)
    implementation(libs.dss.service)
    implementation(libs.dss.jades)
    implementation(libs.dss.token)

    testImplementation(libs.bundles.springTest)

    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.2")
}

tasks.named<Jar>("shadowJar") {
    archiveClassifier.set("")
}

