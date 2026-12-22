const fs=require('fs'),path=require('path'),zlib=require('zlib');
const outdir='output/imagegen/hk_magazine_fix';fs.mkdirSync(outdir,{recursive:true});
const source='run/tacz/tacz_default_gun/assets/tacz',dest='src/main/resources/assets/tacz_morelevel';
const clamp=(v,a=0,b=255)=>Math.max(a,Math.min(b,v));
function pngRead(file){const b=fs.readFileSync(file);let w,h,parts=[];for(let p=8;p<b.length;){let n=b.readUInt32BE(p),t=b.toString('ascii',p+4,p+8),d=b.subarray(p+8,p+8+n);if(t==='IHDR'){w=d.readUInt32BE(0);h=d.readUInt32BE(4);if(d[8]!==8||d[9]!==6||d[12])throw Error('Unsupported PNG '+file);}if(t==='IDAT')parts.push(d);p+=n+12;}const raw=zlib.inflateSync(Buffer.concat(parts)),data=Buffer.alloc(w*h*4),stride=w*4;let at=0;for(let y=0;y<h;y++){const f=raw[at++];for(let x=0;x<stride;x++){const a=x>=4?data[y*stride+x-4]:0,c=y?data[(y-1)*stride+x]:0,d=y&&x>=4?data[(y-1)*stride+x-4]:0;let v=0;if(f===1)v=a;if(f===2)v=c;if(f===3)v=Math.floor((a+c)/2);if(f===4){let p=a+c-d,pa=Math.abs(p-a),pb=Math.abs(p-c),pc=Math.abs(p-d);v=pa<=pb&&pa<=pc?a:pb<=pc?c:d;}data[y*stride+x]=(raw[at++]+v)&255;}}return {w,h,data};}
const crcTable=Array.from({length:256},(_,n)=>{for(let i=0;i<8;i++)n=n&1?0xedb88320^(n>>>1):n>>>1;return n>>>0;});
function chunk(t,d){const type=Buffer.from(t),body=Buffer.concat([type,d]);let c=0xffffffff;for(const n of body)c=crcTable[(c^n)&255]^(c>>>8);const h=Buffer.alloc(4),tail=Buffer.alloc(4);h.writeUInt32BE(d.length);tail.writeUInt32BE((c^0xffffffff)>>>0);return Buffer.concat([h,body,tail]);}
function pngWrite(file,im){const hdr=Buffer.alloc(13);hdr.writeUInt32BE(im.w,0);hdr.writeUInt32BE(im.h,4);hdr[8]=8;hdr[9]=6;const raw=Buffer.alloc((im.w*4+1)*im.h);for(let y=0;y<im.h;y++)im.data.copy(raw,y*(im.w*4+1)+1,y*im.w*4,(y+1)*im.w*4);fs.mkdirSync(path.dirname(file),{recursive:true});fs.writeFileSync(file,Buffer.concat([Buffer.from([137,80,78,71,13,10,26,10]),chunk('IHDR',hdr),chunk('IDAT',zlib.deflateSync(raw)),chunk('IEND',Buffer.alloc(0))]));}
function resize(im,w){const data=Buffer.alloc(w*w*4);for(let y=0;y<w;y++)for(let x=0;x<w;x++){const a=(Math.floor(y*im.h/w)*im.w+Math.floor(x*im.w/w))*4;im.data.copy(data,(y*w+x)*4,a,a+4);}return {w,h:w,data};}
function decal(file){const im=pngRead(file);let l=im.w,t=im.h,r=0,b=0;for(let y=0;y<im.h;y++)for(let x=0;x<im.w;x++)if(im.data[(y*im.w+x)*4+3]>64){l=Math.min(l,x);r=Math.max(r,x);t=Math.min(t,y);b=Math.max(b,y);}return {...im,box:[l,t,r,b]};}
let emblem,flames;
function over(im,u,v,col){if(!im||u<0||u>1||v<0||v>1)return col;const [l,t,r,b]=im.box,x=Math.round(l+u*(r-l)),y=Math.round(t+v*(b-t)),i=(y*im.w+x)*4,a=im.data[i+3]/255;return col.map((c,k)=>c*(1-a)+im.data[i+k]*a);}
function rot(p,r,pivot=[0,0,0]){p=p.map((v,i)=>v-pivot[i]);for(let k=2;k>=0;k--){let a=(r?.[k]||0)*(k===1?1:-1)*Math.PI/180;if(!a)continue;let i=(k+1)%3,j=(k+2)%3,c=Math.cos(a),s=Math.sin(a),x=p[i],y=p[j];p[i]=x*c-y*s;p[j]=x*s+y*c;}return p.map((v,i)=>v+pivot[i]);}

