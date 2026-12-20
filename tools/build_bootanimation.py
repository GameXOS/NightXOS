"""Generate an original Android bootanimation ZIP; never installs it."""
import math
import struct
import zlib
import zipfile
import argparse
from pathlib import Path

W, H, FPS = 360, 800, 24
# Original geometric crescent and pixel wordmark.
GLYPHS = {
    "N": ["10001","11001","10101","10011","10001"],
    "I": ["111","010","010","010","111"],
    "G": ["11111","10000","10111","10001","11111"],
    "H": ["10001","10001","11111","10001","10001"],
    "T": ["11111","00100","00100","00100","00100"],
    "X": ["10001","01010","00100","01010","10001"],
    "O": ["11111","10001","10001","10001","11111"],
    "S": ["11111","10000","11111","00001","11111"],
}

def chunk(kind, data):
    return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

def frame(t, fade):
    pixels = bytearray(bytes((8, 12, 26)) * (W * H))
    def put(x, y, rgb):
        i = (y * W + x) * 3
        pixels[i:i+3] = bytes(rgb)
    def tint(rgb, alpha):
        return tuple(round(a + (b-a)*alpha) for a,b in zip((8,12,26),rgb))
    for y in range(250, 430):
        for x in range(90, 270):
            dx, dy = x-180, y-340
            d = math.hypot(dx,dy)
            cut = math.hypot(dx-29,dy+17)
            a = max(0,min(1,65-d,cut-53))*fade
            if a:
                put(x,y,tint((105,181,255),a))
            elif abs(d-79)<1.4:
                angle = math.atan2(dy,dx)-t*2*math.pi
                glow = (0.5+0.5*math.cos(angle))**5
                put(x,y,tint((154,117,255),fade*(0.15+0.85*glow)))
    word = "NIGHTXOS"
    scale = 5
    width = (sum(len(GLYPHS[c][0])+1 for c in word)-1)*scale
    left = (W-width)//2
    for c in word:
        for row,line in enumerate(GLYPHS[c]):
            for col,bit in enumerate(line):
                if bit == "1":
                    for yy in range(5):
                        for xx in range(5):
                            put(left+col*scale+xx,470+row*scale+yy,tint((230,240,255),fade))
        left += (len(GLYPHS[c][0])+1)*scale
    raw = b"".join(b"\0"+pixels[y*W*3:(y+1)*W*3] for y in range(H))
    return b"\x89PNG\r\n\x1a\n"+chunk(b"IHDR",struct.pack(">IIBBBBB",W,H,8,2,0,0,0))+chunk(b"IDAT",zlib.compress(raw,9))+chunk(b"IEND",b"")

def build(path):
    path.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(path,"w",compression=zipfile.ZIP_STORED) as z:
        def write(name,data):
            z.writestr(zipfile.ZipInfo(name),data)
        write("desc.txt",f"{W} {H} {FPS}\np 1 0 part0\np 0 0 part1\n")
        for part,count in (("part0",24),("part1",48)):
            for i in range(count):
                write(f"{part}/{i:04}.png",frame(i/48, min(1,i/18) if part=="part0" else 1))

def validate(path):
    with zipfile.ZipFile(path) as z:
        expected = ["desc.txt"]+[f"{p}/{i:04}.png" for p,n in (("part0",24),("part1",48)) for i in range(n)]
        if z.namelist()!=expected or z.testzip() is not None:
            raise ValueError("Invalid ZIP entries or CRC")
        if z.read("desc.txt")!=f"{W} {H} {FPS}\np 1 0 part0\np 0 0 part1\n".encode():
            raise ValueError("Invalid animation descriptor")
        for info in z.infolist():
            if info.compress_type!=zipfile.ZIP_STORED:
                raise ValueError("Android boot animation requires stored entries")
            if info.filename.endswith(".png"):
                data=z.read(info)
                if data[:8]!=b"\x89PNG\r\n\x1a\n" or struct.unpack(">II",data[16:24])!=(W,H):
                    raise ValueError("Invalid PNG dimensions")
                pos=8
                raw=b""
                while pos<len(data):
                    n=struct.unpack(">I",data[pos:pos+4])[0]
                    kind=data[pos+4:pos+8]
                    payload=data[pos+8:pos+8+n]
                    if zlib.crc32(kind+payload)!=struct.unpack(">I",data[pos+8+n:pos+12+n])[0]:
                        raise ValueError("Invalid PNG CRC")
                    if kind==b"IDAT":
                        raw+=payload
                    pos+=12+n
                if len(zlib.decompress(raw))!=H*(W*3+1):
                    raise ValueError("Invalid PNG scanlines")

if __name__=="__main__":
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output",type=Path)
    args=parser.parse_args()
    build(args.output)
    validate(args.output)
    print("Validated:",args.output)
