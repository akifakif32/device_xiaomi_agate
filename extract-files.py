#!/usr/bin/env -S PYTHONPATH=../../../tools/extract-utils python3
#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

from extract_utils.fixups_blob import (
    blob_fixup,
    blob_fixups_user_type,
)
from extract_utils.fixups_lib import (
    lib_fixups,
    lib_fixups_user_type,
)
from extract_utils.main import (
    ExtractUtils,
    ExtractUtilsModule,
)

namespace_imports = [
    'device/xiaomi/mt6893-common',
    'hardware/mediatek',
    'hardware/mediatek/libaedv',
    'hardware/xiaomi',
    'vendor/xiaomi/mt6893-common',
]

lib_fixups: lib_fixups_user_type = {
    **lib_fixups,
}

# The video row of pqparam_table has display scale colour indexes, which overflow
# the video colour tables once the AI scene selector is off and turn video black.
# Use the row the selector picks by default and ship a copy per sharpness row.
CUST_COLOR_VIDEO_ROW = (
    rb'(<pqparam_table>\r\n        <Index_0>[\s\S]*?</Index_0>\r\n        <Index_1>)'
    rb'[\s\S]*?(\r\n        </Index_1>)'
)


def cust_color_video_row(sharpness: int) -> bytes:
    fields = (
        ('u4SHPGain', str(sharpness)),
        ('u4SatGain', '0'),
        ('u4PartialY', '0'),
        ('u4HueAdj', '0 0 0 0'),
        ('u4SatAdj', '0 0 0 0'),
        ('u4Contrast', '0'),
        ('u4Brightness', '0'),
        ('u4Ccorr', '0'),
        ('u4ColorLUT', '0'),
    )
    row = ''.join(f'\r\n            <{key}>{value}</{key}>' for key, value in fields)
    return rb'\1' + row.encode() + rb'\2'


blob_fixups: blob_fixups_user_type = {
    'vendor/etc/cust_color.xml': blob_fixup()
        .binary_regex_replace(CUST_COLOR_VIDEO_ROW, cust_color_video_row(8)),
    **{
        f'vendor/etc/cust_color_shp{row}.xml': blob_fixup()
            .binary_regex_replace(CUST_COLOR_VIDEO_ROW, cust_color_video_row(row))
        for row in (1, 2, 3, 4, 5, 16)
    },
    # The thermal profiles limit HBM at 40 C through a device this list lacks
    'vendor/etc/thermald-devices.conf': blob_fixup()
        .regex_replace(r'\Z', """
#hbm
[
name:thermal_hbm_disabled
path:/sys/devices/platform/soc/1400e000.dsi/1400e000.dsi.0/thermal_hbm_disabled
def_target:0
select_higher:1
]
"""),
    'vendor/lib/hw/audio.primary.mt6893.so': blob_fixup()
        .replace_needed('libalsautils.so', 'libalsautils-v30.so')
        .replace_needed('libtinyxml2.so', 'libtinyxml2-v34.so')
        .add_needed('libstagefright_foundation-v33.so'),
    ('vendor/lib64/hw/android.hardware.camera.provider@2.6-impl-mediatek.so', 'vendor/lib64/libmtkcam_stdutils.so'): blob_fixup()
        .replace_needed('libutils.so', 'libutils-v32.so'),
    ('vendor/lib64/libSQLiteModule_VER_ALL.so', 'vendor/lib64/lib3a.flash.so', 'vendor/lib64/lib3a.ae.stat.so', 'vendor/lib64/lib3a.sensors.color.so', 'vendor/lib64/lib3a.sensors.flicker.so', 'vendor/lib64/libaaa_ltm.so'): blob_fixup()
        .add_needed('liblog.so'),
    # Camera HAL blobs must use the legacy libui, the A17 GraphicBuffer breaks video mode
    ('vendor/lib64/libcam.hal3a.v3.platform.so', 'vendor/lib64/libcam.hal3a.v3.so', 'vendor/lib64/libcam.halisp.common.so', 'vendor/lib64/libcam.halisp.so', 'vendor/lib64/libcam.isptuning.so', 'vendor/lib64/libeffecthal.base.so', 'vendor/lib64/libmtkcam_3rdparty.customer.so', 'vendor/lib64/libmtkcam_grallocutils.so'): blob_fixup()
        .replace_needed('libui.so', 'libui-v34.so'),
    # JpegNode has the HEIF output of the 4.14 encoder built in: a 79 byte header
    # and the tile table in the last 4096 bytes. The lyriq encoder writes a 78 byte
    # header and an 8 byte trailer behind the table.
    'vendor/lib64/libmtkcam_hwnode.so': blob_fixup()
        .binary_regex_replace(b'\xe2\x03\x18\xaa\xe3\x09\x80\x52', b'\xe2\x03\x18\xaa\xc3\x09\x80\x52')
        .binary_regex_replace(b'\x02\\?\x01\x91\x03\x05\x40\xd1', b'\x02\x3b\x01\x91\x03\x05\x40\xd1')
        .binary_regex_replace(b'\xff\x03\x11\xd1\xf3\x03\x03\xaa\xf7\x03\x02\xaa\xf4\x03\x00\xaa',
                              b'\xff\x03\x11\xd1\x73\x20\x00\xd1\xf7\x03\x02\xaa\xf4\x03\x00\xaa'),
    'vendor/bin/hw/camerahalserver': blob_fixup()
        .binary_regex_replace(b'/system/lib64', b'/vendor/lib64'),
    # A17'de android_ver=17 oldugu icin libsdk_sr yanlis OpenCL binary secip CL_INVALID_BINARY ile cokuyor:
    # surum okuyan 'bl atoi' -> 'mov w0, #12' (stok A12 davranisi).
    'vendor/lib64/libsdk_sr.so': blob_fixup()
        .sig_replace('E2 28 FF 97 60 22 00 B9', '80 01 80 52 60 22 00 B9'),
}  # fmt: skip

module = ExtractUtilsModule(
    'agate',
    'xiaomi',
    blob_fixups=blob_fixups,
    lib_fixups=lib_fixups,
    namespace_imports=namespace_imports,
    add_firmware_proprietary_file=True,
)

if __name__ == '__main__':
    utils = ExtractUtils.device_with_common(module, 'mt6893-common', module.vendor)
    utils.run()
