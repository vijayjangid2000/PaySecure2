plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    id("org.springframework.boot") version "3.5.7"
    id("io.spring.dependency-management") version "1.1.7"

    id("org.asciidoctor.jvm.convert") version "3.3.2"
    id("nu.studer.jooq") version "8.2" // JOOQ plugin for Gradle
    id("org.flywaydb.flyway") version "9.22.3" // Flyway plugin for Gradle
    id("org.openapi.generator") version "7.0.1" // ✅ OpenAPI Generator Plugin

}

group = "com.vijay"
version = "0.0.1-SNAPSHOT"
description = "PaySecure2"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

extra["snippetsDir"] = file("build/generated-snippets")
extra["springCloudVersion"] = "2025.0.0"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")

    implementation("org.springframework.boot:spring-boot-starter-jooq")

    implementation("org.flywaydb:flyway-core")
    implementation("org.flywaydb:flyway-database-postgresql")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    developmentOnly("org.springframework.boot:spring-boot-devtools")
    runtimeOnly("org.postgresql:postgresql")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // jooq dependencies for generating code
    jooqGenerator("org.jooq:jooq-meta:3.18.5") // Adjust version as per your JOOQ version
    jooqGenerator("org.jooq:jooq-codegen:3.18.5")
    jooqGenerator("org.postgresql:postgresql")
    implementation("org.yaml:snakeyaml:2.0") // ✅ Required for YAML parsing


    // open api generation
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.3.0") // ✅ Swagger UI
    implementation("io.swagger.core.v3:swagger-annotations:2.2.16") // ✅ OpenAPI annotations


    implementation("org.yaml:snakeyaml:2.0") // ✅ Required for YAML parsing

    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")

    implementation("org.springframework.boot:spring-boot-starter-aop")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
    }
}



val dbUrl: String = "jdbc:postgresql://localhost:5432/postgres"
val dbUser: String = "postgres"
val dbPass: String = "postgres"
val dbSchema: String = "pay_secure"


flyway {
    url = dbUrl
    user = dbUser
    password = dbPass
    schemas = arrayOf(dbSchema)
    baselineOnMigrate = true
    baselineVersion = "1"
    validateOnMigrate = true
    cleanDisabled = false
}



kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}


tasks.test {
    outputs.dir(project.extra["snippetsDir"]!!)
}

tasks.asciidoctor {
    inputs.dir(project.extra["snippetsDir"]!!)
    dependsOn(tasks.test)
}

tasks.test {
    outputs.dir(project.extra["snippetsDir"]!!)
}

jooq {
    version.set("3.20.5")
    configurations {
        create("main").apply {
            generateSchemaSourceOnCompilation.set(false)
            jooqConfiguration.apply {
                logging = org.jooq.meta.jaxb.Logging.WARN
                jdbc.apply {
                    driver = "org.postgresql.Driver"
                    url = dbUrl
                    user = dbUser
                    password = dbPass
                }
                generator.apply {
                    name = "org.jooq.codegen.KotlinGenerator"
                    database.apply {
                        name = "org.jooq.meta.postgres.PostgresDatabase"
                        inputSchema = dbSchema
                    }
                    generate.apply {
                        isDeprecated = false
                        isRecords = true
                        isFluentSetters = true
                        isKotlinSetterJvmNameAnnotationsOnIsPrefix = true
                        isKotlinNotNullRecordAttributes = true
                        isJavaTimeTypes = true
                        isPojos = true
                        isJavaBeansGettersAndSetters = true
                    }
                    target.apply {
                        packageName = "app.generated.jooq"
                        directory = layout.buildDirectory.dir("generated/jooq").get().asFile.absolutePath
                    }
                }
            }
        }
    }
}

flyway {
    url = dbUrl
    user = dbUser
    password = dbPass
    schemas = arrayOf(dbSchema)
    baselineOnMigrate = true
    baselineVersion = "1"
    validateOnMigrate = true
    cleanDisabled = false
}

openApiGenerate {
    generatorName.set("kotlin-spring")
    inputSpec.set("$rootDir/src/main/resources/api.yaml")  // ✅ API definition file
    outputDir.set(
        layout.buildDirectory.dir("generated/openapi").get().asFile.absolutePath
    )  // ✅ Store in `build/generated/openapi/`
    apiPackage.set("app.generated.api")
    modelPackage.set("app.generated.models")

    generateApiTests.value(false)
    generateModelTests.value(false)
    generateModelDocumentation.value(false)
    generateApiDocumentation.set(false)
    configOptions.set(
        mapOf(
            "useMutableModels" to "true",
            "interfaceOnly" to "true",
            "useSpringBoot3" to "true",
            "useTags" to "true",  // ✅ Ensures APIs are generated per tag
            "apiNameSuffix" to "Controller",  // ✅ Adds `Controller` suffix to files
            "useBeanValidation" to "false",
            "serializableModel" to "true",
            "enumPropertyNaming" to "original",
            "hideGenerationTimestamp" to "true",
            "serializationLibrary" to "jackson",
        )
    )


}



tasks.named("compileKotlin") {
    dependsOn("generateJooq")  // ✅ Ensures JOOQ runs before Kotlin compilation
    dependsOn("openApiGenerate")  // ✅ Ensures OpenAPI is generated before Kotlin compilation
}

tasks.withType<JavaCompile> {
    dependsOn("openApiGenerate", "generateJooq")  // ✅ Ensure JOOQ & OpenAPI are generated before compilation
}

sourceSets {
    main {
        java {
            srcDir(layout.buildDirectory.dir("generated/jooq"))  // ✅ JOOQ code
            srcDir(layout.buildDirectory.dir("generated/openapi"))  // ✅ OpenAPI code
        }
    }
}


