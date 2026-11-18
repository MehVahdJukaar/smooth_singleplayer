plugins {
    id("com.possible-triangle.fabric")
}

fabric {
    dependOn(project(":common"))
    accessWidener(project(":common"))
}

dependencies {
    modRuntimeOnly("curse.maven:sodium-394468:8888037")

    modCompileOnly("maven.modrinth:modmenu:21.0.1")
    modLocalRuntime("maven.modrinth:modmenu:21.0.1")
}
