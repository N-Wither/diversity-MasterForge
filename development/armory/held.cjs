// A continuous blade in hand. Keep both resource packs on the same geometry.
module.exports=function held(out,json,name,suffix,fallback,classic){
 const width={cleaver:3.6,broadsword:2.5,longsword:1.85,rapier:.85}[name]
 if(!width)return fallback
 const tints=[],elements=[]
 function box(x,y,w,h,depth,layer,tone){
  const tintindex=tints.length
  tints.push({type:'masterforge:tool_material',layer,mask:(classic?[0,1,0,8]:[0,4,8,12])[tone],zone:layer===0?1:layer===2?2:3})
  const faces={}
  for(const side of ['north','south','east','west','up','down'])
   faces[side]={texture:'#ink',uv:[0,0,16,16],tintindex}
  elements.push({from:[x,y,8-depth],to:[x+w,y+h,8+depth],faces})
 }
 const cleaver=name==='cleaver',length=suffix?3:name==='longsword'?13:11
 box(7.47,.5,1.06,.75,.5,cleaver?3:1,2)
 for(let i=0;i<6;i++)box(7.6,1.25+i*.5,.8,.5,.4,0,i%2?2:1)
 const guard=name==='rapier'?2.6:cleaver?5.5:4.5
 box(8-guard/2,4.25,guard,.75,.52,1,2)
 box(7.35,4.1,1.3,1.15,.57,1,3)
 const left=8-width/2,edge=width*(cleaver?.16:.21)
 box(left,5,edge,length,.18,2,3)
 box(left+edge,5,width*.5-edge,length,.25,2,2)
 box(8,5,width*.5-edge,length,.25,2,1)
 box(8+width*.5-edge,5,edge,length,.18,2,cleaver?1:3)
 if(!suffix){
  if(cleaver)box(left+.6,5+length,width-.6,.45,.18,2,3)
  else for(let i=0;i<3;i++){
   const w=width*(3-i)/4
   box(8-w/2,5+length+i*.5,w,.5,.18,2,i===2?3:2)
  }
 }
 const id='armory/held_'+name+suffix
 const first={rotation:[0,-48,-14],translation:[0,2,0],scale:[.79,.79,.79]}
 const third={rotation:[0,90,0],translation:[0,4,0],scale:[.95,.95,.95]}
 json(out+id,{textures:{ink:'masterforge:item/armory/ink',particle:'#ink'},elements,
  display:{firstperson_righthand:first,firstperson_lefthand:first,thirdperson_righthand:third,thirdperson_lefthand:third}})
 return {type:'minecraft:select',property:'minecraft:display_context',cases:[{
  when:['firstperson_righthand','firstperson_lefthand','thirdperson_righthand','thirdperson_lefthand'],
  model:{type:'minecraft:model',model:'masterforge:item/'+id,tints}}],fallback}
}
