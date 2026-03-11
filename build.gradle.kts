/*
 * Kotlin
 *
 * Copyright 2026 MicroEJ Corp. All rights reserved.
 * Use of this source code is governed by a BSD-style license that can be found with this software.
 *
 * Build: 7E4D1F7C
 */

plugins {
    id("com.microej.gradle.application") version "1.5.0"
}

group = "com.microej.example"
version = "1.0.0"

microej {
    applicationEntryPoint = "com.microej.example.flatbuffersexample.Main"
    skippedCheckers = "nullanalysis"
}

// Detect platform for flatc binary download from GitHub releases
val flatcAsset: String = run {
    val os = System.getProperty("os.name").lowercase()
    val arch = System.getProperty("os.arch").lowercase()
    when {
        os.contains("windows") -> "Windows.flatc.binary.zip"
        os.contains("linux") -> "Linux.flatc.binary.g++-13.zip"
        os.contains("mac") || os.contains("darwin") -> {
            if (arch.contains("aarch64") || arch.contains("arm64")) "Mac.flatc.binary.zip"
            else "MacIntel.flatc.binary.zip"
        }

        else -> error("Unsupported OS: $os")
    }
}

val flatbuffersTools by configurations.creating { isTransitive = false }

dependencies {
    implementation("ej.api:edc:1.3.7")
    implementation("ej.library.eclasspath:bytebuffer:1.2.0")
    implementation("ej.library.eclasspath:logging:1.2.1")

    implementation("com.google:flatbuffers:2.1.0")
    flatbuffersTools("com.google:flatbuffers:2.1.0:tools@zip")

    microejVee("com.nxp.vee.mimxrt1170:vee-port:3.0.0")
}

val generatedFbsDir = layout.buildDirectory.dir("generated/fbs")

// --- Extract flatc-microej tools from FlatBuffers library package ---

val extractFlatcTools by tasks.registering(Copy::class) {
    description = "Extract flatc-microej wrapper from FlatBuffers dependency"
    from(flatbuffersTools.elements.map { files -> files.map { zipTree(it) } })
    into(layout.buildDirectory.dir("flatc-tools"))
}

// --- Download flatc from official Google GitHub releases ---

val resolveFlatc by tasks.registering {
    description = "Download flatc binary from Google GitHub releases"

    dependsOn(extractFlatcTools)

    val toolsDir = layout.buildDirectory.dir("flatc-tools").get().asFile
    val isWindows = System.getProperty("os.name").lowercase().contains("windows")
    val flatcFile = layout.buildDirectory.file(if (isWindows) "flatc-tools/flatc.exe" else "flatc-tools/flatc")

    outputs.file(flatcFile)

    doLast {
        val versionFile = File(toolsDir, "flatc.version")
        if (!versionFile.exists()) {
            throw GradleException("flatc.version file not found in tools package")
        }
        val flatcVersion = "v${versionFile.readText().trim()}"
        logger.lifecycle("flatc version required: $flatcVersion ($flatcAsset)")

        val flatcUrl = "https://github.com/google/flatbuffers/releases/download/$flatcVersion/$flatcAsset"
        val zipDest = File(toolsDir, flatcAsset)
        toolsDir.mkdirs()

        // Download the zip
        ant.invokeMethod("get", mapOf("src" to flatcUrl, "dest" to zipDest, "skipexisting" to true))
        logger.lifecycle("Downloaded flatc $flatcVersion from $flatcAsset")

        // Extract the zip
        copy {
            from(zipTree(zipDest))
            into(toolsDir)
        }

        // Rename the extracted binary to the expected name
        val expectedNames = setOf("flatc", "flatc.exe")
        val extractedFlatc = toolsDir.listFiles()?.firstOrNull { f ->
            f.name in expectedNames && f != flatcFile.get().asFile
        }
        val dest = flatcFile.get().asFile
        if (extractedFlatc != null && extractedFlatc != dest) {
            extractedFlatc.renameTo(dest)
        }
        dest.setExecutable(true)
        logger.lifecycle("flatc ready at ${dest.name}")
    }
}

// --- generateFlatBuffers task ---
val generateFlatBuffers by tasks.registering {
    description = "Generate Java sources from .fbs files"
    group = "flatbuffers"

    dependsOn(resolveFlatc)

    val outDir = generatedFbsDir.get().asFile

    // Auto-discover all directories under src/ that contain .fbs files
    val fbsDirs = listOf(file("src/main"), file("src/test")).flatMap { srcDir ->
        srcDir.listFiles { f ->
            f.isDirectory && f.name != "java" && f.name != "resources"
        }?.filter { dir ->
            fileTree(dir).matching { include("**/*.fbs") }.files.isNotEmpty()
        } ?: emptyList()
    }

    fbsDirs.forEach { inputs.dir(it) }
    outputs.dir(outDir)

    doLast {
        var count = 0
        val toolsDir = layout.buildDirectory.dir("flatc-tools").get().asFile
        val flatcMicroej = File(toolsDir, "flatc-microej.py")

        val pythonCmd = listOf("python3", "python").firstOrNull { cmd ->
            try {
                Runtime.getRuntime().exec(arrayOf(cmd, "--version")).waitFor() == 0
            } catch (_: Exception) {
                false
            }
        } ?: throw GradleException("No python or python3 found on PATH")

        fbsDirs.forEach { fbsDir ->
            fileTree(fbsDir).matching { include("**/*.fbs") }.forEach { fbsFile ->
                logger.lifecycle("Generating ${fbsFile.relativeTo(fbsDir)} ...")
                project.exec {
                    commandLine(
                        pythonCmd,
                        flatcMicroej.absolutePath,
                        "-o", outDir.absolutePath,
                        fbsFile.absolutePath
                    )
                }
                count++
            }
        }

        if (count == 0) {
            logger.lifecycle("No .fbs files found, skipping.")
        } else {
            logger.lifecycle("Done: $count fbs files generated via flatc-microej.")
        }
    }
}

sourceSets {
    main {
        java {
            srcDir(generatedFbsDir)
        }
    }
}

tasks.named("compileJava") { dependsOn(generateFlatBuffers) }
tasks.named("sourcesJar") { dependsOn(generateFlatBuffers) }
tasks.named("shrinkRuntimeEnvironment") { dependsOn(generateFlatBuffers) }
