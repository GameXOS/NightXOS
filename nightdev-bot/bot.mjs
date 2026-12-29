// NightDEV Telegram AI, Node 22+
const token=process.env.TELEGRAM_BOT_TOKEN;
const key=process.env.OPENAI_API_KEY;
const model=process.env.OPENAI_MODEL;
if(!token||!key||!model) throw Error("Missing bot configuration");
const tg=async(method,body={})=>{
 const r=await fetch("https://api.telegram.org/bot"+token+"/"+method,{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify(body)});
 const j=await r.json(); if(!j.ok) throw Error("Telegram request failed: "+method); return j.result;
};
const me=await tg("getMe");
if(me.username.toLowerCase()!=="nightdevbotbot") throw Error("Unexpected bot identity");
let offset=0,last=0;
while(true){
 try{
 const updates=await tg("getUpdates",{offset,timeout:25,allowed_updates:["message"]});
 for(const u of updates){
 offset=u.update_id+1;
 const m=u.message;
 if(!m||m.from?.is_bot||m.chat?.username?.toLowerCase()!=="gamexoschat"||!m.text)continue;
 const addressed=/^\/ask(?:@NightDEVBOTBOT)?(?:\s|$)/i.test(m.text)||m.text.toLowerCase().includes("@nightdevbotbot")||m.reply_to_message?.from?.id===me.id;
 if(!addressed||Date.now()-last<15000)continue;
 last=Date.now();
 try{
 const r=await fetch("https://api.openai.com/v1/responses",{method:"POST",headers:{Authorization:"Bearer "+key,"Content-Type":"application/json"},body:JSON.stringify({model,store:false,max_output_tokens:300,instructions:"You are NightDEV AI, a helpful group assistant. Reply in the user's language. Keep replies age appropriate and concise. Do not request private information.",input:m.text.slice(0,2000)})});
 if(!r.ok)throw Error("AI request failed");
 const j=await r.json();
 const answer=j.output?.flatMap(x=>x.content||[]).filter(x=>x.type==="output_text").map(x=>x.text).join("\n");
 if(answer)await tg("sendMessage",{chat_id:m.chat.id,text:answer.slice(0,4000),reply_parameters:{message_id:m.message_id}});
 }catch{await tg("sendMessage",{chat_id:m.chat.id,text:"AI temporarily unavailable."});}
 }
 }catch{console.error("Polling failed; retrying");await new Promise(r=>setTimeout(r,10000));}
}
