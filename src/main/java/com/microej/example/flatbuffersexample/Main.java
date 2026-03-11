/*
 * Java
 *
 * Copyright 2026 MicroEJ Corp. All rights reserved.
 * Use of this source code is governed by a BSD-style license that can be found with this software.
 *
 * Build: 7E4D1F7C
 */
package com.microej.example.flatbuffersexample;

import java.nio.ByteBuffer;
import java.util.logging.Logger;

import com.google.flatbuffers.FlatBufferBuilder;

/**
 * Serializes a message to a byte array using FlatBuffers.
 * <p>
 * The message is then deserialized from the byte array and its content printed on the standard output.
 */
public class Main {

	private static final char NEW_LINE = '\n';

	/**
	 * Entry point of the example.
	 *
	 * @param args
	 *            not used.
	 */
	public static void main(String[] args) {
		byte[] array = serialize();
		deserialize(array);
	}

	private static byte[] serialize() {
		Logger logger = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);
		logger.info("Serializing the message...");

		FlatBufferBuilder builder = new FlatBufferBuilder(256);

		// Strings must be created before the table that references them.
		int subjectOffset = builder.createString("Hello");
		int messageContentOffset = builder.createString("Hello World!");

		// Build the AppMessage table using the convenience method.
		long dateSeconds = System.currentTimeMillis() / 1000;
		int messageOffset = AppMessage.createAppMessage(builder, 42, subjectOffset, messageContentOffset, dateSeconds,
				Encryption.PGP);

		// Finalize the buffer.
		AppMessage.finishAppMessageBuffer(builder, messageOffset);

		byte[] output = builder.sizedByteArray();
		logger.info("Serialized into " + output.length + " bytes");
		return output;
	}

	private static void deserialize(byte[] array) {
		ByteBuffer buffer = ByteBuffer.wrap(array);
		AppMessage message = AppMessage.getRootAsAppMessage(buffer);
		logMessage(message);
	}

	private static void logMessage(AppMessage message) {
		Logger logger = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);
		StringBuilder builder = new StringBuilder();
		builder.append("Deserializing the message:").append(NEW_LINE);
		builder.append("> id: ").append(message.id()).append(NEW_LINE);
		builder.append("> subject: ").append(message.subject()).append(NEW_LINE);
		builder.append("> message: ").append(message.messageContent()).append(NEW_LINE);
		builder.append("> date: ").append(message.dateSeconds()).append(NEW_LINE);
		builder.append("> encryption: ").append(Encryption.name(message.encryption()));
		String logMessage = builder.toString();
		logger.info(logMessage);
	}
}
