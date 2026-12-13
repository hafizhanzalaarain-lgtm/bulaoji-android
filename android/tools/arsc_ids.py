import struct, sys
def strpool(d, off):
    typ, hsz, size, count, scount, flags, sstart, ssstart = struct.unpack_from('<HHIIIIII', d, off)
    utf8 = flags & 0x100
    offs = struct.unpack_from('<%dI' % count, d, off + hsz)
    out = []
    for o in offs:
        p = off + sstart + o
        if utf8:
            n = d[p]; p += 2 if n & 0x80 else 1
            n = d[p]; 
            if n & 0x80: n = ((n & 0x7f) << 8) | d[p+1]; p += 2
            else: p += 1
            out.append(d[p:p+n].decode('utf8'))
        else:
            n = struct.unpack_from('<H', d, p)[0]; p += 2
            out.append(d[p:p+n*2].decode('utf16'))
    return out, size
d = open(sys.argv[1], 'rb').read()
typ, hsz, size, npk = struct.unpack_from('<HHII', d, 0)
off = hsz
_, gsize = strpool(d, off); off += gsize
ids = {}
while off < len(d):
    ctype, chsz, csize = struct.unpack_from('<HHI', d, off)
    if ctype == 0x200:
        pid = struct.unpack_from('<I', d, off + 8)[0]
        typeStrOff, lastPub, keyStrOff = struct.unpack_from('<III', d, off + 8 + 4 + 256)
        types, _ = strpool(d, off + typeStrOff)
        keys, _ = strpool(d, off + keyStrOff)
        p = off + chsz
        while p < off + csize:
            t, th, ts = struct.unpack_from('<HHI', d, p)
            if t == 0x201:
                tid, _, _, cnt, start = struct.unpack_from('<BBHII', d, p + 8)
                eo = struct.unpack_from('<%dI' % cnt, d, p + th)
                for i, e in enumerate(eo):
                    if e == 0xFFFFFFFF: continue
                    esz, eflags, key = struct.unpack_from('<HHI', d, p + start + e)
                    ids[(types[tid-1], keys[key])] = (pid << 24) | (tid << 16) | i
            p += ts
    off += csize
for (t, k), v in sorted(ids.items()):
    print(t, k, hex(v))
