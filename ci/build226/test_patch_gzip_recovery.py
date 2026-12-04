#!/usr/bin/env python3
"""Behavioral tests for safe RFC 1952 gzip member and trailer recovery."""
import gzip
import io
import struct
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from patch_gzip_recovery import decode_gzip_payload


class PatchGzipRecoveryTest(unittest.TestCase):
    def test_valid_gzip_returns_payload_and_valid_crc(self):
        payload = b"diff --git a/file b/file\n+expected patch\n"
        decoded, crc_valid = decode_gzip_payload(gzip.compress(payload, mtime=0))
        self.assertEqual(payload, decoded)
        self.assertTrue(crc_valid)

    def test_crc_trailer_damage_recovers_only_after_deflate_and_size_validation(self):
        payload = b"diff --git a/file b/file\n+expected patch\n"
        encoded = bytearray(gzip.compress(payload, mtime=0))
        encoded[-8] ^= 0x5A
        decoded, crc_valid = decode_gzip_payload(bytes(encoded))
        self.assertEqual(payload, decoded)
        self.assertFalse(crc_valid)

    def test_gzip_filename_header_is_supported(self):
        payload = b"diff --git a/file b/file\n+named patch\n"
        buffer = io.BytesIO()
        with gzip.GzipFile(filename="build226.patch", mode="wb", fileobj=buffer, mtime=0) as stream:
            stream.write(payload)
        decoded, crc_valid = decode_gzip_payload(buffer.getvalue())
        self.assertEqual(payload, decoded)
        self.assertTrue(crc_valid)

    def test_concatenated_gzip_members_are_decoded_in_order(self):
        first = b"diff --git a/one b/one\n"
        second = b"diff --git a/two b/two\n"
        decoded, crc_valid = decode_gzip_payload(
            gzip.compress(first, mtime=0) + gzip.compress(second, mtime=0)
        )
        self.assertEqual(first + second, decoded)
        self.assertTrue(crc_valid)

    def test_crc_mismatch_in_later_member_is_reported_without_losing_payload(self):
        first = b"diff --git a/one b/one\n"
        second = b"diff --git a/two b/two\n"
        damaged = bytearray(gzip.compress(second, mtime=0))
        damaged[-8] ^= 0x01
        decoded, crc_valid = decode_gzip_payload(gzip.compress(first, mtime=0) + bytes(damaged))
        self.assertEqual(first + second, decoded)
        self.assertFalse(crc_valid)

    def test_non_gzip_trailing_bytes_are_rejected(self):
        with self.assertRaises(ValueError):
            decode_gzip_payload(gzip.compress(b"patch", mtime=0) + b"not-a-member")

    def test_truncated_deflate_stream_is_rejected(self):
        encoded = gzip.compress(b"valid patch", mtime=0)
        with self.assertRaises(ValueError):
            decode_gzip_payload(encoded[:-12])

    def test_wrong_uncompressed_size_is_rejected(self):
        encoded = bytearray(gzip.compress(b"valid patch", mtime=0))
        encoded[-4:] = struct.pack("<I", 999)
        with self.assertRaises(ValueError):
            decode_gzip_payload(bytes(encoded))


    def test_wrong_uncompressed_size_recovers_only_when_explicitly_enabled_and_crc_is_valid(self):
        payload = b"diff --git a/file b/file\\n+verified patch\\n"
        encoded = bytearray(gzip.compress(payload, mtime=0))
        encoded[-4:] = struct.pack("<I", 999)
        with self.assertRaises(ValueError):
            decode_gzip_payload(bytes(encoded))
        decoded, crc_valid = decode_gzip_payload(bytes(encoded), allow_isize_mismatch=True)
        self.assertEqual(payload, decoded)
        self.assertTrue(crc_valid)

    def test_wrong_uncompressed_size_with_bad_crc_is_never_recovered(self):
        payload = b"diff --git a/file b/file\\n+untrusted patch\\n"
        encoded = bytearray(gzip.compress(payload, mtime=0))
        encoded[-8] ^= 0x01
        encoded[-4:] = struct.pack("<I", 999)
        with self.assertRaises(ValueError):
            decode_gzip_payload(bytes(encoded), allow_isize_mismatch=True)

    def test_non_gzip_input_is_rejected(self):
        with self.assertRaises(ValueError):
            decode_gzip_payload(b"not a gzip stream")


if __name__ == "__main__":
    unittest.main(verbosity=2)
