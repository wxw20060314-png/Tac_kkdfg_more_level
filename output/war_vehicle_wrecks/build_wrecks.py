from pathlib import Path
import struct, gzip, json, math, random, hashlib
from collections import Counter
from PIL import Image, ImageDraw, ImageFont

OUT = Path(__file__).resolve().parent
MOD = 'tacz_morelevel:'
ROOT = Path('D:/JAVAproject/Tac_kkdfg_more_level')
AIR = 'minecraft:air'
IRON = 'minecraft:iron_block'
BLACK = 'minecraft:black_concrete'
DARK = 'minecraft:polished_blackstone'
RUST = MOD+'radiation_rusted_iron_block'
RIVET = MOD+'radiation_riveted_iron_block'
GRATE = MOD+'radiation_iron_grate'
PLATE = MOD+'radiation_iron_plate'

def state(name, **props):
    return {'Name':name if ':' in name else 'minecraft:'+name, **({'Properties':{k:str(v).lower() for k,v in props.items()}} if props else {})}

def slab(kind='smooth_stone_slab', top=False):
    return state(kind, type='top' if top else 'bottom', waterlogged=False)

def stairs(face, kind='polished_andesite_stairs', half='bottom'):
    return state(kind, facing=face, half=half, shape='straight', waterlogged=False)

def hatch(face='north', opened=False, half='bottom'):
    return state('iron_trapdoor', facing=face, half=half, open=opened, powered=False, waterlogged=False)

def bars(**connections):
    return state('iron_bars', **{d:connections.get(d,False) for d in ['north','east','south','west']}, waterlogged=False)

# Small, explicit NBT writer. Numbers requiring a non-int type use these wrappers.
class Tag:
    def __init__(self, kind, value): self.kind,self.value=kind,value

def tid(v):
    if isinstance(v,Tag): return v.kind
    if isinstance(v,str): return 8
    if isinstance(v,dict): return 10
    if isinstance(v,list): return 9
    if isinstance(v,int): return 3
    raise TypeError(type(v))

def utf(s):
    b=s.encode('utf-8'); return struct.pack('>H',len(b))+b

def payload(v):
    t=tid(v); v=v.value if isinstance(v,Tag) else v
    if t in [1,2,3,4,5,6]: return struct.pack({1:'>b',2:'>h',3:'>i',4:'>q',5:'>f',6:'>d'}[t],v)
    if t==8: return utf(v)
    if t==9:
        subtype=tid(v[0]) if v else 10
        assert all(tid(x)==subtype for x in v)
        return bytes([subtype])+struct.pack('>i',len(v))+b''.join(payload(x) for x in v)
    if t==10: return b''.join(bytes([tid(x)])+utf(k)+payload(x) for k,x in v.items())+b'\0'
    raise ValueError(t)

def write_nbt(path,obj):
    path.write_bytes(gzip.compress(b'\x0a\0\0'+payload(obj),mtime=0))

def short(v): return Tag(2,v)
def byte(v): return Tag(1,v)
def double(v): return Tag(6,v)