function line(z,y,pts,width){for(let i=1;i<pts.length;i++){const [az,ay]=pts[i-1],[bz,by]=pts[i],dz=bz-az,dy=by-ay,t=clamp(((z-az)*dz+(y-ay)*dy)/(dz*dz+dy*dy),0,1);if(Math.hypot(z-az-t*dz,y-ay-t*dy)<width)return true;}return false;}
function digits(z,y,x){let u=(z-1.4)/4.2,v=(9.35-y)/1.45;if(x<0)u=1-u;if(u<0||u>=1||v<0||v>=1)return false;let gx=Math.floor(u*11),gy=Math.floor(v*5),s=['111101101101111','111101101101111','010110010010111'],n=Math.floor(gx/4),ix=gx%4;return ix<3&&n<3&&s[n][gy*3+ix]==='1';}

function normal(face,c,chain){let p={east:[1,0,0],west:[-1,0,0],north:[0,0,-1],south:[0,0,1],up:[0,1,0],down:[0,-1,0]}[face];p=rot(p,c.rotation);for(const n of chain)if(n.rotation)p=rot(p,n.rotation);return p;}
function classify(b,c,chain,type){const names=chain.map(n=>n.name),center=rot(c.origin.map((n,k)=>n+c.size[k]/2),c.rotation,c.pivot);if(type==='uv'){const magazine=names.includes('magazine'),drum=names.includes('mag_extended_3');return {magazine,drum,receiver:names.includes('gun_body')&&!names.includes('grip')};}
 const magazine=center[1]<8&&center[2]>-1.8&&center[2]<4.6;return {magazine,drum:false,receiver:!magazine};}
function magazineMaterial(p,ctx){const [x,y,z]=p,n=ctx.normal||[1,0,0];
 if(ctx.drum){const dx=x-(x<0?-2.875:2.875),dy=y-6.5,r=Math.hypot(dx,dy);let col=[43,54,66];if(r>1.86)col=[101,121,138];
  if(Math.abs(n[2])>.7){if(Math.abs(r-1.62)<.1)col=[44,134,192];if(r<.58)col=[62,95,119];if(Math.abs(dx)<.13&&Math.abs(Math.abs(dy)-1.62)<.22)col=[225,182,52];}
  return col;
 }
 let col=[39,46,54];if(y>6.7)col=[81,104,124];if(Math.abs(n[0])>.7){const rz=z-1.1,ry=y-3.5,r=Math.hypot(rz,ry);if(Math.abs(r-.72)<.075&&Math.abs(rz)>.2&&Math.abs(ry)>.2)col=[196,211,220];if((Math.abs(rz)<.07&&Math.abs(ry)<1)||(Math.abs(ry)<.07&&Math.abs(rz)<1))col=[233,188,50];}return col;
}

