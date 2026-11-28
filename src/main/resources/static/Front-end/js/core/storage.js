const KD='hn_data',KS='hn_session';

const ld=(st,k)=>{try{return JSON.parse(st.getItem(k)||'{}')}catch(e){return{}}};

const D=Object.assign({docs:[],appts:[],reqs:[],notes:[],pts:[],secs:[],avail:[],vac:[],admin:{n:'مدیر سامانه',u:'ayda',pw:ADMIN_DEFAULT_PW}},ld(localStorage,KD));
D.admin={n:'مدیر سامانه',u:(D.admin&&D.admin.u)||'admin'};

const _s=ld(sessionStorage,KS);
const S=Object.assign({did:null,ap:null,role:null,me:null,sec:null,v:PAGE,q:'',doc:null,day:0,slot:null,tab:'a',m:null,msg:null,next:null,pt:null},_s,{m:null});
S.me=_s.meo||D.pts.find(p=>p.id==_s.me)||null;
S.sec=D.secs.find(x=>x.did==_s.did&&x.u==_s.sec)||null;
function save(){try{localStorage.setItem(KD,JSON.stringify(D));sessionStorage.setItem(KS,JSON.stringify(Object.assign({},S,{m:null,meo:S.me,me:S.me&&S.me.id,sec:S.sec&&S.sec.u})))}catch(e){}}
addEventListener('pagehide',save);
