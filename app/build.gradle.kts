plugins { id("com.android.application") }

android {
    namespace = "org.jwos.preview"
    compileSdk = 35
    defaultConfig {
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.2"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":modules:daily-text"))
    testImplementation("junit:junit:4.13.2")
}

abstract class WallpaperTask : DefaultTask() {
    @get:InputFile
    abstract val image: RegularFileProperty
    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction fun prepare() {
        image.get().asFile.copyTo(output.file("drawable-nodpi/lake.png").get().asFile, overwrite = true)
    }
}

val wallpaper = tasks.register<WallpaperTask>("prepareWallpaper") {
    image.set(rootProject.layout.projectDirectory.file("images/papel-de-parede-padrao.png"))
}
androidComponents.onVariants { variant ->
    variant.sources.res?.addGeneratedSourceDirectory(wallpaper, WallpaperTask::output)
}
