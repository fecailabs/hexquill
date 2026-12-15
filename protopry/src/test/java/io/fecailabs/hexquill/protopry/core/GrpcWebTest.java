package io.fecailabs.hexquill.protopry.core;

import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrpcWebTest {

    @Test
    void detectsContentTypes() {
        assertTrue(GrpcWeb.isGrpcWeb("application/grpc-web+proto"));
        assertTrue(GrpcWeb.isTextVariant("application/grpc-web-text"));
        assertFalse(GrpcWeb.isTextVariant("application/grpc-web+proto"));
        assertFalse(GrpcWeb.isGrpcWeb("application/json"));
    }

    @Test
    void decodesSingleFrame() {
        byte[] data = {0x00, 0x00, 0x00, 0x00, 0x02, 0x08, (byte) 0x96};
        List<GrpcWeb.Frame> frames = GrpcWeb.decodeFrames(data);
        assertEquals(1, frames.size());
        assertArrayEquals(new byte[]{0x08, (byte) 0x96}, frames.get(0).payload());
        assertFalse(frames.get(0).isTrailer());
    }

    @Test
    void recognisesTrailerFrame() {
        byte[] data = {(byte) 0x80, 0x00, 0x00, 0x00, 0x01, 0x41};
        List<GrpcWeb.Frame> frames = GrpcWeb.decodeFrames(data);
        assertEquals(1, frames.size());
        assertTrue(frames.get(0).isTrailer());
    }

    @Test
    void normalisesBase64TextVariant() {
        byte[] raw = {0x00, 0x00, 0x00, 0x00, 0x01, 0x41};
        byte[] encoded = Base64.getEncoder().encode(raw);
        assertArrayEquals(raw, GrpcWeb.normalize(encoded, true));
    }
}
