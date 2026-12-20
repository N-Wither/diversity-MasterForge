const z=require('node:zlib')
function decode(bytes){
 const w=bytes.readUInt32BE(16)*4,h=bytes.readUInt32BE(20)
 if(bytes[24]!==8||bytes[25]!==6||bytes[28]!==0)throw Error('RGBA8 required')
 let blocks=[]
 for(let pos=8;pos<bytes.length;){
   let len=bytes.readUInt32BE(pos)
   if(bytes.toString('ascii',pos+4,pos+8)==='IDAT')blocks.push(bytes.subarray(pos+8,pos+8+len))
   pos+=len+12
 }
 let src=z.inflateSync(Buffer.concat(blocks)),result=Buffer.alloc(w*h)
 for(let y=0;y<h;y++){
   let filter=src[y*(w+1)]
   if(filter>4)throw Error('PNG filter '+filter)
   for(let x=0;x<w;x++){
     let k=y*w+x,a=x<4?0:result[k-4],b=result[k-w]||0,c=x<4?0:result[k-w-4]||0
     let p=a+b-c,da=Math.abs(p-a),db=Math.abs(p-b),dc=Math.abs(p-c)
     let pred=da<=db&&da<=dc?a:db<=dc?b:c
     result[k]=src[y*(w+1)+1+x]+[0,a,b,(a+b)>>1,pred][filter]
   }
 }
 return result
}
module.exports=decode
