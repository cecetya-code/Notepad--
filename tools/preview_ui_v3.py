#!/usr/bin/env python3
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import math, os

S=2; W,H=540,960
OUT=os.path.expanduser("~/workspace/coconpad/out")
os.makedirs(OUT,exist_ok=True)

# palette
BG=(9,15,28); SURF=(17,26,46); SURF2=(22,34,58); EDITOR=(11,19,36)
BORDER=(35,50,80); TEXT=(232,238,248); MUTED=(139,155,180); FAINT=(95,112,140)
GREEN=(61,220,132); GREEN_D=(22,163,96); AMBER=(255,184,77)
KW=(96,165,250); STR=(255,171,145); COM=(122,199,122); NUM=(196,181,253); TYPE=(94,234,212); PLAIN=(226,232,240)

F=lambda p,s: ImageFont.truetype(p,s*S)
INTER=os.path.expanduser("~/workspace/poweramp-car-skin/manual/res/font/inter_bold.ttf")
NUNITO=os.path.expanduser("~/workspace/poweramp-car-skin/manual/res/font/nunito_extrabold.ttf")
MONO="/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"
MONOB="/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf"
SANS="/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
SANSB="/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"

def canvas():
    im=Image.new("RGB",(W*S,H*S),BG); return im,ImageDraw.Draw(im,"RGBA")
def rr(d,box,r,fill=None,outline=None,width=1):
    d.rounded_rectangle([c*S for c in box],radius=r*S,fill=fill,outline=outline,width=max(1,int(width*S)))
def line(d,pts,fill,width=2):
    d.line([(x*S,y*S) for x,y in pts],fill=fill,width=max(1,int(width*S)),joint="curve")
def ell(d,box,fill=None,outline=None,width=2):
    d.ellipse([c*S for c in box],fill=fill,outline=outline,width=max(1,int(width*S)))
def txt(d,xy,s,font,fill=TEXT,anchor="la"):
    d.text((xy[0]*S,xy[1]*S),s,font=font,fill=fill,anchor=anchor)
