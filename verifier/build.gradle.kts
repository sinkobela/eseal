description = "eSeal Verifier Service"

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

    implementation(libs.dss.tsl)
    implementation(libs.dss.utils.apache)
    implementation(libs.dss.service)
    implementation(libs.dss.validation)
    implementation(libs.dss.jades)

    testImplementation(libs.bundles.springTest)
}

//tasks.named<Jar>("shadowJar") {
//    archiveClassifier.set("")
//}
