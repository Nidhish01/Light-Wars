const test=require('node:test'),assert=require('node:assert/strict'),game=require('./server')
test('duel lifecycle',()=>{
 const a=game({action:'create'},10000)
 const b=game({action:'join',code:a.code},10000)
 assert.throws(()=>game({action:'join',code:a.code},10001))
 const fire=t=>game({...a,action:'fire',hit:true},t)
 fire(11000);fire(14000);fire(14001);fire(14500)
 assert.equal(game(b,14600).hp,1)
 assert.equal(fire(15000).score,1)
 assert.equal(game(b,15500).down,2500)
 fire(16000)
 assert.equal(game(b,18000).hp,3)
 fire(18100);fire(74100)
 assert.equal(game(b,74200).hp,2)
})
test('solo practice starts without camera and scores a tap',async()=>{
 const vm=require('node:vm'),elements={}
 const ctx=new Proxy({},{get:()=>()=>{}})
 const el=()=>({getContext:()=>ctx})
 const doc={createElement:el,querySelector:k=>elements[k]??=el()}
 const scope={document:doc,innerWidth:390,innerHeight:800,performance:{now:()=>100},addEventListener(){},requestAnimationFrame(){},clearTimeout}
 const run=s=>vm.runInNewContext(s,scope)
 run(require('fs').readFileSync('index.html','utf8').split('<script>')[1].split('</script>')[0])
 await run("begin('solo')")
 run('frame(100); shoot(drones[0].x,drones[0].y)')
 assert.equal(run('score'),1)
 run('frame(46000)')
 assert.equal(elements.section.hidden,false)
})
