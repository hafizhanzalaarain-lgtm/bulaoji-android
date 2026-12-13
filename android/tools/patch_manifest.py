import struct, sys
src, dst, vcode, vname_old, vname_new = sys.argv[1], sys.argv[2], int(sys.argv[3]), sys.argv[4], sys.argv[5]
d = bytearray(open(src, 'rb').read())
assert len(vname_old) == len(vname_new)
# string pool at offset 8
off = 8
typ, hsz, size, count, scount, flags, sstart, ssstart = struct.unpack_from('<HHIIIIII', d, off)
utf8 = flags & 0x100
offs = struct.unpack_from('<%dI' % count, d, off + hsz)
strs = []
for o in offs:
    p = off + sstart + o
    if utf8:
        n = d[p]; p += 2 if n & 0x80 else 1
        n = d[p]; p += 1
        strs.append((d[p:p+n].decode('utf8'), p, n, 1))
    else:
        n = struct.unpack_from('<H', d, p)[0]; p += 2
        strs.append((bytes(d[p:p+n*2]).decode('utf16'), p, n, 2))
name_idx = {s[0]: i for i, s in enumerate(strs)}
hits = [s for s in strs if s[0] == vname_old]
assert len(hits) == 1, hits
_, p, n, w = hits[0]
d[p:p+n*w] = vname_new.encode('utf8' if w == 1 else 'utf-16-le')
vc = name_idx['versionCode']
# walk chunks for START_ELEMENT
p = off + size
done = False
while p < len(d):
    t, th, ts = struct.unpack_from('<HHI', d, p)
    if t == 0x102:
        attrStart, attrSize, attrCount = struct.unpack_from('<HHH', d, p + 16 + 8)
        base = p + 16 + attrStart
        for i in range(attrCount):
            a = base + i * attrSize
            ns, name, raw, vsize, res0, dtype, data = struct.unpack_from('<IIIHBBI', d, a)
            if name == vc:
                print('versionCode', data, '->', vcode)
                struct.pack_into('<I', d, a + 16, vcode)
                done = True
        if done: break
    p += ts
assert done
open(dst, 'wb').write(d)
print('versionName', vname_old, '->', vname_new)
