"""Generates the original 64x64 entity textures for Rudolph and Clarice.
Run:  python generate_textures.py   (needs Pillow)"""
import random, os
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                   'src/main/resources/assets/rudolph/textures/entity')
os.makedirs(OUT, exist_ok=True)

# (u, v, w, h, d) -- must match texOffs()/addBox() sizes in ReindeerModel.java
BODY=(0,0,8,7,14); HEAD=(0,22,6,6,6); SNOUT=(24,22,3,3,3); NECK=(36,22,4,6,4)
LEG=(0,36,2,7,2);  EAR=(8,36,2,3,1);  TAIL=(14,36,2,3,1); NOSE=(20,36,3,3,2)
ANT=(30,36,1,4,1); TINE=(34,36,1,2,1)
BOWL=(0,48,3,3,1); BOWR=(8,48,3,3,1); KNOT=(16,48,2,2,1)
ALL=[BODY,HEAD,SNOUT,NECK,LEG,EAR,TAIL,NOSE,ANT,TINE,BOWL,BOWR,KNOT]

def faces(b):
    u,v,w,h,d=b
    return {'up':(u+d,v,w,d),'down':(u+d+w,v,w,d),
            'west':(u,v+d,d,h),'north':(u+d,v+d,w,h),
            'east':(u+d+w,v+d,d,h),'south':(u+d+w+d,v+d,w,h)}

# --- sanity check: no two faces share a pixel, everything inside 64x64 ---
used={}
for i,b in enumerate(ALL):
    for f,(fx,fy,fw,fh) in faces(b).items():
        assert fx+fw<=64 and fy+fh<=64,(b,f)
        for y in range(fh):
            for x in range(fw):
                k=(fx+x,fy+y); assert k not in used,("overlap",b,f,used.get(k)); used[k]=(i,f)
print("UV layout OK:",len(used),"pixels used")

WHITE=(252,252,250,255); IRIS=(32,20,16,255); LASH=(38,24,20,255)
PAD=(70,45,38); PINK=(232,178,160)

def make(name,P,parts,glow_only=False):
    img=Image.new('RGBA',(64,64),(0,0,0,0)); rnd=random.Random(name)
    fur,furD,cream,hoof=P['fur'],P['furD'],P['cream'],P['hoof']
    def jit(c,a):
        n=rnd.randint(-a,a); return tuple(max(0,min(255,k+n)) for k in c)+(255,)
    def paint(box,fn,a=6):
        for f,(fx,fy,fw,fh) in faces(box).items():
            for y in range(fh):
                for x in range(fw):
                    c=fn(f,x,y,fw,fh)
                    if c is None: continue
                    img.putpixel((fx+x,fy+y), jit(c,a) if len(c)==3 else c)
    def body(f,x,y,w,h):
        if f=='down': return cream
        if f in('west','east'): return cream if y>=5 else (furD if y==0 else fur)
        if f=='north': return cream if y>=3 else fur
        if f=='south': return P['rump'] if (1<=x<=w-2 and 1<=y<=4) else fur
        if f=='up': return furD if x in (3,4) else fur
    def head(f,x,y,w,h):
        if f=='north':
            if y in(1,2) and x in(0,1,4,5):
                return WHITE if (y==1 and x in(1,4)) else IRIS
            if P['lash'] and y==0 and x in(0,1,4,5): return LASH
            return cream if y>=4 else fur
        if f=='west':
            if y in(1,2) and x in(4,5): return WHITE if (x==4 and y==1) else IRIS
            if P['lash'] and y==0 and x in(3,4,5): return LASH
            return cream if y>=4 else fur
        if f=='east':
            if y in(1,2) and x in(0,1): return WHITE if (x==1 and y==1) else IRIS
            if P['lash'] and y==0 and x in(0,1,2): return LASH
            return cream if y>=4 else fur
        if f=='down': return cream
        return fur
    def snout(f,x,y,w,h):
        if f=='north': return PAD if y<2 else cream
        return cream
    def neck(f,x,y,w,h):
        return cream if f in('north','down') else fur
    def leg(f,x,y,w,h):
        if f=='down': return hoof
        if f=='up': return fur
        return hoof if y>=5 else (furD if y>=3 else fur)
    def ear(f,x,y,w,h): return PINK if f=='north' else fur
    def tail(f,x,y,w,h): return (250,248,242)
    def nose(f,x,y,w,h):
        if f=='north' and (x,y)==(0,0): return (255,175,175,255)
        if f=='north' and (x,y)==(1,1): return (255,85,85,255)
        return (232,24,24)
    def ant(f,x,y,w,h): return P['ant']
    def bow(f,x,y,w,h):
        if f in('north','south') and (x,y)==(1,1): return WHITE
        if f in('up','down') and x==1: return WHITE
        return P['bow']
    def knot(f,x,y,w,h): return P['bowD']
    if glow_only:
        paint(NOSE,nose,0)
    else:
        paint(BODY,body); paint(HEAD,head); paint(SNOUT,snout); paint(NECK,neck)
        paint(LEG,leg); paint(EAR,ear); paint(TAIL,tail,3)
        if 'rudolph' in parts:
            paint(NOSE,nose,0); paint(ANT,ant); paint(TINE,ant)
        if 'clarice' in parts:
            paint(BOWL,bow,0); paint(BOWR,bow,0); paint(KNOT,knot,0)
    img.save(os.path.join(OUT,name+'.png')); return img

R=dict(fur=(160,98,56),furD=(134,80,45),cream=(238,220,184),hoof=(58,38,30),
       rump=(246,240,226),ant=(118,82,50),lash=False)
C=dict(fur=(212,178,134),furD=(192,156,114),cream=(247,233,206),hoof=(92,66,52),
       rump=(250,244,232),bow=(208,26,50),bowD=(168,16,40),lash=True)
a=make('rudolph',R,['rudolph']); b=make('clarice',C,['clarice']); c=make('rudolph_glow',R,['rudolph'],True)

# preview sheet (8x) on a grey checker
sheet=Image.new('RGBA',(64*8*3+40,64*8),(70,70,80,255))
for i,im in enumerate((a,b,c)):
    sheet.alpha_composite(im.resize((512,512),Image.NEAREST),(i*(512+20),0))
sheet.save('/home/claude/preview.png')