class Vehicle:
    def __init__(self,name,title,size,quota,radius):
        self.name,self.title,self.size,self.quota,self.radius=name,title,size,quota,radius
        self.blocks={}; self.entities={}; self.chests=[]; self.spawner=None
    def put(self,x,y,z,s):
        assert all(0<=q<n for q,n in zip((x,y,z),self.size)), (self.name,(x,y,z),self.size)
        self.blocks[x,y,z]=state(s) if isinstance(s,str) else s
        self.entities.pop((x,y,z),None)
    def box(self,x1,x2,y1,y2,z1,z2,s):
        for x in range(x1,x2+1):
            for y in range(y1,y2+1):
                for z in range(z1,z2+1): self.put(x,y,z,s)
    def air(self,x1,x2,y1,y2,z1,z2): self.box(x1,x2,y1,y2,z1,z2,AIR)
    def shell(self,x1,x2,y1,y2,z1,z2,s):
        self.box(x1,x2,y1,y2,z1,z2,s)
        if x2-x1>1 and y2-y1>1 and z2-z1>1: self.air(x1+1,x2-1,y1+1,y2-1,z1+1,z2-1)
    def ground(self,x1,x2,z1,z2):
        # Only a compact support footprint; no large rectangular terrain platform.
        for x in range(x1,x2+1):
            for z in range(z1,z2+1):
                self.put(x,0,z, MOD+('radiation_dirt' if (x*13+z*7)%11<3 else 'radiation_gravel'))
    def chest(self,x,y,z,table,face='south',label=''):
        self.put(x,y,z,state('chest', facing=face,type='single',waterlogged=False))
        # The block directly above every chest must remain clear.
        self.put(x,y+1,z,AIR)
        self.entities[x,y,z]={'id':'minecraft:chest','LootTable':MOD+'chests/'+table}
        self.chests.append({'position':[x,y,z],'loot_table':MOD+'chests/'+table,'role':label})
    def cage(self,x,y,z):
        self.put(x,y,z,MOD+'limited_spawner')
        self.entities[x,y,z]={
            'id':MOD+'limited_spawner', 'Delay':short(40),
            'MinSpawnDelay':short(30),'MaxSpawnDelay':short(60),'SpawnCount':short(1),
            'MaxNearbyEntities':short(12),'RequiredPlayerRange':short(24),'SpawnRange':short(self.radius[1]),
            'SpawnsRemaining':self.quota,'SpawnInPeaceful':byte(0),
            'SpawnOffsetMode':'random','SpawnMinRange':double(self.radius[0]),'SpawnMaxRange':double(self.radius[1]),
            'SpawnYOffset':double(0),'SpawnAttemptCount':-1,
            # Empty custom rules use vanilla full 0..15 light limits; daytime soldiers work too.
            'SpawnData':{'entity':{'id':MOD+'assault_soldier'},'custom_spawn_rules':{}},
            'SpawnPotentials':[]}
        self.spawner=[x,y,z]
    def wheel(self,x,z,large=False):
        if large:
            for dy,dz in [(a,b) for a in range(5) for b in range(-2,3) if (a-2)**2+b*b<=5]:
                self.put(x,1+dy,z+dz,BLACK)
            self.put(x,3,z,RIVET)
        else:
            for dy,dz in [(0,0),(1,-1),(1,0),(1,1),(2,0)]: self.put(x,1+dy,z+dz,BLACK)
            self.put(x,2,z,GRATE)
    def seat(self,x,y,z,face='south'):
        self.put(x,y,z,stairs(face,'dark_oak_stairs'))
    def debris(self,points):
        for i,(x,z) in enumerate(points):
            self.put(x,0,z,MOD+'radiation_gravel')
            self.put(x,1,z,[slab(),hatch('west'),RUST,slab('polished_blackstone_slab')][i%4])
    def export(self):
        # Stable palette and order keep exports reproducible.
        palette=[]; indexes={}; blocks=[]
        for pos,s in sorted(self.blocks.items(),key=lambda item:(item[0][1],item[0][2],item[0][0])):
            k=json.dumps(s,sort_keys=True)
            if k not in indexes: indexes[k]=len(palette); palette.append(s)
            b={'pos':list(pos),'state':indexes[k]}
            if pos in self.entities: b['nbt']=self.entities[pos]
            blocks.append(b)
        doc={'DataVersion':3465,'author':'War vehicle wreck structures','size':list(self.size),'palette':palette,'blocks':blocks,'entities':[]}
        path=OUT/(self.name+'.nbt'); write_nbt(path,doc)
        return {'name':self.name,'title':self.title,'file':path.name,'size':self.size,'quota':self.quota,
                'spawn_radius':list(self.radius),'spawner':self.spawner,'chests':self.chests,
                'placed_blocks':sum(s['Name']!=AIR for s in self.blocks.values()),
                'iron_candidates':sum(s['Name']==IRON for s in self.blocks.values()),
                'sha256':hashlib.sha256(path.read_bytes()).hexdigest()}

