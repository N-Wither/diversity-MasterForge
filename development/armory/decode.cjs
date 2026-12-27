const z=require('node:zlib')
function decode(bytes){
 const indexed=bytes[25]===3,stride=indexed?1:4
 const w=bytes.readUInt32BE(16)*stride,h=bytes.readUInt32BE(20)
 if(bytes[24]!==8||(!indexed&&bytes[25]!==6)||bytes[28]!==0)throw Error('RGBA8 or indexed8 required')
 let blocks=[],palette,alpha
 for(let pos=8;pos<bytes.length;){
   let len=bytes.readUInt32BE(pos)
   const type=bytes.toString('ascii',pos+4,pos+8),data=bytes.subarray(pos+8,pos+8+len)
   if(type==='IDAT')blocks.push(data)
   if(type==='PLTE')palette=data
   if(type==='tRNS')alpha=data
   pos+=len+12
 }
 let src=z.inflateSync(Buffer.concat(blocks)),result=Buffer.alloc(w*h)
 for(let y=0;y<h;y++){
   let filter=src[y*(w+1)]
   if(filter>4)throw Error('PNG filter '+filter)
   for(let x=0;x<w;x++){
     let k=y*w+x,a=x<stride?0:result[k-stride],b=result[k-w]||0,c=x<stride?0:result[k-w-stride]||0
     let p=a+b-c,da=Math.abs(p-a),db=Math.abs(p-b),dc=Math.abs(p-c)
     let pred=da<=db&&da<=dc?a:db<=dc?b:c
     result[k]=src[y*(w+1)+1+x]+[0,a,b,(a+b)>>1,pred][filter]
   }
 }
 if(!indexed)return result
 const rgba=Buffer.alloc(result.length*4)
 for(const [i,index] of result.entries()){
   if(!palette||index*3+3>palette.length)throw Error('Invalid PNG palette index '+index)
   palette.copy(rgba,i*4,index*3,index*3+3)
   rgba[i*4+3]=alpha?.[index]??255
 }
 return rgba
}
module.exports=decode
