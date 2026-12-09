plugins {
    id("com.possible-triangle.fabric")
}

fabric {
    dependOn(project(":common"))
    accessWidener(project(":common"))
}

dependencies {
    modRuntimeOnly("maven.modrinth:sodium:mc26.4-0.9.4-fabric")

    modCompileOnly("maven.modrinth:modmenu:21.0.1")
    localRuntime("maven.modrinth:modmenu:21.0.1")
}
