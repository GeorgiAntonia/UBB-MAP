plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.postgresql:postgresql:42.7.7")
}

javafx {
    version = "24"
    modules = listOf("javafx.controls", "javafx.fxml")
}

sourceSets {
    main {
        java.setSrcDirs(listOf("src"))
        resources.setSrcDirs(listOf("src/main/resources"))
    }
}

application {
    mainClass.set("app.Main")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(24))
    }
}
