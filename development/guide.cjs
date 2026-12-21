// Convert chapter sources into a native DiversityCore book.
const fs=require('node:fs')
const assets='src/main/resources/assets/masterforge/',book=assets+'books/workshop/'
const data='src/main/resources/data/masterforge/'
const read=p=>JSON.parse(fs.readFileSync(p,'utf8'))
const write=(p,o)=>fs.writeFileSync(p,JSON.stringify(o,null,2)+'\n')
const ids={}
for(const file of fs.readdirSync(data+'recipe',{recursive:true}).filter(p=>p.endsWith('.json')).sort()){
 const r=read(data+'recipe/'+file)
 if(!['minecraft:crafting_shaped','minecraft:crafting_shapeless'].includes(r.type)||!r.result?.id)continue
 ids[r.result.id]??='masterforge:'+file.slice(0,-5).replaceAll('\\','/')
}
const stats={},translations={zh_cn:{},en_us:{}}
const source=fs.readFileSync('src/main/java/community/masterforge/tool/Material.java','utf8')
for(const [,id,numbers] of source.matchAll(/new Material\("(\w+)", ([\d.Ff, -]+), ToolMaterial\./g))
 stats[id]=numbers.split(',').map(parseFloat)
function describe(id,values,elements){
 if(!values)throw Error('Missing stats: '+id)
 const [life,speed,attack,mult,handle,extra]=values
 if(!life)return
 const key='book.masterforge.generated.stats.'+id
 translations.zh_cn[key]='工具头耐久 '+life+'　挖掘速度 '+speed+'　攻击 '+attack+'\n手柄耐久倍率 ×'+mult+'　手柄耐久加成 '+handle+'\n绑定件耐久加成 '+extra
 translations.en_us[key]='Head durability '+life+' · Mining speed '+speed+' · Attack '+attack+'\nHandle durability ×'+mult+' · Handle bonus '+handle+'\nBinding durability bonus '+extra
 elements.push({type:'note',text:'@'+key})
}
const chapters=[]
for(const section of read(book+'index.json')){
 const entries=[]
 for(const entry of read(book+section.data)){
  const p=read(book+entry.data)
  const title=p.title||(p.upgrade?'modifier':p.material?'material':'item')+'.masterforge.'+(p.upgrade||p.material||p.tool)
  const elements=[]
  if(p.text&&!p.layers)elements.push({type:'text',text:'@'+p.text})
  if(p.material)describe(p.material,stats[p.material],elements)
  for(const layer of p.layers||[]){
   elements.push({type:'heading',text:'@'+layer.title},{type:'text',text:layer.rows.join('\n')})
   for(const [symbol,reference] of Object.entries(layer.palette))
    if(layer.rows.some(row=>row.includes(symbol)))elements.push({type:'item',reference,text:symbol})
  }
  const items=new Set([...(p.items||[]),...(p.layers||[]).flatMap(l=>Object.values(l.palette))])
  for(const item of items)if(ids[item])elements.push({type:'recipe_view',reference:ids[item]})
  if(elements.length)entries.push({id:'masterforge:'+entry.name,title:'@'+title,pages:[{elements}]})
 }
 if(entries.length)chapters.push({id:'masterforge:section_'+section.name,title:'@'+section.title,entries})
}
const entries=[],dir=data+'masterforge/tool_material/'
for(const file of fs.readdirSync(dir).filter(n=>n.endsWith('.json')).sort()){
 const m=read(dir+file),id=file.slice(0,-5),elements=[]
 for(const reference of [m.ingredient].flat())elements.push({type:'item',reference})
 describe(id,[m.head_durability,m.speed,m.attack,m.handle_multiplier,m.handle_durability,m.extra_durability],elements)
 for(const trait of m.traits)elements.push({type:'text',text:trait.name+' · '+trait.description})
 entries.push({id:'masterforge:pack_'+id,title:'@material.masterforge.'+id,pages:[{elements}]})
}
chapters.push({id:'masterforge:section_pack_materials',title:'@book.masterforge.pack_materials',entries})
for(const [lang,strings] of Object.entries(translations)){
 const file=assets+'lang/'+lang+'.json'
 const raw=fs.readFileSync(file,'utf8').replace(/^  "book\.masterforge\.generated\..*\r?\n/gm,'')
 fs.writeFileSync(file,raw.replace('{',JSON.stringify(strings,null,2).slice(0,-2)+','))
}
fs.mkdirSync(data+'diversitycore/books',{recursive:true})
write(data+'diversitycore/books/workshop.json',{schema:1,title:'@book.masterforge.workshop.title',icon:'diversitycore:guidebook',cover:'masterforge:textures/item/workshop_guide.png',layout:{sidebar:true,width:520,height:340},chapters})
console.log('Core entries',chapters.flatMap(c=>c.entries).length)
