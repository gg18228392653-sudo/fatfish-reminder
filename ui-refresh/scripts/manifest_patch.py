from __future__ import annotations

import struct


NO_INDEX = 0xFFFFFFFF
ANDROID_URI = "http://schemas.android.com/apk/res/android"
START_ELEMENT = 0x0102
END_ELEMENT = 0x0103
RESOURCE_MAP = 0x0180
ANDROID_ATTR_IDS = {
    "name": 0x01010003,
    "permission": 0x01010006,
    "exported": 0x01010010,
    "authorities": 0x01010018,
    "grantUriPermissions": 0x0101001B,
    "versionCode": 0x0101021B,
    "versionName": 0x0101021C,
}


def u16(data: bytes, offset: int) -> int:
    return struct.unpack_from("<H", data, offset)[0]


def u32(data: bytes, offset: int) -> int:
    return struct.unpack_from("<I", data, offset)[0]


def read_length(data: bytes, offset: int, utf8: bool) -> tuple[int, int]:
    if utf8:
        first = data[offset]
        if first & 0x80:
            return ((first & 0x7F) << 8) | data[offset + 1], offset + 2
        return first, offset + 1
    first = u16(data, offset)
    if first & 0x8000:
        return ((first & 0x7FFF) << 16) | u16(data, offset + 2), offset + 4
    return first, offset + 2


def encode_length(value: int, utf8: bool) -> bytes:
    if utf8:
        if value < 0x80:
            return bytes((value,))
        if value <= 0x7FFF:
            return bytes(((value >> 8) | 0x80, value & 0xFF))
        raise ValueError("UTF-8 string-pool length exceeds 32767")
    if value < 0x8000:
        return struct.pack("<H", value)
    if value <= 0x7FFFFFFF:
        return struct.pack("<HH", (value >> 16) | 0x8000, value & 0xFFFF)
    raise ValueError("UTF-16 string-pool length exceeds 2147483647")


class StringPool:
    def __init__(self, chunk: bytes):
        self.chunk = chunk
        self.header_size = u16(chunk, 2)
        self.count = u32(chunk, 8)
        self.style_count = u32(chunk, 12)
        self.flags = u32(chunk, 16)
        self.strings_start = u32(chunk, 20)
        self.styles_start = u32(chunk, 24)
        self.utf8 = bool(self.flags & 0x100)
        self.offsets = [u32(chunk, self.header_size + i * 4) for i in range(self.count)]
        self.strings: list[str] = []
        for relative in self.offsets:
            cursor = self.strings_start + relative
            length, cursor = read_length(chunk, cursor, self.utf8)
            if self.utf8:
                length, cursor = read_length(chunk, cursor, True)
                self.strings.append(chunk[cursor:cursor + length].decode("utf-8"))
            else:
                self.strings.append(chunk[cursor:cursor + length * 2].decode("utf-16le"))

    def index(self, value: str) -> int:
        try:
            return self.strings.index(value)
        except ValueError:
            self.strings.append(value)
            return len(self.strings) - 1

    def build(self) -> bytes:
        if len(self.strings) == self.count:
            return self.chunk
        string_end = self.styles_start or len(self.chunk)
        body = bytearray(self.chunk[self.strings_start:string_end])
        offsets = list(self.offsets)
        for value in self.strings[self.count:]:
            offsets.append(len(body))
            utf16_length = len(value.encode("utf-16le")) // 2
            if self.utf8:
                encoded = value.encode("utf-8")
                body.extend(encode_length(utf16_length, True))
                body.extend(encode_length(len(encoded), True))
                body.extend(encoded + b"\0")
            else:
                body.extend(encode_length(utf16_length, False))
                body.extend(value.encode("utf-16le") + b"\0\0")
        body.extend(b"\0" * (-len(body) % 4))
        style_offsets_start = self.header_size + self.count * 4
        style_offsets = self.chunk[style_offsets_start:style_offsets_start + self.style_count * 4]
        style_data = self.chunk[self.styles_start:] if self.styles_start else b""
        strings_start = self.header_size + len(offsets) * 4 + len(style_offsets)
        styles_start = strings_start + len(body) if self.styles_start else 0
        header = bytearray(self.chunk[:self.header_size])
        size = strings_start + len(body) + len(style_data)
        struct.pack_into("<I", header, 4, size)
        struct.pack_into("<I", header, 8, len(offsets))
        struct.pack_into("<I", header, 16, self.flags & ~1)
        struct.pack_into("<II", header, 20, strings_start, styles_start)
        return bytes(header) + struct.pack("<%dI" % len(offsets), *offsets) + style_offsets + body + style_data


def chunks(data: bytes) -> list[bytes]:
    if len(data) < 8 or u16(data, 0) != 3 or u32(data, 4) != len(data):
        raise ValueError("invalid binary XML header")
    result: list[bytes] = []
    offset = u16(data, 2)
    while offset < len(data):
        if offset + 8 > len(data):
            raise ValueError("truncated binary XML chunk header")
        size = u32(data, offset + 4)
        if size < u16(data, offset + 2) or size < 8 or offset + size > len(data):
            raise ValueError("invalid binary XML chunk size")
        result.append(data[offset:offset + size])
        offset += size
    return result


def attribute_positions(chunk: bytes) -> list[int]:
    start = 16 + u16(chunk, 24)
    stride = u16(chunk, 26)
    count = u16(chunk, 28)
    if stride < 20 or start + stride * count > len(chunk):
        raise ValueError("invalid binary XML attributes")
    return [start + stride * i for i in range(count)]


def string_attribute(chunk: bytes, pool: StringPool, name: str) -> str | None:
    for offset in attribute_positions(chunk):
        if pool.strings[u32(chunk, offset + 4)] == name and chunk[offset + 15] == 3:
            return pool.strings[u32(chunk, offset + 16)]
    return None


