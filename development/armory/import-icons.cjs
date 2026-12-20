const fs=require('node:fs'),z=require('node:zlib'),decode=require('./decode.cjs')
const dir='src/main/resources/assets/masterforge/textures/item/'
function int(n){let b=Buffer.alloc(4);b.writeUInt32BE(n);return b}
function chunk(t,b){let data=Buffer.concat([Buffer.from(t),b]);return Buffer.concat([int(b.length),data,int(z.crc32(data))])}
function png(path,w,h,fn){
 let d=Buffer.alloc((w*4+1)*h)
 for(let y=0;y<h;y++)for(let x=0;x<w;x++){let c=fn(x,y);if(c)d.set([...c,255],y*(w*4+1)+1+x*4)}
 fs.writeFileSync(path+'.png',Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([int(w),int(h),Buffer.from([8,6,0,0,0])])),chunk('IDAT',z.deflateSync(d)),chunk('IEND',Buffer.alloc(0))]))
}


// Import small square RGBA sprites. Keep existing compliant artwork byte-for-byte.
for(let file of fs.readdirSync(dir).filter(name=>name.endsWith('.png'))){
 const source=fs.readFileSync(dir+file),w=source.readUInt32BE(16)
 if(source[25]!==6||![8,16,32].includes(w)||w!==source.readUInt32BE(20))continue
 const raw=decode(source),colors=new Set()
 for(let k=0;k<raw.length;k+=4)colors.add(raw.readUInt32BE(k))
 if(w===16&&colors.size<=16)continue
 const pixels=Array.from({length:256},(_,k)=>{
   const i=Math.floor(k%16*w/16)+w*Math.floor((k>>4)*w/16)
   const group=(w===32?[0,1,w,w+1]:[0]).map(d=>[...raw.subarray((i+d)*4,(i+d)*4+4)]).filter(p=>p[3]>120)
   if(group.length<(w===32?2:1))return null
   return [0,1,2].map(c=>Math.min(255,Math.round(group.reduce((a,v)=>a+v[c],0)/group.length*1.14+5)))
 })
 // Median cut with extra weight for high-contrast clusters.
 let bins=[pixels.filter(Boolean)]
 for(let n=1;n<15;n++){
   let best=0,axis,which
   bins.forEach((b,i)=>{
    for(let c=0;c<3;c++){
     const vals=b.map(p=>p[c]),score=(Math.max(...vals)-Math.min(...vals))*Math.sqrt(b.length)
     if(score>best){best=score;which=i;axis=c}
    }
   })
   if(!best)break
   const b=bins[which].sort((a,b)=>a[axis]-b[axis])
   bins.push(b.splice(b.length>>1))
 }
 for(const b of bins){
   const mean=[0,1,2].map(c=>Math.round(b.reduce((a,p)=>a+p[c],0)/b.length))
   b.forEach(p=>p.splice(0,3,...mean))
 }
 console.log(file)
 png(dir+file.slice(0,-4),16,16,(x,y)=>pixels[y*16+x])
}
