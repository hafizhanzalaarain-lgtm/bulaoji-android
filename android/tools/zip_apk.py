"""Packs a folder into an APK: resources.arsc, raw sounds and PNGs stored (uncompressed, 4-byte aligned), the rest deflated."""
import os, sys, zipfile
src, dst = sys.argv[1], sys.argv[2]
STORE = ('.png', '.wav', '.arsc', '.ogg', '.mp3', '.jpg')
order = ['AndroidManifest.xml']
for root, _, files in os.walk(src):
    for f in sorted(files):
        rel = os.path.relpath(os.path.join(root, f), src).replace(os.sep, '/')
        if rel not in order:
            order.append(rel)
with open(dst, 'wb') as fh:
    z = zipfile.ZipFile(fh, 'w')
    for rel in order:
        data = open(os.path.join(src, rel), 'rb').read()
        info = zipfile.ZipInfo(rel, date_time=(1981, 1, 1, 0, 0, 0))
        if rel.endswith(STORE):
            info.compress_type = zipfile.ZIP_STORED
            # pad the local header's extra field so the data starts on a 4-byte boundary
            hdr = 30 + len(rel.encode())
            pad = (4 - (fh.tell() + hdr) % 4) % 4
            info.extra = b'\0' * pad
        else:
            info.compress_type = zipfile.ZIP_DEFLATED
        z.writestr(info, data)
    z.close()
