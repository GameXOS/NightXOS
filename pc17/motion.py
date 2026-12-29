from PIL import Image, ImageDraw, ImageFont
from math import sin,cos,pi
from zipfile import ZipFile
from io import BytesIO

font=ImageFont.truetype("DejaVuSans-Bold.ttf",57)
frames=[]
with ZipFile("bootanimation.zip","w") as z:
    z.writestr("desc.txt","720 720 30\nc 1 0 part0\np 0 0 part1\n")
    for i in range(108):
        t=min(i/45,1)
        ease=1-(1-t)**3
        phase=2*pi*(i-48)/60
        im=Image.new("RGB",(720,720))
        d=ImageDraw.Draw(im)
        for j in range(2):
            x=360+(j*2-1)*(1-ease)*140
            angle=(1-ease)*pi+(-1 if j else 1)*.72
            dx,dy=sin(angle)*68,cos(angle)*68
            color=[(114,225,255),(154,132,255)][j]
            d.line((x-dx,304-dy,x+dx,304+dy),color,20)
        for j in range(12):
            a=phase-j*.048
            x,y=360+112*cos(a),304+112*sin(a)
            r=(12-j)*.45
            d.ellipse((x-r,y-r,x+r,y+r),fill=(100,220,255))
        v=int(255*max(0,min(1,(i-12)/24)))
        d.text((360,482),"NIGHTXOS",font=font,anchor="mm",fill=(v,v,v))
        buf=BytesIO()
        im.save(buf,"PNG")
        z.writestr(f"part{int(i>=48)}/{i:04}.png",buf.getvalue())
        if i%2==0: frames.append(im.resize((360,360)))
frames[0].save("preview.gif",save_all=True,append_images=frames[1:],duration=67,loop=0)
