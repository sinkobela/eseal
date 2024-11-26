import org.springframework.boot.gradle.tasks.bundling.BootBuildImage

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
    val repoPath = System.getenv("CI_REGISTRY_IMAGE")?.let {
        if (it.isNotEmpty() && !it.endsWith("/")) {
            "$it/"
        } else it
    } ?: ""
    val baseImageName = "$repoPath${project.name}"
    // use branch name or tag as image name
    val branchOrTag = System.getenv("CI_COMMIT_REF_NAME")?.let { ":$it" } ?: ""
    imageName.set("$baseImageName$branchOrTag")

    // calculate additional tags
    System.getenv("CI_COMMIT_TAG")?.let { tagStr ->
        // if we have a release tag, add it and the latest tag
        if ("^v\\d+\\.\\d+\\.\\d+(-rc\\.\\d+)?\$".toRegex().matches(tagStr)) {
            val version = tagStr.removePrefix("v")
            tags.add("$baseImageName:$version")
            tags.add("$baseImageName:latest")
        }
    }
    System.getenv("CI_COMMIT_SHORT_SHA")?.let { sha ->
        tags.add("$baseImageName:commit-$sha")
    }

    docker {
        // provide docker host to builder
        // this is needed by podman and should probably fine for docker as well
        // https://docs.spring.io/spring-boot/gradle-plugin/packaging-oci-image.html
        //bindHostToBuilder.set(true)

        publishRegistry {
            System.getenv("CI_REGISTRY_USER")?.let {
                username.set(it)
            }
            System.getenv("CI_REGISTRY_PASSWORD")?.let {
                password.set(it)
            }
        }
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
