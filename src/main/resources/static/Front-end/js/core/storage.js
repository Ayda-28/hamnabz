const KD='hn_data',KS='hn_session';

const ADMIN_DEFAULT_PW='Ayda@12345';
const ld=(st,k)=>{try{return JSON.parse(st.getItem(k)||'{}')}catch(e){return{}}};

const D=Object.assign({docs:[],appts:[],reqs:[],notes:[],pts:[],secs:[],avail:[],vac:[],admin:{n:'مدیر سامانه',u:'ayda',pw:ADMIN_DEFAULT_PW}},ld(localStorage,KD));

if(!D.admin||!D.admin.pw||String(D.admin.pw).length<8)D.admin=Object.assign({n:'مدیر سامانه',u:'ayda'},D.admin,{pw:ADMIN_DEFAULT_PW});

const _s=ld(sessionStorage,KS);
const S=Object.assign({did:null,ap:null,role:null,me:null,sec:null,v:PAGE,q:'',doc:null,day:0,slot:null,tab:'a',m:null,msg:null,next:null,pt:null},_s,{m:null});
S.me=D.pts.find(p=>p.id==_s.me)||null;
S.sec=D.secs.find(x=>x.did==_s.did&&x.u==_s.sec)||null;
function save(){try{localStorage.setItem(KD,JSON.stringify(D));sessionStorage.setItem(KS,JSON.stringify(Object.assign({},S,{m:null,me:S.me&&S.me.id,sec:S.sec&&S.sec.u})))}catch(e){}}
addEventListener('pagehide',save);