def tank():
    v=Vehicle('abandoned_tank','废弃坦克',(17,10,26),6,(6,10))
    v.ground(3,13,7,22)
    # Two track belts, with individual road wheels and a visibly missing right belt segment.
    for x in [3,4,12,13]:
        v.box(x,x,1,1,8,21,DARK); v.box(x,x,3,3,8,21,DARK)
        for z in range(8,22):
            v.put(x,2,z,BLACK if z%2==0 else 'minecraft:chiseled_polished_blackstone')
    for x in [2,14]:
        for z in [9,12,15,18,21]: v.wheel(x,z)
    v.air(12,14,1,3,10,13)
    v.box(5,11,2,2,8,21,IRON)
    v.shell(5,11,3,4,8,21,IRON)
    # Sloped front glacis, fenders and rear deck.
    for x in range(5,12): v.put(x,3,7,stairs('south')); v.put(x,4,8,stairs('south'))
    for x in [4,12]:
        v.box(x,x,4,4,8,21,slab())
        for z in [9,13,17,20]: v.put(x,4,z,hatch('east' if x==4 else 'west'))
    v.box(5,11,5,5,17,21,slab())
    v.box(6,10,5,5,18,19,GRATE)
    # Angular turret and long, visibly snapped cannon.
    v.shell(6,10,5,6,11,16,IRON)
    v.box(7,9,7,7,12,15,slab())
    v.put(9,7,14,hatch('west',True)); v.put(7,7,13,hatch('north'))
    v.put(10,7,15,bars()); v.put(10,8,15,bars())
    v.box(8,8,6,6,4,10,IRON); v.put(8,6,3,GRATE)
    # Detached end of barrel lies ahead and to the side, leaving a clear break.
    v.box(11,11,1,1,1,4,IRON); v.put(11,1,0,GRATE)
    # Blast hole through starboard turret and rear entry to the loot compartment.
    v.air(10,11,4,6,13,14); v.put(10,5,15,RUST); v.put(9,6,15,PLATE); v.air(9,9,5,6,14,14)
    v.air(7,9,3,5,20,21)
    for x in [7,8,9]:
        v.put(x,1,23,stairs('north')); v.put(x,2,22,stairs('north'))
    v.seat(6,3,11); v.seat(10,3,11)
    v.put(6,4,9,GRATE)
    v.put(5,3,20,RIVET); v.put(11,4,18,RUST)
    v.debris([(14,7),(15,11),(13,5),(3,23),(15,19)])
    v.chest(6,3,18,'supply_ammo/supply_ammo_medium',label='弹药')
    v.chest(10,3,18,'supply_food/supply_food1',label='食物')
    v.chest(8,5,14,'supply/supply34',label='宝物34')
    v.cage(8,1,15)
    return v

def helicopter():
    v=Vehicle('crashed_helicopter','报废直升机',(27,12,35),6,(7,11))
    v.ground(9,17,5,22)
    # Raised fuselage on four landing legs. Nose points north, tail south.
    v.box(11,15,3,3,8,22,IRON)
    v.shell(10,16,4,7,8,21,IRON)
    v.box(11,15,8,8,9,20,slab())
    for x in [10,16]:
        for z in [10,19]:
            v.put(x,2,z,bars(north=True,south=True)); v.wheel(x,z)
    # Stepped nose, cockpit glazing, instrument panel and pilot seats.
    v.box(11,15,3,4,6,7,IRON)
    v.box(12,14,4,4,5,5,IRON)
    for x in range(11,16):
        v.put(x,5,6,'minecraft:gray_stained_glass'); v.put(x,6,7,'minecraft:gray_stained_glass')
    v.box(11,15,7,7,7,7,slab())
    v.put(10,5,8,'minecraft:gray_stained_glass'); v.put(16,5,8,'minecraft:gray_stained_glass')
    v.box(11,15,4,4,7,7,BLACK)
    v.seat(12,4,9,'south'); v.seat(14,4,9,'south')
    v.box(12,14,4,6,11,20,AIR)
    # Side windows and an open port boarding door.
    for x in [10,16]:
        for z in [11,13,17,19]: v.put(x,6,z,'minecraft:gray_stained_glass')
    v.air(10,10,4,6,14,16)
    v.put(9,3,15,stairs('east')); v.put(8,2,15,stairs('east')); v.put(7,1,15,stairs('east'))
    for z in [12,18,20]: v.seat(11,4,z,'east'); v.seat(15,4,z,'west')
    # Torn starboard cabin wall and opened roof expose the interior.
    v.air(16,16,4,7,14,16); v.air(14,16,7,8,15,17)
    v.put(16,5,17,RUST); v.put(15,7,14,RIVET)
    # Twin engine intakes and mast.
    v.box(11,12,8,8,12,15,GRATE); v.box(14,15,8,8,12,15,GRATE)
    v.box(13,13,8,9,12,12,IRON)
    # Main rotor retains two long blades, one short stump and one broken blade.
    v.box(3,12,10,10,12,12,slab('polished_blackstone_slab'))
    v.box(14,23,10,10,12,12,slab('polished_blackstone_slab'))
    v.box(13,13,10,10,9,11,slab('polished_blackstone_slab'))
    v.box(13,13,10,10,13,17,slab('polished_blackstone_slab'))
    v.put(13,10,12,RIVET)
    # Attached tail stump and a detached tail section lying off to starboard.
    v.box(12,14,5,6,22,25,IRON); v.put(13,7,23,slab())
    v.put(12,5,25,RUST); v.put(14,6,24,PLATE)
    v.box(19,21,1,2,27,32,IRON)
    v.box(20,20,3,5,31,32,IRON)
    v.box(17,23,2,2,29,29,slab())
    v.put(22,4,32,bars(east=True,west=True)); v.put(23,4,32,BLACK)
    # A dropped rotor blade, separate from the tail wreck.
    v.box(1,5,1,1,22,22,slab('polished_blackstone_slab'))
    v.debris([(18,23),(18,20),(22,25),(7,21),(16,28),(24,30)])
    v.chest(11,4,16,'supply_gun/supply_gun34',face='east',label='武器34')
    v.chest(15,4,18,'supply_food/supply_food2',face='west',label='食物')
    v.chest(13,4,20,'supply/supply34',label='宝物34')
    v.cage(13,1,15)
    return v

