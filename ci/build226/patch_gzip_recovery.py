#!/usr/bin/env python3
"""Strict gzip/DEFLATE decoder with a narrowly scoped trailer-CRC recovery path.

The caller must still validate the recovered patch structurally, apply it with
zero fuzz against the expected baseline, and run the feature-specific validator.
"""
import struct
import zlib


def decode_gzip_payload(data: bytes) -> tuple[bytes, bool]:
    if len(data) < 18 or data[:3] != b"\x1f\x8b\x08":
        raise ValueError("Invalid or truncated gzip header.")
    flags = data[3]
    if flags & 0xE0:
        raise ValueError("Reserved gzip flags are not supported.")

    offset = 10
    if flags & 0x04:  # FEXTRA
        if offset + 2 > len(data) - 8:
            raise ValueError("Truncated gzip extra-field length.")
        extra_length = struct.unpack_from("<H", data, offset)[0]
        offset += 2
        if offset + extra_length > len(data) - 8:
            raise ValueError("Truncated gzip extra field.")
        offset += extra_length

    if flags & 0x08:  # FNAME
        end = data.find(b"\x00", offset, len(data) - 8)
        if end < 0:
            raise ValueError("Unterminated gzip filename.")
        offset = end + 1

    if flags & 0x10:  # FCOMMENT
        end = data.find(b"\x00", offset, len(data) - 8)
        if end < 0:
            raise ValueError("Unterminated gzip comment.")
        offset = end + 1

    if flags & 0x02:  # FHCRC: validate the low 16 bits of header CRC32.
        if offset + 2 > len(data) - 8:
            raise ValueError("Truncated gzip header checksum.")
        expected_header_crc = struct.unpack_from("<H", data, offset)[0]
        actual_header_crc = zlib.crc32(data[:offset]) & 0xFFFF
        if expected_header_crc != actual_header_crc:
            raise ValueError("Gzip header checksum mismatch.")
        offset += 2

    if offset >= len(data) - 8:
        raise ValueError("Gzip DEFLATE payload is empty or truncated.")

    deflate = data[offset:-8]
    decoder = zlib.decompressobj(-zlib.MAX_WBITS)
    try:
        payload = decoder.decompress(deflate) + decoder.flush()
    except zlib.error as error:
        raise ValueError(f"Invalid gzip DEFLATE stream: {error}") from error
    if not decoder.eof:
        raise ValueError("Gzip DEFLATE stream is incomplete (end-of-stream marker missing).")
    if decoder.unconsumed_tail:
        raise ValueError(f"Gzip DEFLATE stream has {len(decoder.unconsumed_tail)} unconsumed bytes.")
    if decoder.unused_data and any(byte != 0 for byte in decoder.unused_data):
        raise ValueError(f"Gzip DEFLATE stream has {len(decoder.unused_data)} non-padding trailing bytes.")

    stored_crc, stored_size = struct.unpack("<II", data[-8:])
    actual_crc = zlib.crc32(payload) & 0xFFFFFFFF
    actual_size = len(payload) & 0xFFFFFFFF
    if actual_size != stored_size:
        raise ValueError("Gzip uncompressed-size trailer mismatch.")
    return payload, actual_crc == stored_crc
