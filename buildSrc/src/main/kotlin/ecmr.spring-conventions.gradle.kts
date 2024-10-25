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
//
//val javaToolchain: String by project
//quarkus {
//    // set java toolchain executable for quarkus build commands as long as quarkus does not honor toolchains
//    // https://github.com/quarkusio/quarkus/issues/20452
//    buildForkOptions {
//        val launcher = javaToolchains.launcherFor {
//            languageVersion = JavaLanguageVersion.of(javaToolchain)
//        }
//        val javaBin = launcher.map { it.executablePath.asFile.absolutePath }
//        javaBin.orNull?.let { executable = it }
//    }
//
//    codeGenForkOptions {
//        jvmArgs("-Djavax.xml.accessExternalDTD=all")
//    }
//
//    quarkusBuildProperties.let {
//        val tag = System.getenv()["TAG"] ?: "latest-dev"
//
//        val DATEFORMAT_RFC_3339 = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ")
//        DATEFORMAT_RFC_3339.timeZone = TimeZone.getTimeZone("UTC")
//        val buildTime = DATEFORMAT_RFC_3339.format(Date())
//        val labels = mutableMapOf<String, String>()
//        labels.put("build-date", buildTime)
//        labels.put("org.opencontainers.image.created", buildTime)
//        labels.put("name", project.name)
//        labels.put("org.opencontainers.image.description", "The microservice '${project.name}' as a component of the epotheke service.")
//        labels.put("org.opencontainers.image.documentation", "https://git.ecsec.de/ec/epotheke/cardlink")
//        labels.put("org.opencontainers.image.source", "https://git.ecsec.de/ec/epotheke/cardlink")
//        labels.put("org.opencontainers.image.title", "epotheke/${project.name}")
//        labels.put("org.opencontainers.image.url", "https://git.ecsec.de/ec/epotheke/cardlink")
//        labels.put("org.opencontainers.image.vendor", "ecsec GmbH")
//        labels.put("vendor", "ecsec GmbH")
//        labels.put("summary", "The microservice '${project.name}' as a component of the epotheke service.")
//        labels.put("url", "https://git.ecsec.de/ec/epotheke/cardlink")
//        labels.put("org.opencontainers.image.version", tag)
//        labels.put("version", tag)
//
//        for ((key, value) in labels) {
//
//            set("container-image.labels.\"$key\"", value)
//        }
//        set("container-image.tag", tag)
//    }
//}
//
//allOpen {
//    annotation("jakarta.persistence.Entity")
//    annotation("jakarta.persistence.Embeddable")
//    annotation("jakarta.ws.rs.Path")
//    annotation("jakarta.enterprise.context.ApplicationScoped")
//    annotation("io.quarkus.test.junit.QuarkusTest")
//    annotation("io.quarkus.test.junit.QuarkusIntegrationTest")
//}

//tasks.withType<Test> {
//    systemProperty("java.util.logging.manager", "org.jboss.logmanager.LogManager")
//}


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
