package io.fecailabs.hexquill.protopry.core;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public final class GrpcWeb {

    private GrpcWeb() {
    }

    public record Frame(int flag, byte[] payload) {
        public boolean isTrailer() {
            return (flag & 0x80) != 0;
        }
    }

    public static boolean isGrpcWeb(String contentType) {
        return contentType != null && contentType.toLowerCase().contains("application/grpc-web");
    }

    public static boolean isTextVariant(String contentType) {
        return contentType != null && contentType.toLowerCase().contains("grpc-web-text");
    }

    public static byte[] normalize(byte[] body, boolean textVariant) {
        if (!textVariant) {
            return body;
        }
        try {
            return Base64.getDecoder().decode(new String(body).trim());
        } catch (IllegalArgumentException e) {
            return body;
        }
    }

    public static List<Frame> decodeFrames(byte[] data) {
        List<Frame> frames = new ArrayList<>();
        if (data == null) {
            return frames;
        }
        int i = 0;
        while (i + 5 <= data.length) {
            int flag = data[i] & 0xFF;
            long len = ((long) (data[i + 1] & 0xFF) << 24)
                    | ((data[i + 2] & 0xFF) << 16)
                    | ((data[i + 3] & 0xFF) << 8)
                    | (data[i + 4] & 0xFF);
            i += 5;
            if (len < 0 || i + len > data.length) {
                break;
            }
            byte[] payload = new byte[(int) len];
            System.arraycopy(data, i, payload, 0, (int) len);
            frames.add(new Frame(flag, payload));
            i += (int) len;
        }
        return frames;
    }
}
