package io.fecailabs.hexquill.protopry.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProtobufTest {

    @Test
    void readsVarint150() {
        byte[] data = {(byte) 0x96, 0x01};
        Protobuf.Varint v = Protobuf.readVarint(data, 0);
        assertEquals(150, v.value());
        assertEquals(2, v.nextPosition());
    }

    @Test
    void decodesVarintAndLengthDelimitedFields() {
        byte[] data = {
                0x08, (byte) 0x96, 0x01,
                0x12, 0x07, 't', 'e', 's', 't', 'i', 'n', 'g'
        };
        List<Protobuf.Field> fields = Protobuf.decode(data);
        assertEquals(2, fields.size());
        assertEquals(1, fields.get(0).fieldNumber());
        assertEquals(0, fields.get(0).wireType());
        assertEquals(2, fields.get(1).fieldNumber());
        assertEquals(2, fields.get(1).wireType());
    }

    @Test
    void stopsOnTruncatedInput() {
        byte[] data = {0x08};
        assertEquals(1, Protobuf.decode(data).size());
    }
}
