// BlockbenchMCP execute_script function body. params.out is the absolute output directory.

if (Project.name !== 'gatling_shoulder_cannon' || Cube.all.length) throw new Error('Expected empty shoulder cannon project');
Project.geckolib_model_type='Entity';
Project.geckolib_modid='tacz_morelevel';
Project.box_uv=false;
Project.visible_box=[2,2,0.25];
Undo.initEdit({elements:[],textures:[],outliner:true,animations:[]});
const mats=[
 ['black',[25,28,33]],['graphite',[66,72,81]],['plate',[94,102,113]],
 ['edge',[133,145,159]],['barrel',[40,46,54]],['bore',[8,11,16]],
 ['ring',[107,118,131]],['shaft',[80,92,106]],['led',[239,36,48]],['vent',[13,17,23]]
];
const faces=['north','east','south','west','up','down'];
const factors=[1,.88,.83,.95,1.15,.68];
const atlas=document.createElement('canvas');atlas.width=atlas.height=64;
const ctx=atlas.getContext('2d');
const glow=document.createElement('canvas');glow.width=glow.height=64;
const gctx=glow.getContext('2d');gctx.clearRect(0,0,64,64);
for(let m=0;m<mats.length;m++)for(let f=0;f<6;f++){
 const id=m*6+f,x0=(id%8)*8,y0=Math.floor(id/8)*8;
 for(let y=0;y<8;y++)for(let x=0;x<8;x++){
  let rgb;
  if(m===8){
   const ramp=[[255,210,205],[255,136,139],[255,75,84],[242,35,51],[197,15,36],[129,7,24],[80,4,15],[62,3,12]];
   rgb=ramp[y].map((v,i)=>Math.min(255,Math.round(v*((x===3||x===4)?1.03:.94))));
   gctx.fillStyle='rgb('+rgb.join(',')+')';gctx.fillRect(x0+x,y0+y,1,1);
  } else {
   const grain=((x*13+y*7+m*5)%7-3)*.35;
   const grad=1.045-y*.013+(y===0?.035:0);
   rgb=mats[m][1].map(v=>Math.max(0,Math.min(255,Math.round(v*factors[f]*grad+grain))));
  }
  ctx.fillStyle='rgb('+rgb.join(',')+')';ctx.fillRect(x0+x,y0+y,1,1);
 }
}
const tex=new Texture({name:'gatling_shoulder_cannon.png',width:64,height:64}).fromDataURL(atlas.toDataURL()).add(false);
const groups={};
function group(name,origin,parent){const g=new Group({name,origin});if(parent)g.addTo(groups[parent]);g.init();groups[name]=g;return g;}
group('root',[0,0,0]);
group('aim',[0,4,0],'root');
group('receiver',[0,4,0],'aim');
group('barrel_spin',[0,4,-2],'aim');
group('muzzle',[0,4,-5.54],'aim');
const design=[];
function cube(name,parent,from,to,mat,rotation=[0,0,0],origin=from){
 const c=new Cube({name,from,to,origin,rotation,box_uv:false,autouv:0});
 c.addTo(groups[parent]).init();
 const mid=mats.findIndex(v=>v[0]===mat);if(mid<0)throw new Error(mat);
 for(let f=0;f<6;f++){const id=mid*6+f,u=(id%8)*8,v=Math.floor(id/8)*8;c.faces[faces[f]].uv=[u+1,v+1,u+7,v+7];c.faces[faces[f]].texture=tex.uuid;}
 design.push({name,parent,from,to,origin,rotation,material:mat});
 return c;
}
cube('receiver_core','receiver',[-1.62,2.55,-.92],[1.62,5.45,1.35],'black');
cube('lower_graphite_shell','receiver',[-1.3,2.15,-.55],[1.3,2.64,1.20],'graphite');
cube('top_outer_plate','receiver',[-1.4,5.43,-.7],[1.4,5.73,1.15],'plate');
cube('top_black_spine','receiver',[-.6,5.72,-.3],[.6,5.98,.98],'black');
cube('rear_armored_cap','receiver',[-1.42,2.75,1.31],[1.42,5.22,1.50],'graphite');
cube('rear_black_inset','receiver',[-.95,3.1,1.49],[.95,4.85,1.54],'vent');
cube('front_bearing_case','receiver',[-1.46,2.54,-1.08],[1.46,5.46,-.74],'graphite');
for(const s of [-1,1]){
 const a=s>0?[1.60,2.85,-.62]:[-1.95,2.85,-.62];
 const b=s>0?[1.95,5.18,1.10]:[-1.60,5.18,1.10];
 cube('side_outer_panel_'+(s>0?'right':'left'),'receiver',a,b,'plate');
 cube('side_black_trim_'+s,'receiver',[s>0?1.94:-2.02,2.78,-.55],[s>0?2.02:-1.94,5.25,-.27],'black');
 for(let j=0;j<3;j++)cube('side_cooling_vent_'+s+'_'+j,'receiver',[s>0?1.951:-1.985,3.05+j*.36,.2],[s>0?1.985:-1.951,3.20+j*.36,.92],'vent');
 for(const y of [3.00,4.96])cube('side_fastener_'+s+'_'+y,'receiver',[s>0?1.955:-2.01,y,-.45],[s>0?2.01:-1.955,y+.11,-.34],'edge');
}
cube('status_lamp_socket','receiver',[1.96,4.38,-.18],[2.08,4.93,.26],'black');
cube('status_lamp_glow','receiver',[2.079,4.46,-.10],[2.11,4.86,.18],'led');
for(let j=0;j<4;j++)cube('top_vent_'+j,'receiver',[-1.08+j*.55,5.735,-.40],[-.80+j*.55,5.765,.10],'vent');
for(let j=0;j<3;j++)cube('rear_exhaust_'+j,'receiver',[-.62,3.38+j*.38,1.537],[.62,3.55+j*.38,1.57],'bore');
function ring(prefix,parent,apothem,thick,z0,z1,mat,cx=0,cy=4){
 const tangent=2*(apothem+thick/2)*Math.tan(Math.PI/8);
 for(let j=0;j<8;j++){
  const stagger=(j%2)*.013;
  cube(prefix+'_'+j,parent,[cx-tangent/2,cy+apothem,z0+stagger],[cx+tangent/2,cy+apothem+thick,z1+stagger],mat,[0,0,j*45],[cx,cy,(z0+z1)/2]);
 }
}
ring('stationary_bearing','receiver',1.40,.22,-1.27,-.98,'black');
ring('rear_rotor_collar','barrel_spin',1.38,.26,-1.54,-1.30,'ring');
ring('front_rotor_collar','barrel_spin',1.38,.26,-5.49,-5.10,'ring');
ring('front_outer_dark_trim','barrel_spin',1.63,.075,-5.37,-5.20,'graphite');
for(let n=0;n<6;n++){
 const angle=(30+n*60)*Math.PI/180,bx=1.015*Math.cos(angle),by=4+1.015*Math.sin(angle);
 group('barrel_'+(n+1),[bx,by,-2],'barrel_spin');
 const halfWidth=.127;
 for(let j=0;j<8;j++)cube('barrel_'+(n+1)+'_wall_'+j,'barrel_'+(n+1),[bx-halfWidth,by+.249,-5.36],[bx+halfWidth,by+.345,-1.32],j%2?'barrel':'shaft',[0,0,j*45],[bx,by,-2]);
 ring('barrel_'+(n+1)+'_muzzle_rim','barrel_'+(n+1),.251,.077,-5.405,-5.335,'edge',bx,by);
}
cube('solid_center_axle','barrel_spin',[-.13,3.87,-5.44],[.13,4.13,-1.18],'shaft',[0,0,45],[0,4,-2]);
cube('center_solid_cap','barrel_spin',[-.13,3.87,-5.51],[.13,4.13,-5.43],'edge',[0,0,45],[0,4,-5.47]);
cube('rotation_index_marker','barrel_spin',[-.12,5.59,-5.515],[.12,5.70,-5.487],'edge');
const idle=new Animation({name:'idle',loop:'loop',length:2}).add();
const ia=idle.getBoneAnimator(groups.root);
for(const [time,y]of [[0,0],[.5,.06],[1,0],[1.5,-.06],[2,0]])ia.addKeyframe({channel:'position',time,interpolation:'catmullrom',data_points:[{x:0,y,z:0}]});
const spin=new Animation({name:'spin',loop:'loop',length:1}).add();
const sa=spin.getBoneAnimator(groups.barrel_spin);
for(let j=0;j<=8;j++)sa.addKeyframe({channel:'rotation',time:j/8,interpolation:'linear',data_points:[{x:0,y:0,z:j*45}]});
Project.save_path=params.out+'/gatling_shoulder_cannon.bbmodel';
Project.export_path=params.out+'/gatling_shoulder_cannon.geo.json';
tex.path=params.out+'/gatling_shoulder_cannon.png';tex.saved=false;
Group.all.forEach(g=>g.isOpen=false);

const bearing=Cube.all.find(c=>c.name==='front_bearing_case');
bearing.from[1]=2.42;bearing.to[1]=5.58;
{const id=5*6,u=(id%8)*8,v=Math.floor(id/8)*8;bearing.faces.north.uv=[u+1,v+1,u+7,v+7];}
for(const c of Cube.all.slice()){
 if(c.name==='top_vent_1'||c.name==='top_vent_2')c.remove();
 if(c.name.startsWith('side_fastener_')){
  if(c.from[0]>0){c.from[0]=1.89;c.to[0]=2.13;}else{c.from[0]=-2.13;c.to[0]=-1.89;}
 }
}

Undo.finishEdit('Build floating six barrel shoulder cannon and animation');
Canvas.updateAll();
window.__gatlingDelivery={design,atlas:atlas.toDataURL(),glow:glow.toDataURL()};
return {cubes:Cube.all.length,bones:Group.all.length,animations:Animation.all.map(a=>({name:a.name,length:a.length})),design,atlas:atlas.toDataURL(),glow:glow.toDataURL()};