function material(p,kind,ctx={}){const [x,y,z]=p,side=Math.abs(x)>.1;
 if(kind==='hunter'){
 if(ctx.magazine)return magazineMaterial(p,ctx); 
 let col=[164,181,194];if(y>10.7)col=[111,128,142];if(z<-12.5||y<6.7)col=[39,46,54];if(z>6&&z<10.5&&y<6.7)col=[42,48,56];if(z>13&&y>6.7&&y<10)col=[177,192,204];
 if(z>-12.2&&z<-8&&y>8.4&&y<9.5)col=[58,119,168];
 if(z>13&&z<16.3&&y>8.5&&y<9.6)col=[65,131,179];
 if(side){if(ctx.receiver&&z>1.05&&z<5.95&&y>7.6&&y<9.7)col=[65,83,102];if(line(z,y,[[-12,9.7],[-8.3,9.7],[-7.3,10.4],[-3.2,10.4],[-2,9.6],[.6,9.6]],.085)||line(z,y,[[.3,10.3],[1.1,10.3],[1.8,10.75],[5.5,10.75],[6.5,10.2],[8.6,10.2]],.08)||line(z,y,[[13,8],[15.1,8],[16.2,8.8],[20.5,8.8]],.09))col=[35,146,217];
 if(ctx.receiver&&digits(z,y,x))col=[231,236,235];
 if(ctx.receiver&&(z>.5&&z<1.1||z>5.9&&z<6.5)&&y>7.8&&y<8.15)col=[226,181,49];
 if(z<-9&&z>-11.8&&y>7.9&&y<8.13&&Math.floor((z+12)*3)%2===0)col=[234,184,42];
 if(z>18.8&&z<20.3&&y>6.4&&y<7.5&&Math.floor((y+z)*4)%3===0)col=[228,181,47];

 }
 return col;
 }
 let col=[45,47,53];if(y>11.7)col=[57,59,65];if(z<-14||y<1.5)col=[32,34,39];
 if((z>-12.9&&z<-8.5&&y>9.05&&y<10.7)||(z>2.1&&z<4.2&&y>9.5&&y<12.2)||(z>13.2&&z<16.1&&y>8.4&&y<11.2)||(z>-.7&&z<4.5&&y>1.3&&y<2.05))col=[77,48,100];
 if(z>7&&z<11.2&&y<6.5&&y>2.1&&Math.floor((z+y)*1.5)%4===0)col=[68,44,85];
 if(side){if(line(z,y,[[-13,12],[-5.4,12],[-4.6,12.5],[10.5,12.5]],.065)||line(z,y,[[12.5,10.6],[15,10.6],[16.4,9.8],[20.8,9.8]],.065))col=[170,141,86];
 if(z>-.65&&z<4.2&&((y>6.7&&y<6.85)||(y>2.1&&y<2.25)))col=[170,141,86];
 if(z>18&&z<19.5&&y>8.3&&y<9.5&&Math.floor((z-18)*6)%3===0)col=[174,145,90];
 if(z>-.5&&z<4.1&&y>2&&y<6.9&&Math.abs(x)>1.1)col=over(emblem,(z+.3)/4.1,(6.7-y)/4.4,col);
 if(z>5&&z<8.6&&y>8.2&&y<11.9)col=over(emblem,(z-5.1)/3.25,(11.8-y)/3.5,col);
 }
 return col;
}
function facePos(face,u,v,c){let [x,y,z]=c.origin,[a,b,d]=c.size;switch(face){case 'north':return [x+a*(1-u),y+b*(1-v),z];case 'south':return [x+a*u,y+b*(1-v),z+d];case 'east':return [x+a,y+b*(1-v),z+d*(1-u)];case 'west':return [x,y+b*(1-v),z+d*u];case 'up':return [x+a*u,y+b,z+d*v];case 'down':return [x+a*u,y,z+d*(1-v)];}}
const lum=(d,i)=>d[i]*.2126+d[i+1]*.7152+d[i+2]*.0722;
function bake(base,skin,type,size,kind){const im=resize(pngRead(`${source}/textures/gun/${type}/${base}.png`),size),original=Buffer.from(im.data),geo=JSON.parse(fs.readFileSync(`${source}/geo_models/gun/${type==='uv'?base+'_geo.json':'lod/'+base+'.json'}`))['minecraft:geometry'][0],sx=size/geo.description.texture_width,sy=size/geo.description.texture_height,bones=new Map(geo.bones.map(b=>[b.name,b])),sum=new Float64Array(size*size*3),weight=new Uint16Array(size*size),protectedMask=new Uint8Array(size*size);let painted=0;
 for(const b of geo.bones){let chain=[],node=b;while(node){chain.push(node);node=bones.get(node.parent);}if(chain.some(n=>/^(lefthand|righthand|hand_pos)$/i.test(n.name)))continue;const protect=chain.some(n=>/^bullet(?:_|$)|^head\d*$/i.test(n.name));for(const c of b.cubes||[]){if(!c.uv||Array.isArray(c.uv))continue;for(const [face,uv]of Object.entries(c.uv)){if(!uv.uv_size)continue;const [u0,v0]=uv.uv,[du,dv]=uv.uv_size;if(!du||!dv)continue;let x0=clamp(Math.floor(Math.min(u0,u0+du)*sx),0,size),x1=clamp(Math.ceil(Math.max(u0,u0+du)*sx),0,size),y0=clamp(Math.floor(Math.min(v0,v0+dv)*sy),0,size),y1=clamp(Math.ceil(Math.max(v0,v0+dv)*sy),0,size);let total=0,count=0;for(let y=y0;y<y1;y++)for(let x=x0;x<x1;x++){let i=(y*size+x)*4;if(original[i+3]){total+=lum(original,i);count++;}}const mean=total/Math.max(count,1);for(let y=y0;y<y1;y++)for(let x=x0;x<x1;x++){const idx=y*size+x,i=idx*4;if(!original[i+3])continue;if(protect){protectedMask[idx]=1;continue;}let u=((x+.5)/sx-u0)/du,v=((y+.5)/sy-v0)/dv;if(u<0||u>1||v<0||v>1)continue;let p=facePos(face,u,v,c);if(!p)continue;p=rot(p,c.rotation,c.pivot||[0,0,0]);for(const n of chain)if(n.rotation)p=rot(p,n.rotation,n.pivot);const ctx=classify(b,c,chain,type);ctx.normal=normal(face,c,chain);const col=material(p,kind,ctx),l=lum(original,i),shade=l<5?l/22:clamp(Math.sqrt(l/Math.max(mean,16)),.30,1.48);for(let k=0;k<3;k++)sum[idx*3+k]+=clamp(col[k]*shade);weight[idx]++;}}}}
 for(let idx=0;idx<size*size;idx++){let i=idx*4;if(!original[i+3]||protectedMask[idx])continue;if(weight[idx]){for(let k=0;k<3;k++)im.data[i+k]=Math.round(sum[idx*3+k]/weight[idx]);painted++;}else{let l=lum(original,i),col=kind==='hunter'?[164,181,194]:[45,47,53],shade=l<5?l/22:clamp(Math.sqrt(l/85),.3,1.4);for(let k=0;k<3;k++)im.data[i+k]=Math.round(clamp(col[k]*shade));}}
 pngWrite(`${dest}/textures/gun/${type}/${skin}.png`,im);console.log(skin,type,size,'mapped opaque pixels',painted);return {im,geo};}