def armored_car():
    v=Vehicle('abandoned_armored_car','废弃装甲车',(15,9,21),5,(5,8))
    v.ground(3,11,3,17)
    v.box(4,10,2,3,4,16,IRON)
    v.shell(4,10,4,6,5,16,IRON)
    v.box(5,9,7,7,6,15,slab())
    for x in [3,11]:
        for z in [5,10,15]: v.wheel(x,z)
    # Front bumper and sloped hood.
    v.box(4,10,2,2,3,3,DARK)
    for x in range(4,11): v.put(x,3,3,stairs('south')); v.put(x,4,4,stairs('south'))
    v.box(5,9,5,5,5,5,'minecraft:gray_stained_glass')
    for x in [4,10]:
        v.put(x,4,3,'minecraft:sea_lantern')
        for z in [7,10,13]: v.put(x,5,z,'minecraft:gray_stained_glass')
        for z in [6,9,12,15]: v.put(x,4,z,RIVET if z==9 else hatch('west' if x==4 else 'east',True))
    v.seat(6,4,6); v.seat(8,4,6)
    for z in [9,11,13]: v.seat(5,4,z,'east'); v.seat(9,4,z,'west')
    # The exposed side is a genuinely empty opening, not a black decal.
    v.air(10,10,4,6,10,12); v.air(9,10,6,7,11,12)
    v.put(10,5,13,RUST); v.put(9,6,10,PLATE)
    # Open rear doorway and short access ramp.
    v.air(6,8,4,6,16,16)
    v.box(6,8,3,3,17,17,slab(top=True))
    v.box(6,8,2,2,18,18,stairs('north'))
    v.box(6,8,1,1,19,19,stairs('north'))
    # Small unmanned roof cupola, damaged gun and hatch.
    v.box(6,8,7,7,8,10,IRON); v.put(7,8,9,hatch('east',True))
    v.put(7,7,7,bars(north=True,south=True)); v.put(7,7,6,bars(north=True,south=True))
    v.debris([(12,9),(12,11),(13,13),(2,16)])
    v.chest(5,4,14,'supply_ammo/supply_ammo_medium',face='east',label='弹药')
    v.chest(9,4,14,'supply_food/supply_food1',face='west',label='食物')
    v.chest(7,4,10,'supply/supply34',label='宝物34')
    v.cage(7,1,11)
    return v

