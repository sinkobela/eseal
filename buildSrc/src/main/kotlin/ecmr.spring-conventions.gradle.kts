import org.springframework.boot.gradle.tasks.bundling.BootBuildImage
import java.text.SimpleDateFormat
import java.util.*

plugins {
    id("ecmr.kotlin-conventions")
    kotlin("plugin.allopen")
    kotlin("plugin.spring")
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}


tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.named<BootBuildImage>("bootBuildImage") {
    docker {
        // provide docker host to builder
        // this is needed by podman and should probably fine for docker as well
        // https://docs.spring.io/spring-boot/gradle-plugin/packaging-oci-image.html
        bindHostToBuilder.set(true)
    }
}

tasks.register("bootRunDev") {
    group = "application"
    description = "Run the application with the dev profile"
    doFirst {
        tasks.bootRun.configure {
            systemProperty("spring.profiles.active", "dev")
        }
    }
    finalizedBy("bootRun")
}
