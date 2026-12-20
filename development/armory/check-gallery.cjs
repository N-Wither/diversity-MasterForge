// Check rendered GUI palettes in the gallery, including the transparent slot color.
const fs=require('node:fs'),decode=require('./decode.cjs')
const assert=require('node:assert/strict')
let total=0,fail=[]
for(const [page,cols,count] of [[0,11,55],[1,11,55],[2,16,16],[3,8,21],[4,8,23],[5,8,32]]){
 const bytes=fs.readFileSync('build/foundry-smoke/client/armory-'+page+'.png')
 const w=bytes.readUInt32BE(16),h=bytes.readUInt32BE(20),img=decode(bytes)
 const at=(x,y)=>img.readUInt32BE((y*w+x)*4)>>>8
 const slot=0x2a3040
 const top=page===2?h-Math.floor(w/11):0
 let row=top
 while(row<h && at(Math.floor(w/cols/2),row)!==slot)row++
 assert(row<h,'No slot background on page '+page)
 const runs=[]
 for(let x=0;x<w;x++){
  if(at(x,row)!==slot)continue
  let left=x
  while(x<w&&at(x,row)===slot)x++
  runs.push([left,x])
 }
 assert.equal(runs.length,cols,'slot count page '+page)
 let max=0
 for(let n=0;n<count;n++){
  const [a,b]=runs[n%cols],size=b-a
  const y0=row+Math.floor(n/cols)*(runs[1][0]-runs[0][0])
  const palette=new Set()
  for(let y=y0;y<y0+size;y++)for(let x=a;x<b;x++)palette.add(at(x,y))
  if(palette.size>16)fail.push([page,n,palette.size])
  max=Math.max(max,palette.size)
  total++
 }
 console.log({page,count,max})
}
assert.equal(fail.length,0,JSON.stringify(fail.slice(0,10)))
console.log(total+' GUI icons passed')

// Pixel pairs over dark/light backgrounds isolate actual blending from tint changes.
const png=fs.readFileSync("build/foundry-smoke/client/armory-14.png")
const data=decode(png)
const w=png.readUInt32BE(16),h=png.readUInt32BE(20)
let step=0
while(step<w && (data.readUInt32BE((w*(h-4)+step)*4)>>>8)===0x181818)step++
assert(step>0&&step%76===0,'Missing paired material swatches')
const scale=step/76
for(let i of [0,2]){
 let count=0,solid=0
 for(let y=0;y<16;y++)for(let x=0;x<16;x++){
  const a=(w*(h-(68-4*y)*scale)+(80*i+8+4*x)*scale)*4
  const c=data.readUInt32BE(a)>>>8, b=data.readUInt32BE(a+80*scale*4)>>>8
  if(c===0x181818)continue
  if(c!==b)count++;else solid++
 }
 assert(count>0 && solid>0,'Expected a translucent body and opaque edges')
 console.log(i===0?'Ice':'Slime',{translucent:count,opaque:solid})
}