def jeep():
    v=Vehicle('abandoned_jeep','废弃吉普车',(13,8,16),4,(4,6))
    v.ground(3,9,3,12)
    v.box(4,8,2,2,4,11,IRON)
    for x in [3,9]:
        for z in [5,10]: v.wheel(x,z)
    v.box(4,8,2,2,3,3,DARK)
    v.box(4,8,3,3,4,5,IRON)
    # Exposed engine, one intact fender and a detached hood.
    v.air(5,7,3,3,4,5); v.put(6,3,4,GRATE); v.put(6,3,5,DARK)
    for x in [4,8]: v.put(x,3,3,'minecraft:sea_lantern'); v.put(x,3,6,slab())
    v.box(5,7,2,2,3,3,bars(east=True,west=True))
    v.box(4,8,3,3,6,6,BLACK)
    v.put(4,4,6,bars()); v.put(8,4,6,bars())
    v.put(5,4,6,'minecraft:gray_stained_glass_pane'); v.put(8,5,6,slab())
    v.seat(5,3,7); v.seat(7,3,7)
    # Open sides and only the back half of the roll cage remain.
    for x in [4,8]:
        v.put(x,3,9,IRON); v.put(x,4,9,bars()); v.put(x,5,9,bars())
    v.box(4,8,6,6,9,9,bars(east=True,west=True))
    v.box(4,8,3,3,10,11,IRON)
    v.air(5,7,3,3,10,10)
    v.put(6,3,12,BLACK); v.put(6,4,12,GRATE); v.put(6,5,12,BLACK)
    v.put(5,4,12,BLACK); v.put(7,4,12,BLACK)
    v.put(8,3,11,RUST); v.put(4,3,10,RIVET)
    # Detached hood in front of the vehicle.
    v.box(1,2,1,1,1,2,hatch('west'))
    v.debris([(10,7),(10,12),(2,9)])
    v.chest(5,3,10,'supply_gun/supply_gun23',label='武器23')
    v.chest(7,3,10,'supply_food/supply_food1',label='食物')
    v.chest(6,1,11,'supply/supply34',label='宝物34（车底后部）')
    v.cage(6,1,7)
    return v

# Technical previews project the actual exported geometry; not concept artwork.
# Thin block shapes are approximated, and loot labels are kept out of the scene.
def block_boxes(s):
    n=s['Name']; p=s.get('Properties',{})
    if n==AIR: return []
    if n.endswith('_slab'):
        return [(0,.5 if p.get('type')=='top' else 0,0,1,1 if p.get('type')=='top' else .5,1)]
    if n.endswith('_stairs'):
        face=p.get('facing','north'); back={'north':(0,0,0,1,1,.5),'south':(0,0,.5,1,1,1),'east':(.5,0,0,1,1,1),'west':(0,0,0,.5,1,1)}[face]
        return [(0,0,0,1,.5,1),(back[0],.5,back[2],back[3],1,back[5])]
    if 'trapdoor' in n:
        if p.get('open')=='true':
            return [{'north':(0,0,.8125,1,1,1),'south':(0,0,0,1,1,.1875),'east':(0,0,0,.1875,1,1),'west':(.8125,0,0,1,1,1)}[p['facing']]]
        y=.8125 if p.get('half')=='top' else 0
        return [(0,y,0,1,y+.1875,1)]
    if n.endswith('_bars') or n.endswith('_pane'):
        return [(.43,0,0,.57,1,1),(0,0,.43,1,1,.57)]
    if n.endswith('_button'): return [(.3,.3,.85,.7,.7,1)]
    if n=='minecraft:chest': return [(.06,0,.06,.94,.88,.94)]
    return [(0,0,0,1,1,1)]

def color(s):
    n=s['Name']
    if n==IRON: return (187,193,192)
    if n==MOD+'radiation_iron_block': return (98,119,70)
    if n==RUST: return (98,82,57)
    if n==RIVET: return (115,128,106)
    if n==PLATE: return (124,138,104)
    if n==GRATE: return (64,78,65)
    if 'radiation_gravel' in n: return (69,75,63)
    if 'radiation_dirt' in n: return (63,66,48)
    if 'black_concrete' in n: return (27,29,30)
    if 'blackstone' in n: return (44,46,48)
    if 'glass' in n: return (47,67,70)
    if 'dark_oak' in n: return (91,73,53)
    if 'chest' in n: return (139,100,46)
    if 'spawner' in n: return (40,59,66)
    if 'sea_lantern' in n: return (153,172,133)
    if 'trapdoor' in n or 'bars' in n: return (130,138,135)
    return (136,143,142)

