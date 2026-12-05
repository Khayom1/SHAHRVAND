import assert from "node:assert/strict";
import {readFileSync} from "node:fs";
import {randomBytes} from "node:crypto";
const gradle=readFileSync("app/build.gradle.kts","utf8");
const base=gradle.match(/https:\/\/[a-z0-9]+\.supabase\.co/)?.[0];
const key=gradle.match(/sb_publishable_[A-Za-z0-9_-]+/)?.[0];
assert(base && key,"Missing public backend config");
async function call(path,body,token){
 const r=await fetch(base+path,{method:"POST",headers:{"Content-Type":"application/json",apikey:key,...(token?{Authorization:"Bearer "+token}:{})},body:JSON.stringify(body),signal:AbortSignal.timeout(20000)});
 const data=await r.json();return {status:r.status,data};
}
const auth=(body,token)=>call("/functions/v1/shahrvand-auth",body,token);
const login="ci_"+randomBytes(8).toString("hex");
let password=randomBytes(20).toString("hex"), token;
try{
 let r=await auth({action:"register",first_name:"CI",age:18,login,password});
 assert(r.status===201 && r.data.ok,"Registration failed: "+r.status+" "+(r.data.error||""));
 if(!r.data.session) r=await auth({action:"login",login,password});
 token=r.data.session?.access_token;assert(token,"Missing login session");
 const q=await call("/rest/v1/rpc/shahrvand_get_daily_quiz",{},token);
 assert(q.status===200 && q.data.id && !q.data.answered && q.data.explanation===null,"Quiz unavailable or premature explanation");
 const a=await call("/rest/v1/rpc/shahrvand_submit_daily_quiz",{p_task_id:q.data.id,p_option:0},token);
 assert(a.status===200 && a.data.answered,"Quiz submission failed");
 const repeat=await call("/rest/v1/rpc/shahrvand_submit_daily_quiz",{p_task_id:q.data.id,p_option:1},token);
 assert(repeat.status===200 && repeat.data.selected===0 && repeat.data.xp===a.data.xp,"Repeated XP or answer changed");
 let k=await auth({action:"create_recovery",current_password:password},token);
 assert(k.status===200 && /^[0-9a-f]{48}$/.test(k.data.recovery_code),"Recovery creation failed: "+k.status);
 const next=randomBytes(20).toString("hex");
 let reset=await auth({action:"recover_account",login,recovery_code:k.data.recovery_code,password:next});
 assert(reset.status===200 && reset.data.ok,"Recovery failed: "+reset.status+" "+(reset.data.error||""));password=next;
 r=await auth({action:"login",login,password});token=r.data.session?.access_token;assert(r.status===200 && token,"Login after recovery failed");
 const reuse=await auth({action:"recover_account",login,recovery_code:k.data.recovery_code,password:next});
 assert(reuse.status===401,"Recovery code reused");
 const del=await auth({action:"delete_account",current_password:password},token);
 assert(del.status===200 && del.data.ok,"Deletion failed: "+del.status+" "+(del.data.error||""));token=null;
 const denied=await auth({action:"login",login,password});
 assert(denied.status===401,"Deleted account login succeeded");
 console.log("Backend lifecycle passed: registration, daily quiz, recovery, deletion.");
} finally {
 if(token) {try{await auth({action:"delete_account",current_password:password},token)}catch{}}
}
