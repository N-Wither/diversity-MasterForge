const fs=require('node:fs')
// Reuse the uncharged geometry and all wear layers. Only the hand transforms move.
module.exports=function bowModel(out,refs,json){
 const entries=[.01,.65,.9].map((threshold,k)=>({threshold,model:refs['_draw_'+k]}))
 for(const [threshold,angle] of [[2,9],[3,-3]]){
   const model=structuredClone(refs[''])
   function change(tree){
     if(!tree||typeof tree!=='object')return
     if(tree.type!=='minecraft:model')return Object.values(tree).forEach(change)
     const name=tree.model.replace('masterforge:item/','')
     const original=JSON.parse(fs.readFileSync(out+name+'.json'))
     const suffix='_release_'+threshold
     for(const [view,transform] of Object.entries(original.display)){
       if(!view.includes('hand'))continue
       const strength=view.startsWith('first')?1:.6
       transform.rotation??=[0,0,0]
       transform.translation??=[0,0,0]
       transform.rotation[0]+=angle*strength
       transform.translation[2]+=angle*.12*strength
     }
     json(out+name+suffix,original)
     tree.model+=suffix
   }
   change(model)
   entries.push({threshold,model})
 }
 return {type:'minecraft:range_dispatch',property:'masterforge:bow_draw',fallback:refs[''],entries}
}