function icon(base,skin,kind){const im=pngRead(String(source)+'/textures/gun/slot/'+base+'.png');for(let y=0;y<im.h;y++)for(let x=0;x<im.w;x++){let i=(y*im.w+x)*4;if(!im.data[i+3])continue;const l=lum(im.data,i),z=(kind==='hunter'?-16:-23)+x*(kind==='hunter'?38:45)/63,center=20+x*.13,wy=(kind==='hunter'?10:11)-(y-center)*.42;let col=material([2,wy,z],kind);let shade=l<4?l/18:clamp(Math.sqrt(l/105),.3,1.45);for(let k=0;k<3;k++)im.data[i+k]=Math.round(clamp(col[k]*shade));}pngWrite(dest+'/textures/gun/slot/'+skin+'.png',im);}
function jsonc(text){return JSON.parse(text.replace(/("(?:\\.|[^"\\])*")|\/\/[^\r\n]*|\/\*[\s\S]*?\*\//g,(m,s)=>s||''));}
function display(base,skin){const data=jsonc(fs.readFileSync(`${source}/display/guns/${base}_display.json`,'utf8'));data.texture=`tacz_morelevel:gun/uv/${skin}`;data.lod.texture=`tacz_morelevel:gun/lod/${skin}`;data.slot=`tacz_morelevel:gun/slot/${skin}`;fs.mkdirSync(`${dest}/display/guns`,{recursive:true});fs.writeFileSync(`${dest}/display/guns/${skin}_display.json`,JSON.stringify(data,null,2)+'\n');let index=`src/main/resources/data/tacz/index/guns/${skin}.json`,raw=fs.readFileSync(index,'utf8');const old=`"display": "tacz:${base}_display"`,newref=`"display": "tacz_morelevel:${skin}_display"`;if(!raw.includes(old)&&!raw.includes(newref))throw Error('Unexpected display '+index);fs.writeFileSync(index,raw.replace(old,newref));}
function preview(data,file){const {geo}=data,w=1000,h=400,rgba=Buffer.alloc(w*h*4),depth=new Float32Array(w*h).fill(-1e9),map=new Map(geo.bones.map(b=>[b.name,b]));for(let i=0;i<w*h;i++){rgba[i*4]=59;rgba[i*4+1]=61;rgba[i*4+2]=65;rgba[i*4+3]=255;}for(const b of geo.bones){let chain=[],n=b;while(n){chain.push(n);n=map.get(n.parent);}if(chain.some(n=>/^(?:lefthand|righthand|hand_pos|bullet(?:_.*)?|additional_.*|mag_extended_.*|sight_folded|ar_stock_adapter)$/i.test(n.name)))continue;for(const c of b.cubes||[])for(const face of ['east','west']){if(!c.uv?.[face])continue;let pts=[[0,0],[1,0],[1,1],[0,1]].map(([u,v])=>{let p=rot(facePos(face,u,v,c),c.rotation,c.pivot);for(const n of chain)if(n.rotation)p=rot(p,n.rotation,n.pivot);return p;});let z0=Math.min(...pts.map(p=>p[2])),z1=Math.max(...pts.map(p=>p[2])),y0=Math.min(...pts.map(p=>p[1])),y1=Math.max(...pts.map(p=>p[1]));let scale=19,offset=465;for(let py=Math.max(0,Math.floor(310-y1*scale));py<Math.min(h,Math.ceil(310-y0*scale));py++)for(let px=Math.max(0,Math.floor(z0*scale+offset));px<Math.min(w,Math.ceil(z1*scale+offset));px++){let z=(px+.5-offset)/scale,y=(310-py-.5)/scale,az=pts[1][2]-pts[0][2],ay=pts[1][1]-pts[0][1],bz=pts[3][2]-pts[0][2],by=pts[3][1]-pts[0][1],det=az*by-ay*bz;if(Math.abs(det)<1e-8)continue;let u=((z-pts[0][2])*by-(y-pts[0][1])*bz)/det,v=(az*(y-pts[0][1])-ay*(z-pts[0][2]))/det;if(u<0||u>1||v<0||v>1)continue;const uv=c.uv[face],im=data.im,tx=clamp(Math.floor((uv.uv[0]+u*uv.uv_size[0])*im.w/geo.description.texture_width),0,im.w-1),ty=clamp(Math.floor((uv.uv[1]+v*uv.uv_size[1])*im.h/geo.description.texture_height),0,im.h-1),src=(ty*im.w+tx)*4,idx=py*w+px,d=pts[0][0]+u*(pts[1][0]-pts[0][0])+v*(pts[3][0]-pts[0][0]);if(d>depth[idx]&&im.data[src+3]){depth[idx]=d;im.data.copy(rgba,idx*4,src,src+4);}}}}pngWrite(file,{w,h,data:rgba});}


const skin='hk416d_annihilator';for(const typ of ['uv','lod']){const f=dest+'/textures/gun/'+typ+'/'+skin+'.png',backup=outdir+'/before/'+typ+'/'+skin+'.png';fs.mkdirSync(path.dirname(backup),{recursive:true});if(!fs.existsSync(backup))fs.copyFileSync(f,backup);}
bake('hk416a5',skin,'uv',2048,'hunter');bake('hk416a5',skin,'lod',1024,'hunter');
