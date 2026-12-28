// Run with Node.js 22+. Verify the actual shipped resources, without rewriting them.
const fs = require('node:fs')
const { createHash } = require('node:crypto')
const assert = require('node:assert/strict')
const root = 'src/main/resources/assets/masterforge/'
const read = file => JSON.parse(fs.readFileSync(root+file,'utf8'))
const ref = id => id.replace(/^masterforge:/,'')
const types = [...fs.readFileSync('src/main/java/community/masterforge/tool/ToolType.java','utf8')
  .matchAll(/^    [A-Z_]+\("([a-z_]+)"/gm)].map(m => m[1])
types.push('forged_helmet','forged_chestplate','forged_leggings','forged_boots')
assert.equal(types.length,23, 'Expected 19 tools and 4 armor pieces')
const models = new Set(), textures = new Set()
function inspect(tree) {
  if(!tree || typeof tree !== 'object') return
  if(tree.type==='minecraft:model') {
    const name=ref(tree.model)
    assert(!name.includes('/held_'), name)
    const model=read('models/'+name+'.json')
    for(const value of Object.values(model.textures))if(value.startsWith('masterforge:'))textures.add(ref(value))
    if(model.loader === 'masterforge:palette_item') {
      const layers = Object.keys(model.textures).filter(key=>key.startsWith('layer'))
      assert(layers.length > 0 && layers.length <= 5, name)
      assert.equal(tree.tints.length, 5*layers.length, name)
      for (const [i,key] of layers.entries()) {
        const file = ref(model.textures[key])
        assert(!file.includes('/armory/') && !file.includes('/material_parts/'),file)
        const png = fs.readFileSync(root+'textures/'+file+'.png')
        assert.equal(png.readUInt32BE(16),16,file)
        assert.equal(png.readUInt32BE(20),16,file)
        for(let shade=0;shade<5;shade++) assert.equal(tree.tints[5*i+shade].shade,shade,name)
      }
      models.add(name)
      return
    }
    if(name.endsWith('_compact')){
      assert(tree.tints.length>=2)
      for(let i=0;i<tree.tints.length;i++)
        assert(fs.existsSync(root+'textures/'+ref(model.textures['layer'+i])+'.png'))
      models.add(name)
      return
    }
    assert(model.elements.length,name)
    // Four material layers with three independent tones each, one shared outline,
    // one wear color, one glow color, and transparent background.
    const layers=new Set(tree.tints.filter(t=>t.type==='masterforge:tool_material').map(t=>t.layer))
    assert(layers.size*3+4<=16,name)
    for(const layer of layers){
      const zones=new Set(tree.tints.filter(t=>t.layer===layer).map(t=>layer===2?2:t.zone))
      assert.equal(zones.size,1,name)
    }
    models.add(name)
    for(const element of model.elements) {
      for(let i=0;i<3;i++) assert(element.from[i]<element.to[i],name+' inverted cuboid')
      for(const face of Object.values(element.faces)) {
        const texture=ref(model.textures[face.texture.substring(1)])
        const tint=tree.tints[face.tintindex]
        assert(tint,name+' missing tint '+face.tintindex)
        if(tint.type==='masterforge:tool_material') {
          assert(tint.layer>=0 && tint.layer<4 && tint.mask>=0 && tint.mask<16)
        }
        assert(face.uv.every(x=>x>=0 && x<=16),name+' UV')

      }
    }
    return
  }
  Object.values(tree).forEach(inspect)
}
for(const type of types) {
  const item=read('items/'+type+'.json')
  assert.equal(item.model.property,'masterforge:broken_tool')
  inspect(item.model)
  for(const suffix of ['','_broken']) assert(models.has((type.startsWith('forged_')?'item/armory/':'item/')+type+suffix),type)
  if(type.endsWith('bow')) for(let n=0;n<3;n++)assert(models.has('item/'+type+'_draw_'+n))
}
for(const f of fs.readdirSync(root+'items/pack_part')) inspect(read('items/pack_part/'+f))
for(const file of fs.readdirSync(root+'models/item/armory')) {
  if(file.startsWith('forged_')) assert(models.has('item/armory/'+file.replace(/\.json$/,'')),'Unreferenced model '+file)
}
for(const file of fs.readdirSync(root+'textures/item/armory')) {
  if(file.startsWith('forged_')) assert(textures.has('item/armory/'+file.replace(/\.png$/,'')),'Unreferenced texture '+file)
}
const decode=require('./decode.cjs')
let checked=0,over=[]
function validate(file,w=16,h=16){
 const png=fs.readFileSync(root+'textures/'+file)
 assert.equal(png.readUInt32BE(16),w,file)
 assert.equal(png.readUInt32BE(20),h,file)
 checked++
 if(png[25]===3 && png[24]<=4)return
 const data=decode(png),colors=new Set()
 for(let i=0;i<data.length;i+=4)colors.add(data.readUInt32BE(i))
 if(colors.size<=16)return
 // Only the original pig iron ingot artwork uses an extended palette.
 if(file==='item/pigiron_ingot.png' &&
    createHash('sha256').update(png).digest('hex')==='c9e1222acfaa034d752dfc2c7932c526c54aae2e179db3d071dca25e21019713')return
 over.push(file)
}
for(const file of fs.readdirSync(root+'textures/item'))
 if(file.endsWith('.png'))validate('item/'+file)
for(const key of ['armory','workshop_molds'])
 for(const f of fs.readdirSync(root+'textures/item/'+key,{recursive:true}))
  if(f.endsWith('.png'))validate('item/'+key+'/'+f)
for(const type of ['humanoid','humanoid_baby','humanoid_leggings'])
 for(const key of ['core','plate','trim'])validate('entity/equipment/'+type+'/forged_'+key+'.png',64,32)
console.log({checked,over:over.length,examples:over.slice(0,3)})
assert.equal(over.length,0)
const palettes=fs.readdirSync(root+'armory/materials')
for(const file of palettes) {
  const p=read('armory/materials/'+file)
  for(const key of ['base','edge','highlight','shadow']) assert.match(p[key],/^#[0-9a-fA-F]{6}$/)
}
console.log('Armory OK', {items:types.length,models:models.size,textures:textures.size,palettes:palettes.length})
