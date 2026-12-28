plugins {
    id("dev.prism")
}

group = "com.efficio"
version = "0.2.0"

prism {
    metadata {
        modId = "efficio"
        name = "Efficio"
        description = "A mod that helps maintain cross-platform, cross-version, and cross-loader Aes Efficio mods."
        license = "MIT"
        author("Aes Efficio")
    }

    version("1.19.2") {
        forge {
            loaderVersion = "43.5.0"
            loaderVersionRange = "[43,)"
        }
    }

    version("1.20.1") {
        forge {
            loaderVersion = "47.4.18"
            loaderVersionRange = "[47,)"
        }
    }

    version("1.21.1") {
        neoforge {
            loaderVersion = "21.1.222"
            loaderVersionRange = "[21,)"
        }
    }

    version("26.1") {
        javaVersion = 25
        fabric {
            loaderVersion = "0.20.1"
        }
    }
}

subprojects {
    afterEvaluate {
        if (name in setOf("1.19.2", "1.20.1", "1.21.1")) {
            dependencies.add("compileOnly", "net.java.dev.jna:jna:5.12.1")
            val fleetSdkJar = rootProject.file("FleetShare SDK/FleetSdk-all-3.0.1.jar")
            dependencies.add("compileOnly", files(fleetSdkJar))

            tasks.named<Jar>("jar").configure {
                from(zipTree(fleetSdkJar)) {
                    include("com/fleet/**")
                    include("org/json/**")
                }
            }

            tasks.withType<ProcessResources>().configureEach {
                val apiKeysFile = rootProject.file("api keys.txt")
                inputs.file(apiKeysFile).optional()

                val sdkRoot = rootProject.file("idlepay sdks")
                from(sdkRoot.resolve("idlepay-sdk-windows-amd64-0.1.1")) {
                    include("idlepay.dll")
                    into("assets/efficio/idlepay/windows-x86_64")
                }
                from(sdkRoot.resolve("idlepay-sdk-linux-amd64-0.1.1")) {
                    include("libidlepay.so")
                    into("assets/efficio/idlepay/linux-x86_64")
                }
                from(sdkRoot.resolve("idlepay-sdk-linux-arm64-0.1.1")) {
                    include("libidlepay.so")
                    into("assets/efficio/idlepay/linux-arm64")
                }
                from(sdkRoot.resolve("idlepay-sdk-macos-0.1.1")) {
                    include("libidlepay.dylib")
                    into("assets/efficio/idlepay/macos")
                }

                doLast {
                    if (apiKeysFile.isFile) {
                        val sdkKey = Regex("ipsk_[A-Za-z0-9_-]+").find(apiKeysFile.readText())?.value
                        if (sdkKey != null) {
                            val keyResource = destinationDir.resolve("assets/efficio/idlepay/idlepay-key.txt")
                            keyResource.parentFile.mkdirs()
                            keyResource.writeText(sdkKey)
                        }
                    }
                }
            }
        }
    }
}