def start_element(pool: StringPool, resource_ids: list[int], name: str, attrs: dict[str, str | bool]) -> bytes:
    namespace = pool.index(ANDROID_URI)
    records: list[tuple[int, bytes]] = []
    for key, value in attrs.items():
        key_index = pool.index(key)
        if isinstance(value, bool):
            raw, data_type, data_value = NO_INDEX, 0x12, 0xFFFFFFFF if value else 0
        else:
            raw = data_value = pool.index(value)
            data_type = 3
        record = struct.pack("<IIIHBBI", namespace, key_index, raw, 8, 0, data_type, data_value)
        records.append((resource_ids[key_index], record))
    records.sort(key=lambda record: record[0])
    size = 36 + len(records) * 20
    header = struct.pack("<HHIIIIIHHHHHH", START_ELEMENT, 16, size, 0, NO_INDEX, NO_INDEX,
                         pool.index(name), 20, 20, len(records), 0, 0, 0)
    return header + b"".join(record for _, record in records)


def end_element(pool: StringPool, name: str) -> bytes:
    return struct.pack("<HHIIIII", END_ELEMENT, 16, 24, 0, NO_INDEX, NO_INDEX, pool.index(name))


def patch_manifest(data: bytes, version_name: str, version_code: int) -> bytes:
    if not version_name or not 1 <= version_code <= 2100000000:
        raise ValueError("versionName must be nonempty and versionCode must be in 1..2100000000")
    items = chunks(data)
    pool_index = next(i for i, chunk in enumerate(items) if u16(chunk, 0) == 1)
    map_index = next(i for i, chunk in enumerate(items) if u16(chunk, 0) == RESOURCE_MAP)
    pool = StringPool(items[pool_index])
    map_chunk = items[map_index]
    resource_ids = list(struct.unpack_from("<%dI" % ((len(map_chunk) - u16(map_chunk, 2)) // 4), map_chunk, u16(map_chunk, 2)))
    for key, resource_id in ANDROID_ATTR_IDS.items():
        key_index = pool.index(key)
        if len(resource_ids) <= key_index:
            resource_ids.extend([0] * (key_index + 1 - len(resource_ids)))
        if resource_ids[key_index] not in (0, resource_id):
            raise ValueError("conflicting Android attribute resource ID for " + key)
        resource_ids[key_index] = resource_id

    additions = [
        ("uses-permission", "android.permission.REQUEST_INSTALL_PACKAGES", {
            "name": "android.permission.REQUEST_INSTALL_PACKAGES",
        }),
        ("provider", "com.dayu.xueyetixing.AppUpdater$FileProvider", {
            "name": "com.dayu.xueyetixing.AppUpdater$FileProvider",
            "authorities": "com.dayu.xueyetixing.updates",
            "exported": False,
            "grantUriPermissions": True,
        }),
        ("service", "com.dayu.xueyetixing.AppUpdater$CheckJob", {
            "name": "com.dayu.xueyetixing.AppUpdater$CheckJob",
            "permission": "android.permission.BIND_JOB_SERVICE",
            "exported": False,
        }),
    ]
    version_index = pool.index(version_name)
    manifest_index = None
    application_start = None
    application_end = None
    existing: dict[tuple[str, str], int] = {}
    stack: list[str] = []
    for i, chunk in enumerate(items):
        kind = u16(chunk, 0)
        if kind == START_ELEMENT:
            name = pool.strings[u32(chunk, 20)]
            if name == "manifest" and not stack:
                manifest_index = i
            if name == "application" and stack == ["manifest"]:
                application_start = i
            component_name = string_attribute(chunk, pool, "name")
            if component_name:
                existing[(name, component_name)] = i
            stack.append(name)
        elif kind == END_ELEMENT:
            name = pool.strings[u32(chunk, 20)]
            if not stack or stack.pop() != name:
                raise ValueError("unbalanced binary XML elements")
            if name == "application" and stack == ["manifest"]:
                application_end = i
    if stack or manifest_index is None or application_start is None or application_end is None:
        raise ValueError("manifest/application elements are missing or unbalanced")

    manifest = bytearray(items[manifest_index])
    updated: set[str] = set()
    for offset in attribute_positions(manifest):
        key = pool.strings[u32(manifest, offset + 4)]
        if key == "versionName":
            struct.pack_into("<IHBBI", manifest, offset + 8, version_index, 8, 0, 3, version_index)
            updated.add(key)
        elif key == "versionCode":
            struct.pack_into("<IHBBI", manifest, offset + 8, NO_INDEX, 8, 0, 0x10, version_code)
            updated.add(key)
    if updated != {"versionName", "versionCode"}:
        raise ValueError("manifest version attributes are missing")
    items[manifest_index] = bytes(manifest)

    before_application = b""
    inside_application = b""
    for tag, identity, attrs in additions:
        start = start_element(pool, resource_ids, tag, attrs)
        existing_index = existing.get((tag, identity))
        if existing_index is not None:
            items[existing_index] = start
        elif tag == "uses-permission":
            before_application += start + end_element(pool, tag)
        else:
            inside_application += start + end_element(pool, tag)
    items[pool_index] = pool.build()
    items[map_index] = struct.pack("<HHI", RESOURCE_MAP, 8, 8 + len(resource_ids) * 4) + struct.pack("<%dI" % len(resource_ids), *resource_ids)
    result = bytearray(data[:u16(data, 2)])
    for i, chunk in enumerate(items):
        if i == application_start:
            result.extend(before_application)
        if i == application_end:
            result.extend(inside_application)
        result.extend(chunk)
    struct.pack_into("<I", result, 4, len(result))
    return bytes(result)
