package com.shopsphere.order.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * @author Rabiya Poltharan
 * @since 8/13/25
 */
@Slf4j
@Component
public class CompressionUtil {
    public ByteBuffer compressString(String input) {

        try {
            // Compress the UTF-8 encoded String into a byte[]
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            GZIPOutputStream gzipOutputStream = new GZIPOutputStream(byteArrayOutputStream);
            gzipOutputStream.write(input.getBytes(StandardCharsets.UTF_8));
            gzipOutputStream.close();
            byteArrayOutputStream.close();
            byte[] compressedBytes = byteArrayOutputStream.toByteArray();

            // The following code writes the compressed bytes to a ByteBuffer.
            // A simpler way to do this is by simply calling
            // ByteBuffer.wrap(compressedBytes);
            // However, the longer form below shows the importance of resetting the
            // position of the buffer
            // back to the beginning of the buffer if you are writing bytes directly
            // to it, since the SDK
            // will consider only the bytes after the current position when sending
            // data to DynamoDB.
            // Using the "wrap" method automatically resets the position to zero.

            ByteBuffer buffer = ByteBuffer.allocate(compressedBytes.length);
            buffer.put(compressedBytes, 0, compressedBytes.length);
            // Important: reset the position of the ByteBuffer to the beginning
            buffer.position(0);
            return buffer;
        } catch (Exception exception) {
            log.error("Exception while compressing the data", exception);
            throw new RuntimeException(exception);
        }
    }

    public String uncompressString(ByteBuffer input) {

        try {
            byte[] bytes = input.array();
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            GZIPInputStream gzipInputStream = new GZIPInputStream(byteArrayInputStream);

            int chunkSize = 1024;
            byte[] buffer = new byte[chunkSize];
            int length;
            while ((length = gzipInputStream.read(buffer, 0, chunkSize)) != -1) {
                byteArrayOutputStream.write(buffer, 0, length);
            }

            String result = byteArrayOutputStream.toString(StandardCharsets.UTF_8);

            gzipInputStream.close();
            byteArrayOutputStream.close();
            byteArrayInputStream.close();

            return result;
        } catch (Exception exception) {
            log.error("Exception while un-compressing the data", exception);
            throw new RuntimeException(exception);
        }
    }

}
