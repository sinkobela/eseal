plugins {
    `maven-publish`
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            // Include the artifacts from the jar, javadocJar and sourcesJar tasks
            artifact(tasks.named("bootJar"))
            System.getenv("CI_COMMIT_TAG")?.let { tagStr ->
                // if we have a release tag, override the version
                if ("^v\\d+\\.\\d+\\.\\d+(-rc\\.\\d+)?\$".toRegex().matches(tagStr)) {
                    version = tagStr.removePrefix("v")
                }
            }

            versionMapping {
                usage("java-api") {
                    fromResolutionOf("runtimeClasspath")
                }
                usage("java-runtime") {
                    fromResolutionResult()
                }
            }
        }
    }
    repositories {
        maven {
            val projectId = System.getenv("CI_PROJECT_ID")
            name = "eseal"
            url = uri("https://git.openlogisticsfoundation.org/api/v4/projects/${projectId}/packages/maven")
            credentials(HttpHeaderCredentials::class) {
                name = "Job-Token"
                value = System.getenv("CI_JOB_TOKEN")
            }
            authentication {
                create<HttpHeaderAuthentication>("header")
            }
        }
    }
}