def tw(d,s,font): return d.textlength(s,font=font)/S
def shadow(im,box,r=16,blur=10,alpha=110,dy=4):
    sh=Image.new("RGBA",im.size,(0,0,0,0)); sd=ImageDraw.Draw(sh)
    sd.rounded_rectangle([(box[0])*S,(box[1]+dy)*S,box[2]*S,(box[3]+dy)*S],radius=r*S,fill=(0,0,0,alpha))
    im.paste(Image.alpha_composite(im.convert("RGBA"),sh.filter(ImageFilter.GaussianBlur(blur*S//2))).convert("RGB"),(0,0))
    return ImageDraw.Draw(im,"RGBA")

# ---------- icons (cx,cy center, size ~22) ----------
def icon(d,name,cx,cy,c=TEXT,sz=11):
    w=2
    if name=="new":  # file + plus
        rr(d,(cx-8,cy-11,cx+8,cy+11),3,outline=c,width=w); line(d,[(cx,cy-5),(cx,cy+5)],c,w); line(d,[(cx-5,cy),(cx+5,cy)],c,w)
    elif name=="open": # folder
        d.polygon([( (cx-11)*S,(cy-6)*S),((cx-4)*S,(cy-6)*S),((cx-1)*S,(cy-2)*S),((cx+11)*S,(cy-2)*S),((cx+11)*S,(cy+9)*S),((cx-11)*S,(cy+9)*S)],outline=c,width=w*S)
    elif name=="save": # floppy
        rr(d,(cx-10,cy-10,cx+10,cy+10),3,outline=c,width=w); rr(d,(cx-5,cy-10,cx+5,cy-2),1,fill=c); rr(d,(cx-6,cy+2,cx+6,cy+10),1,outline=c,width=w)
    elif name=="saveas":
        rr(d,(cx-11,cy-9,cx+6,cy+11),3,outline=c,width=w); line(d,[(cx+2,cy-8),(cx+11,cy-8),(cx+11,cy+1)],c,w); line(d,[(cx+11,cy-8),(cx+4,cy-1)],c,w)
    elif name=="search":
        ell(d,(cx-9,cy-9,cx+4,cy+4),outline=c,width=w); line(d,[(cx+3,cy+3),(cx+10,cy+10)],c,2.6)
    elif name in ("undo","redo"):
        sgn=-1 if name=="undo" else 1
        # arc opening toward arrow side, arrowhead at top
        if sgn<0:
            d.arc([(cx-8)*S,(cy-7)*S,(cx+10)*S,(cy+11)*S],start=150,end=350,fill=c,width=w*S)
            line(d,[(cx-9,cy-3),(cx-9,cy-10)],c,w); line(d,[(cx-9,cy-10),(cx-2,cy-9)],c,w)
        else:
            d.arc([(cx-10)*S,(cy-7)*S,(cx+8)*S,(cy+11)*S],start=190,end=30,fill=c,width=w*S)
            line(d,[(cx+9,cy-3),(cx+9,cy-10)],c,w); line(d,[(cx+9,cy-10),(cx+2,cy-9)],c,w)
    elif name=="dots":
        for dy in (-7,0,7): ell(d,(cx-2,cy+dy-2,cx+2,cy+dy+2),fill=c)
    elif name=="clock":
        ell(d,(cx-10,cy-10,cx+10,cy+10),outline=c,width=w); line(d,[(cx,cy),(cx,cy-6)],c,w); line(d,[(cx,cy),(cx+5,cy+2)],c,w)
    elif name=="replace":
        line(d,[(cx-10,cy-4),(cx+7,cy-4)],c,w); line(d,[(cx+3,cy-8),(cx+8,cy-4),(cx+3,cy)],c,w)
        line(d,[(cx+10,cy+5),(cx-7,cy+5)],c,w); line(d,[(cx-3,cy+1),(cx-8,cy+5),(cx-3,cy+9)],c,w)
    elif name=="goto":
        for i,dy in enumerate((-8,0,8)):
            ell(d,(cx-10,cy+dy-1.6,cx-6.8,cy+dy+1.6),fill=c); line(d,[(cx-3,cy+dy),(cx+10,cy+dy)],c,w)
    elif name=="theme": # moon
        d.pieslice([(cx-10)*S,(cy-10)*S,(cx+10)*S,(cy+10)*S],start=100,end=280,fill=c)
        ell(d,(cx-3,cy-10,cx+11,cy+8),fill=SURF2)
    elif name=="lang":
        line(d,[(cx-3,cy-8),(cx-10,cy),(cx-3,cy+8)],c,2.4); line(d,[(cx+3,cy-8),(cx+10,cy),(cx+3,cy+8)],c,2.4); line(d,[(cx+2,cy-9),(cx-2,cy+9)],c,w)
    elif name=="font":
        txt(d,(cx,cy-1),"A",F(INTER,19),c,anchor="mm"); line(d,[(cx-8,cy+9),(cx+8,cy+9)],c,w)
    elif name=="wrap":
        line(d,[(cx-11,cy-7),(cx+8,cy-7)],c,w); d.arc([(cx-2)*S,(cy-7)*S,(cx+11)*S,(cy+5)*S],start=270,end=90,fill=c,width=w*S)
        line(d,[(cx+4,cy+5),(cx-6,cy+5)],c,w); line(d,[(cx-2,cy+1),(cx-7,cy+5),(cx-2,cy+9)],c,w)
    elif name=="share":
        pts=[(cx-8,cy),(cx+7,cy-8),(cx+7,cy+8)]
        line(d,[pts[0],pts[1]],c,w); line(d,[pts[0],pts[2]],c,w)
        for px,py in pts: ell(d,(px-3.4,py-3.4,px+3.4,py+3.4),fill=BG,outline=c,width=w)
    elif name=="plus":
        line(d,[(cx-6,cy),(cx+6,cy)],c,2.6); line(d,[(cx,cy-6),(cx,cy+6)],c,2.6)
    elif name=="check":
        line(d,[(cx-6,cy),(cx-1.5,cy+5),(cx+7,cy-5)],c,2.6)

def icon_btn(d,x,y,name,active=False):
    rr(d,(x,y,x+40,y+40),12,fill=(28,58,48) if active else SURF2,outline=(46,120,84) if active else BORDER,width=1)
    icon(d,name,x+20,y+20,GREEN if active else (203,213,230))

def statusbar(d):
    txt(d,(22,16),"19:16",F(INTER,13),TEXT,anchor="lm")
    # signal/wifi/battery glyphs
    for i in range(4): rr(d,(452+i*7,22-i*3,456+i*7,24),1,fill=MUTED)
    d.arc([484*S,10*S,502*S,26*S],start=220,end=320,fill=MUTED,width=2*S)
    ell(d,(491,21,495,25),fill=MUTED)
    rr(d,(508,13,532,23),3,outline=MUTED,width=1); rr(d,(510,15,524,21),2,fill=GREEN)

def appbar(d,im=None):
    # logo: gradient clipped to rounded square
    logo=Image.new("RGBA",(40*S,40*S),(0,0,0,0)); ld=ImageDraw.Draw(logo)
    for i in range(40*S):
        t=i/(40*S); col=(int(34+20*t),int(197-30*t),int(94+38*t),255)
        ld.line([(0,i),(40*S,i)],fill=col)
    mask=Image.new("L",(40*S,40*S),0); md=ImageDraw.Draw(mask)
    md.rounded_rectangle([0,0,40*S-1,40*S-1],radius=13*S,fill=255)
    logo.putalpha(mask)
    if im is not None: im.paste(logo,(20*S,38*S),logo)
    txt(d,(40,59),"</>",F(MONOB,15),(6,32,20),anchor="mm")
    txt(d,(70,50),"CoconPad",F(NUNITO,19),TEXT,anchor="lm")
    txt(d,(71,69),"editor • sesi aman",F(SANS,10.5),MUTED,anchor="lm")
    names=["new","open","save","search","undo","redo","dots"]
    x=540-16-40
    for n in reversed(names):
        icon_btn(d,x,38,n,active=(n=="save")); x-=46

TABS=[("MainActivity.java","JAVA",(249,115,22),True,True),
      ("lirik.lrc","LRC",(168,85,247),False,True),
      ("script.py","PY",(250,204,21),False,False),
      ("config.json","JSON",(56,189,248),False,False)]
def tabstrip(d,y=90):
    rr(d,(0,y-4,W,y+52),0,fill=(13,21,38))
    x=14
    for name,badge,bc,active,dirty in TABS:
        f=F(INTER,12.5); wname=tw(d,name,f); bw=tw(d,badge,F(INTER,8.5))+12
        w=bw+10+wname+34
        if active:
            d=shadow_cache[0]
            rr(d,(x,y,x+w,y+42),14,fill=(24,40,68),outline=(52,211,153),width=1.4)
            rr(d,(x+14,y+38,x+w-14,y+41),2,fill=GREEN)
        else:
            rr(d,(x,y+3,x+w,y+39),13,fill=(18,28,49),outline=BORDER,width=1)
        # badge
        by=y+(8 if active else 11)
        rr(d,(x+8,by,x+8+bw,by+17),6,fill=bc)
        txt(d,(x+8+bw/2,by+9),badge,F(INTER,8.5),(10,16,28),anchor="mm")
        txt(d,(x+14+bw,y+21),name,f,TEXT if active else MUTED,anchor="lm")
        cx=x+w-16
        ell(d,(cx-9,y+12,cx+9,y+30),fill=(35,52,84))
        line(d,[(cx-3.5,y+17.5),(cx+3.5,y+24.5)],MUTED,1.8); line(d,[(cx+3.5,y+17.5),(cx-3.5,y+24.5)],MUTED,1.8)
        if dirty: ell(d,(x+w-34,y+5,x+w-26,y+13),fill=AMBER)
        x+=w+9
    # scroll fade right
    for i in range(46):
        a=int(235*(i/46)); line(d,[(W-46+i,y-4),(W-46+i,y+52)],(13,21,38,a),1)
    # + chip fixed
    ell(d,(W-58,y+1,W-16,y+43),fill=GREEN)
    icon(d,"plus",W-37,y+22,(6,32,20))

CODE=[
 [(COM,"// CoconPad — sesi dipulihkan otomatis")],
 [(KW,"package"),(PLAIN," com.crismas.coconpad;")],
 [],
 [(KW,"public class"),(TYPE," MainActivity"),(KW," extends"),(PLAIN," Activity {")],
 [(PLAIN,"    "), (TYPE,"String"),(PLAIN," nama = "),(STR,'"CoconPad"'),(PLAIN,";")],
 [(PLAIN,"    "), (TYPE,"int"),(PLAIN," versi = "),(NUM,"3"),(PLAIN,";")],
 [(PLAIN,"    "), (TYPE,"boolean"),(PLAIN," autosave = "),(KW,"true"),(PLAIN,";")],
 [],
 [(PLAIN,"    "), (KW,"void"),(PLAIN," sapa() {")],
 [(PLAIN,"        "), (KW,"if"),(PLAIN," (versi > "),(NUM,"0"),(PLAIN,") {")],
 [(PLAIN,"            toast("),(STR,'"Halo, bro!"'),(PLAIN,");")],
 [(PLAIN,"        }")],
 [(PLAIN,"    }")],
 [],
 [(PLAIN,"    "), (COM,"// tab coretan tetap nongol lagi")],
 [(PLAIN,"    "), (KW,"void"),(PLAIN," simpanSesi() {")],
 [(PLAIN,"        sesi.tulisSemuaTab();")],
 [(PLAIN,"    }")],
 [(PLAIN,"}")],
]
def editor(d,top=146,bottom=812,dim=0):
    rr(d,(0,top,W,bottom),0,fill=EDITOR)
    rr(d,(0,top,52,bottom),0,fill=(13,22,40))
    line(d,[(52,top),(52,bottom)],BORDER,1)
    lh=34; f=F(MONO,14.5); fn=F(MONO,12)
    for i,row in enumerate(CODE):
        y=top+26+i*lh
        if y>bottom-14: break
        if i==9: rr(d,(0,y-15,W,y+15),0,fill=(24,42,72,170)); rr(d,(0,y-15,4,y+15),0,fill=GREEN)
        txt(d,(42,y),str(i+1),fn,GREEN if i==9 else FAINT,anchor="rm")
        # indent guides
        if row:
            lead=len(row[0][1])-len(row[0][1].lstrip()) if row[0][1].startswith(" ") else 0
            for g in range(1,lead//4+1):
                gx=66+g*35
                for yy in range(int(y-13),int(y+13),5): line(d,[(gx,yy),(gx,yy+2.5)],(45,62,95),1)
        x=66
        for col,s in row:
            txt(d,(x,y),s,f,col,anchor="lm"); x+=tw(d,s,f)
        if i==9:
            txt(d,(x+3,y),"▏",f,GREEN,anchor="lm")
    if dim:
        rr(d,(0,top,W,bottom),0,fill=(4,8,16,dim))

def quickkeys(d,y=820):
    keys=["Tab","{ }","( )","[ ]",";","=",'" ',"'","←","→","⌫"]
    x=14
    for k in keys:
        f=F(MONOB,13); w=max(38,tw(d,k,f)+20)
        if x+w>526: break
        rr(d,(x,y,x+w,y+38),11,fill=SURF2,outline=BORDER,width=1)
        txt(d,(x+w/2,y+20),k,f,(203,213,230),anchor="mm"); x+=w+7

def statuspill(d,y=868):
    rr(d,(14,y,526,y+46),16,fill=SURF,outline=BORDER,width=1)
    txt(d,(30,y+24),"Ln 10, Kol 24",F(INTER,12.5),TEXT,anchor="lm")
    rr(d,(150,y+10,205,y+37),9,fill=(249,115,22)); txt(d,(177,y+24),"Java",F(INTER,11.5),(20,12,4),anchor="mm")
    rr(d,(214,y+10,348,y+37),9,fill=(20,60,44),outline=(46,120,84),width=1)
    icon(d,"check",232,y+23,GREEN); txt(d,(246,y+24),"autosave 19:16",F(INTER,11.5),GREEN,anchor="lm")
    txt(d,(512,y+24),"UTF-8",F(INTER,11.5),MUTED,anchor="rm")
    rr(d,(215,936,325,941),3,fill=(90,105,135))

shadow_cache=[None]
def base():
    im,d=canvas(); shadow_cache[0]=d
    # subtle top glow
    glow=Image.new("RGBA",im.size,(0,0,0,0)); gd=ImageDraw.Draw(glow)
    gd.ellipse([-160*S,-260*S,420*S,180*S],fill=(34,197,94,42))
    gd.ellipse([300*S,-300*S,760*S,140*S],fill=(56,120,246,36))
    im.paste(Image.alpha_composite(im.convert("RGBA"),glow.filter(ImageFilter.GaussianBlur(60*S))).convert("RGB"),(0,0))
    d=ImageDraw.Draw(im,"RGBA"); shadow_cache[0]=d
    statusbar(d); appbar(d,im); d=ImageDraw.Draw(im,"RGBA"); shadow_cache[0]=d; tabstrip(d)
    return im,d

# ---- main ----
im,d=base(); editor(d); quickkeys(d); statuspill(d)
im.save(f"{OUT}/preview-coconpad-ui-v3-main.png")

# ---- menu sheet ----
im,d=base(); editor(d,bottom=960,dim=150)
# sheet
sy=392
d=shadow(im,(0,sy,W,980),r=30,blur=18,alpha=150,dy=-2); shadow_cache[0]=d
rr(d,(0,sy,W,980),30,fill=(18,28,49),outline=BORDER,width=1)
rr(d,(0,sy+30,W,980),0,fill=(18,28,49))
rr(d,(240,sy+14,300,sy+19),3,fill=(80,98,130))
txt(d,(26,sy+52),"Menu",F(NUNITO,21),TEXT,anchor="lm")
txt(d,(514,sy+52),"MainActivity.java",F(SANS,11),MUTED,anchor="rm")
actions=[("new","Baru"),("open","Buka"),("save","Simpan"),("saveas","Simpan\nSebagai"),
         ("clock","File\nTerakhir"),("replace","Cari &\nGanti"),("goto","Ke Baris"),("theme","Tema"),
         ("lang","Bahasa"),("font","Ukuran\nFont"),("wrap","Word\nWrap"),("share","Bagikan")]
cols=4; cw=(W-52-(cols-1)*12)/cols; y0=sy+86
for i,(ic,label) in enumerate(actions):
    cx0=26+(i%cols)*(cw+12); cy0=y0+(i//cols)*122
    rr(d,(cx0,cy0,cx0+cw,cy0+108),20,fill=SURF2,outline=BORDER,width=1)
    ell(d,(cx0+cw/2-24,cy0+13,cx0+cw/2+24,cy0+61),fill=(24,52,44) if i<4 else (30,44,74))
    icon(d,ic,cx0+cw/2,cy0+37,GREEN if i<4 else (165,205,255))
    lines=label.split("\n")
    for j,ln in enumerate(lines):
        txt(d,(cx0+cw/2,cy0+76+j*15),ln,F(INTER,11.5),TEXT,anchor="mm")
# theme row
ty=y0+3*122+8
txt(d,(26,ty+12),"Tema cepat",F(INTER,13),MUTED,anchor="lm")
themes=[("Gelap",True,(17,26,46)),("Terang",False,(226,232,240)),("Monokai",False,(39,40,34))]
x=150
for name,sel,col in themes:
    rr(d,(x,ty,x+112,ty+40),14,fill=col,outline=GREEN if sel else BORDER,width=1.6 if sel else 1)
    ell(d,(x+14,ty+13,x+28,ty+27),fill=GREEN if name!="Terang" else (30,41,59))
    txt(d,(x+36,ty+21),name,F(INTER,12),TEXT if name!="Terang" else (30,41,59),anchor="lm")
    x+=122
rr(d,(215,936,325,941),3,fill=(90,105,135))
im.save(f"{OUT}/preview-coconpad-ui-v3-menu.png")
print("done")
