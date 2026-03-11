![SDK 6 Compatible](https://shields.microej.com/endpoint?url=https://repository.microej.com/packages/badges/sdk_6.0.json)

# Overview

This example project shows how to use FlatBuffers with MicroEJ.

FlatBuffers is a cross-platform serialization library developed by Google.
It allows accessing serialized data without parsing or unpacking, providing zero-copy access to the data.

FlatBuffers consists in:

- a schema language (`.fbs` files) that describes the structure of the data.
- a compiler (`flatc`) that generates source code from that schema.
- a library that is used by the generated source code for the serialization.

For more information about FlatBuffers, please refer to https://flatbuffers.dev.

## Project structure

- `src/main`
    - `java`
        - `Main.java`: the entry point of the example.
    - `fbs`
        - `AppMessage.fbs`: defines the data structure of the message used in this example.

## Java files generation

When building this project, the data format classes are automatically generated from the `.fbs` files located in
`src/main/fbs`
using the `flatc-microej` wrapper. This wrapper runs the FlatBuffers schema compiler (`flatc`) and then applies
post-processing to make the generated code compatible with MicroEJ.

The `flatc-microej` wrapper is retrieved from the FlatBuffers library package (`com.google:flatbuffers:tools`),
and the `flatc` binary is downloaded automatically from the
official [Google FlatBuffers releases](https://github.com/google/flatbuffers/releases).
The required `flatc` version is determined by the library package.

The Java files are generated in the directory `build/generated/fbs`.

Refer to the `flatbuffers` section of the `build.gradle.kts` file for more details on the configuration used in this
project.

# Requirements

- MICROEJ SDK 6.
- A VEE Port that contains:

    - EDC-1.3.7 or higher.

This example has been tested on:

- MIMXRT1170 VEE Port 3.1.0.

# Usage

By default, the example will use the MIMXRT1170 VEE Port.

Refer to the [Select a VEE Port](https://docs.microej.com/en/latest/SDK6UserGuide/selectVeePort.html) documentation for
more information.

## Run on simulator

In IntelliJ IDEA or Android Studio:

- Open the Gradle tool window by clicking on the elephant icon on the right side,
- Expand the `Tasks` list,
- From the `Tasks` list, expand the `microej` list,
- Double-click on `runOnSimulator`,
- The application starts, the traces are visible in the Run view.

Alternative ways to run in simulation are described in
the [Run on Simulator](https://docs.microej.com/en/latest/SDK6UserGuide/runOnSimulator.html) documentation.

## Run on device

Make sure to properly set up the VEE Port environment before going further.
Refer to the VEE Port README for more information.

In IntelliJ IDEA or Android Studio:

- Open the Gradle tool window by clicking on the elephant on the right side,
- Expand the `Tasks` list,
- From the `Tasks` list, expand the `microej` list,
- Double-Click on `runOnDevice`.
- The device is flashed. Use the appropriate tool to retrieve the execution traces.

Alternative ways to run on device are described in
the [Run on Device](https://docs.microej.com/en/latest/SDK6UserGuide/runOnDevice.html) documentation.

# Dependencies

_All dependencies are retrieved transitively by gradle_.

# Source

N/A

# Restrictions

None.

---
_Markdown_
_Copyright 2026 MicroEJ Corp. All rights reserved._
_Use of this source code is governed by a BSD-style license that can be found with this software._
