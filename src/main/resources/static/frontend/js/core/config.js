const PAGES={
  home:'index.html',
  login:'pages/public/login.html',
  reg:'pages/public/register.html',
  dreg:'pages/public/doctor-register.html',
  dst:'pages/public/doctor-status.html',

  pd:'pages/patient/dashboard.html',
  ps:'pages/patient/search.html',
  pk:'pages/patient/doctor.html',
  pa:'pages/patient/appointments.html',
  pn:'pages/patient/notifications.html',
  pp:'pages/patient/profile.html',

  dd:'pages/doctor/dashboard.html',
  da:'pages/doctor/appointments.html',
  dn:'pages/doctor/new-appointment.html',
  dt:'pages/doctor/patient-record.html',
  dw:'pages/doctor/schedule.html',
  dpf:'pages/doctor/profile.html',
  dm:'pages/doctor/secretary.html',

  sd:'pages/secretary/dashboard.html',
  sa:'pages/secretary/appointments.html',
  sn:'pages/secretary/new-appointment.html',
  sw:'pages/secretary/schedule.html',
  sp:'pages/secretary/profile.html',

  md:'pages/admin/dashboard.html',
  mr:'pages/admin/requests.html',
  ma:'pages/admin/doctors.html',
  mn:'pages/admin/stats.html',
  mp:'pages/admin/profile.html'
};
const ROOT=document.documentElement.dataset.root||'';
const PAGE=document.documentElement.dataset.page;

const PUB=['home','login','reg','dreg','dst'];

const OKV={p:['pd','ps','pk','pa','pn','pp'],d:['dd','da','dn','dt','dw','dpf','dm'],s:['sd','sa','sn','sw','sp'],m:['md','mr','ma','mn','mp']};

const HOME_OF={p:'pd',d:'dd',s:'sd',m:'md'};

const ST={r:['رزروشده',''],d:['انجام‌شده','ok'],c:['لغوشده','e'],w:['در انتظار','w'],a:['فعال','ok'],x:['غیرفعال','n'],j:['ردشده','e']};

const STAFF={d:{list:'da',add:'dn',sched:'dw'},s:{list:'sa',add:'sn',sched:'sw'}};
