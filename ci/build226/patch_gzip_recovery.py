#!/usr/bin/env python3
"""Strict RFC 1952 gzip decoder with bounded multi-member CRC recovery.

A trailer CRC mismatch is recoverable only after every raw DEFLATE member has
reached EOF and every member's ISIZE matches. The caller must additionally
validate the recovered unified patch, apply it with zero fuzz, and run the
feature-specific source validator.
"""
import struct
import zlib

_GZIP_MAGIC = b"\x1f\x8b\x08"
_MAX_MEMBERS = 16
_MAX_OUTPUT_BYTES = 16 * 1024 * 1024


def _header_end(data: bytes, start: int) -> int:
    if start + 10 > len(data) or data[start:start + 3] != _GZIP_MAGIC:
        raise ValueError("Invalid or truncated gzip member header.")
    flags = data[start + 3]
    if flags & 0xE0:
        raise ValueError("Reserved gzip flags are not supported.")
    offset = start + 10

    if flags & 0x04:  # FEXTRA
        if offset + 2 > len(data):
            raise ValueError("Truncated gzip extra-field length.")
        extra_length = struct.unpack_from("<H", data, offset)[0]
        offset += 2
        if offset + extra_length > len(data):
            raise ValueError("Truncated gzip extra field.")
        offset += extra_length

    if flags & 0x08:  # FNAME
        end = data.find(b"\x00", offset)
        if end < 0:
            raise ValueError("Unterminated gzip filename.")
        offset = end + 1

    if flags & 0x10:  # FCOMMENT
        end = data.find(b"\x00", offset)
        if end < 0:
            raise ValueError("Unterminated gzip comment.")
        offset = end + 1

    if flags & 0x02:  # FHCRC: low 16 bits of CRC32 over the header.
        if offset + 2 > len(data):
            raise ValueError("Truncated gzip header checksum.")
        expected = struct.unpack_from("<H", data, offset)[0]
        actual = zlib.crc32(data[start:offset]) & 0xFFFF
        if expected != actual:
            raise ValueError("Gzip header checksum mismatch.")
        offset += 2
    return offset


def decode_gzip_payload(data: bytes, *, allow_isize_mismatch: bool = False) -> tuple[bytes, bool]:
    if len(data) < 18 or data[:3] != _GZIP_MAGIC:
        raise ValueError("Invalid or truncated gzip header.")

    offset = 0
    payloads = []
    all_crcs_valid = True
    member_count = 0
    total_size = 0

    while offset < len(data):
        if data[offset:] and not any(data[offset:]):
            break  # RFC-compatible zero padding after the final member.
        if data[offset:offset + 3] != _GZIP_MAGIC:
            raise ValueError("Unexpected non-gzip data after a gzip member.")
        member_count += 1
        if member_count > _MAX_MEMBERS:
            raise ValueError("Gzip member count exceeds the recovery limit.")

        deflate_start = _header_end(data, offset)
        if deflate_start >= len(data):
            raise ValueError("Gzip DEFLATE payload is empty or truncated.")

        decoder = zlib.decompressobj(-zlib.MAX_WBITS)
        try:
            payload = decoder.decompress(data[deflate_start:]) + decoder.flush()
        except zlib.error as error:
            raise ValueError(f"Invalid gzip DEFLATE stream: {error}") from error
        if not decoder.eof:
            raise ValueError("Gzip DEFLATE stream is incomplete (end-of-stream marker missing).")
        if decoder.unconsumed_tail:
            raise ValueError(f"Gzip DEFLATE stream has {len(decoder.unconsumed_tail)} unconsumed bytes.")

        consumed_deflate = len(data[deflate_start:]) - len(decoder.unused_data)
        trailer_start = deflate_start + consumed_deflate
        if trailer_start + 8 > len(data):
            raise ValueError("Gzip member trailer is truncated.")
        stored_crc, stored_size = struct.unpack_from("<II", data, trailer_start)
        actual_crc = zlib.crc32(payload) & 0xFFFFFFFF
        actual_size = len(payload) & 0xFFFFFFFF
        crc_matches = actual_crc == stored_crc
        if actual_size != stored_size and not (allow_isize_mismatch and crc_matches):
            trailing = data[trailer_start + 8:trailer_start + 24]
            raise ValueError(
                f"Gzip member {member_count} ISIZE mismatch at trailer offset {trailer_start}: "
                f"stored={stored_size}, decoded={actual_size}, crc_matches={crc_matches}, "
                f"unused={len(decoder.unused_data)} bytes, trailer={data[trailer_start:trailer_start + 8].hex()}, "
                f"after_trailer={trailing.hex()}."
            )
        all_crcs_valid = all_crcs_valid and crc_matches

        total_size += len(payload)
        if total_size > _MAX_OUTPUT_BYTES:
            raise ValueError("Recovered gzip payload exceeds the size limit.")
        payloads.append(payload)
        offset = trailer_start + 8

    if member_count == 0:
        raise ValueError("Gzip stream contains no members.")
    return b"".join(payloads), all_crcs_valid
