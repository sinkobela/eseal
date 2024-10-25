description = "eSeal Signer Service"

plugins {
    id("ecmr.spring-conventions")
}

dependencies {
    implementation(libs.bundles.springBasics)
    implementation(libs.bundles.springRest)

    implementation(libs.dss.utils.apache)
    implementation(libs.dss.service)
    implementation(libs.dss.jades)

    testImplementation(libs.bundles.springTest)
}