def render(v,path,radiated=True):
    W,H=1450,950
    img=Image.new('RGB',(W,H),(24,29,32)); draw=ImageDraw.Draw(img)
    rng=random.Random(614)
    blocks={}
    for pos,s in sorted(v.blocks.items()):
        if s['Name']==IRON and radiated and rng.random()<.5: s=state(MOD+'radiation_iron_block')
        blocks[pos]=s
    scale=min(28,1120/(v.size[0]+v.size[2]))
    # North is forward (negative Z), camera is above the northeast corner.
    def project(x,y,z): return ((x+z)*scale,(x-z)*scale*.5-y*scale)
    corners=[project(x,y,z) for x in [0,v.size[0]] for y in [0,v.size[1]] for z in [0,v.size[2]]]
    lo=[min(c[i] for c in corners) for i in [0,1]]; hi=[max(c[i] for c in corners) for i in [0,1]]
    offset=((W-(hi[0]-lo[0]))/2-lo[0],(H-(hi[1]-lo[1]))/2-lo[1]+20)
    faces=[]
    for (x,y,z),s in blocks.items():
        if s['Name']==AIR: continue
        col=color(s)
        for a,b,c,d,e,f in block_boxes(s):
            # Cull shared full-cube faces, preserving the thin-shape silhouettes.
            full=(a,b,c,d,e,f)==(0,0,0,1,1,1)
            neighbor=lambda p: blocks.get(p,{}).get('Name',AIR)!=AIR and block_boxes(blocks[p])==[(0,0,0,1,1,1)]
            candidates=[([(a,e,c),(a,e,f),(d,e,f),(d,e,c)],1.12,(x,y+1,z)),
                        ([(d,b,c),(d,e,c),(d,e,f),(d,b,f)],.77,(x+1,y,z)),
                        ([(a,b,c),(a,e,c),(d,e,c),(d,b,c)],.94,(x,y,z-1))]
            for verts,shade,other in candidates:
                if full and neighbor(other): continue
                world=[(x+u,y+w,z+t) for u,w,t in verts]
                depth=sum(u-t+1.7*w for u,w,t in world)/4
                pts=[(project(*p)[0]+offset[0],project(*p)[1]+offset[1]) for p in world]
                faces.append((depth,pts,tuple(min(255,int(k*shade)) for k in col)))
    for _,pts,col in sorted(faces,key=lambda a:a[0]): draw.polygon(pts,fill=col,outline=tuple(int(c*.65) for c in col))
    fontpath=Path('C:/Windows/Fonts/msyh.ttc')
    font=ImageFont.truetype(str(fontpath),30) if fontpath.exists() else ImageFont.load_default()
    small=ImageFont.truetype(str(fontpath),21) if fontpath.exists() else ImageFont.load_default()
    draw.text((35,25),v.title,fill=(225,232,224),font=font)
    draw.text((35,70),f'NBT 实际方块几何预览 | 50% 铁块辐射替换示意 | {v.quota} 名突击兵',fill=(156,176,157),font=small)
    draw.text((35,H-45),f'{v.name}.nbt   /   {v.size[0]} × {v.size[1]} × {v.size[2]}   /   3 个战利品箱',fill=(184,192,188),font=small)
    img.save(path)


def main():
    (OUT/'previews').mkdir(exist_ok=True)
    vehicles=[tank(),helicopter(),armored_car(),jeep()]
    manifests=[v.export() for v in vehicles]
    processor={'processors':[{'processor_type':'minecraft:rule','rules':[{
        'input_predicate':{'predicate_type':'minecraft:random_block_match','block':IRON,'probability':0.5},
        'location_predicate':{'predicate_type':'minecraft:always_true'},
        'output_state':{'Name':MOD+'radiation_iron_block'}}]}]}
    (OUT/'radiation_iron_50_percent.json').write_text(json.dumps(processor,indent=2)+'\n',encoding='utf-8')
    for v in vehicles: render(v,OUT/'previews'/(v.name+'.png'))
    sheet=Image.new('RGB',(1450,950),(24,29,32))
    for i,v in enumerate(vehicles):
        im=Image.open(OUT/'previews'/(v.name+'.png')).resize((725,475),Image.Resampling.LANCZOS)
        sheet.paste(im,((i%2)*725,(i//2)*475))
    sheet.save(OUT/'previews'/'overview.png')
    (OUT/'manifest.json').write_text(json.dumps({'minecraft':'1.20.1','data_version':3465,'structures':manifests},ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print('Exported: '+', '.join(v.name for v in vehicles))

if __name__=='__main__': main()