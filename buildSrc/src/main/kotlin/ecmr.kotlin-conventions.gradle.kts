plugins {
    kotlin("jvm")
}

val javaToolchain: String by project
kotlin {
    java {
        consistentResolution {
            useCompileClasspathVersions()
        }
    }
    jvmToolchain {
        languageVersion = JavaLanguageVersion.of(javaToolchain)
    }
}


tasks.test {
    useJUnitPlatform()
}

val testHeapSize: String by project
tasks.withType<Test> {
    maxHeapSize = testHeapSize
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    compilerOptions {
        progressiveMode = true
        javaParameters = true
    }
}
