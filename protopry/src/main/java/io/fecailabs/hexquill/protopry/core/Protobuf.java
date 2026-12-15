package io.fecailabs.hexquill.protopry.core;

import java.util.ArrayList;
import java.util.List;

public final class Protobuf {

    private Protobuf() {
    }

    public record Field(int fieldNumber, int wireType) {
    }

    public record Varint(long value, int nextPosition) {
    }

    public static Varint readVarint(byte[] data, int position) {
        long result = 0;
        int shift = 0;
        int pos = position;
        while (pos < data.length && shift < 64) {
            byte b = data[pos++];
            result |= (long) (b & 0x7F) << shift;
            if ((b & 0x80) == 0) {
                return new Varint(result, pos);
            }
            shift += 7;
        }
        return new Varint(result, pos);
    }

    public static List<Field> decode(byte[] data) {
        List<Field> fields = new ArrayList<>();
        if (data == null) {
            return fields;
        }
        int pos = 0;
        while (pos < data.length) {
            Varint tag = readVarint(data, pos);
            pos = tag.nextPosition();
            int fieldNumber = (int) (tag.value() >>> 3);
            int wireType = (int) (tag.value() & 0x7);
            if (fieldNumber == 0) {
                break;
            }
            fields.add(new Field(fieldNumber, wireType));
            switch (wireType) {
                case 0 -> pos = readVarint(data, pos).nextPosition();
                case 1 -> pos += 8;
                case 5 -> pos += 4;
                case 2 -> {
                    Varint len = readVarint(data, pos);
                    pos = len.nextPosition() + (int) len.value();
                }
                default -> {
                    return fields;
                }
            }
            if (pos < 0 || pos > data.length) {
                break;
            }
        }
        return fields;
    }
}
