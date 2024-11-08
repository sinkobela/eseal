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
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
        progressiveMode = true
    }
    jvmToolchain {
        languageVersion = JavaLanguageVersion.of(javaToolchain)
    }
    //java.targetCompatibility = JavaVersion.valueOf("11")
}


tasks.test {
    useJUnitPlatform()
}

val testHeapSize: String by project
tasks.withType<Test> {
    maxHeapSize = testHeapSize
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    compilerOptions.javaParameters = true
}
