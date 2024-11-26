plugins {
    id("ecmr.kotlin-conventions")
    jacoco
}

tasks.jacocoTestReport {
    reports {
        xml.required = true
    }
}

tasks.test {
    // report is always generated after tests run
    finalizedBy(tasks.jacocoTestReport)
}
