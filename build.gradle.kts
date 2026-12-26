plugins {
    id("dev.prism")
}

group = "com.efficio"
version = "0.1.0"

prism {
    metadata {
        modId = "efficio"
        name = "Efficio"
        description = "Shared library and rendering utilities for Aes Efficio mods."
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
    tasks.withType<Jar>().configureEach {
        exclude("**/*Sdk*", "**/*sdk*", "**/*IdlePay*", "**/*idlepay*")
    }
}
