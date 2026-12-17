const http=require('node:http'), https=require('node:https'), fs=require('node:fs')
const {randomBytes,randomInt}=require('node:crypto')
const rooms=new Map()
function game({action,code,token,hit},now=Date.now()){
  for(const [id,r] of rooms) if(now-r.created>300000) rooms.delete(id)
  if(action==='create'){
    do code=String(randomInt(100000,1000000)); while(rooms.has(code))
    rooms.set(code,{created:now,players:[]})
  }
  const r=rooms.get(code)
  if(!r) throw Error('Room missing or expired')
  if(['join','create'].includes(action)){
    if(r.players.length===2) throw Error('Room full')
    token=randomBytes(16).toString('hex')
    r.players.push({token,score:0,hp:3,ready:0,last:0})
    if(r.players.length===2) r.start=now+4000
  }
  const side=r.players.findIndex(p=>p.token===token)
  if(side<0) throw Error('Invalid player')
  const me=r.players[side], other=r.players[1-side]
  const elapsed=now-r.start
  if(action==='fire' && elapsed>=0 && elapsed<60000 && now>=me.ready && now-me.last>=200){
    me.last=now
    if(hit===true && now>=other.ready && --other.hp===0){
      me.score++
      other.hp=3
      other.ready=now+3000
    }
  }
  return {code,token,side,elapsed,score:me.score,rival:other?.score,hp:me.hp,down:Math.max(0,me.ready-now)}
}
module.exports=game
if(require.main===module){
  const page=fs.readFileSync('index.html')
  function handle(req,res){
    res.setHeader('Cache-Control','no-store')
    if(req.url==='/'){
      res.setHeader('Content-Type','text/html; charset=utf-8')
      return res.end(page)
    }
    if(req.url!=='/match'||req.method!=='POST'||req.headers['content-type']!=='application/json'){
      res.writeHead(404);return res.end()
    }
    let data=''
    req.on('data',d=>{data+=d;if(data.length>1024)req.destroy()})
    req.on('end',()=>{
      res.setHeader('Content-Type','application/json')
      try{res.end(JSON.stringify(game(JSON.parse(data))))}
      catch(e){res.end(JSON.stringify({error:e.message}))}
    })
  }
  http.createServer(handle).listen(8080,'127.0.0.1')
  console.log('Desktop http://127.0.0.1:8080')
  if(fs.existsSync('key.pem') && fs.existsSync('cert.pem')){
    https.createServer({key:fs.readFileSync('key.pem'),cert:fs.readFileSync('cert.pem')},handle).listen(8443,'0.0.0.0')
    for(const i of Object.values(require('node:os').networkInterfaces()).flat())
      if(!i.internal&&i.family==='IPv4')console.log('Phone https://'+i.address+':8443')
  }
}
