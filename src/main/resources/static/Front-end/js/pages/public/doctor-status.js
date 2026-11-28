function renderPage(){const q=D.reqs.find(x=>x.id==S.ap);
  document.querySelectorAll('[data-state]').forEach(e=>e.hidden=e.dataset.state!=q.st);
  const rt=$('#reject-text');rt.textContent=rt.dataset.before+(q.reason?' دلیل: '+q.reason:'')+' '+rt.dataset.after;
  fill('req-info',[['نام',q.n],['شماره نظام پزشکی',q.no],['تخصص',q.sp],['شماره تماس',q.ph],['نام مطب',q.cl],['نشانی',q.ad],['زمان ثبت',q.dt],...(q.at?[['زمان تصمیم',q.at]]:[])].map(r=>`<tr><td>${r[0]}</td><td>${r[1]}</td></tr>`).join(''));
  $('#enter-panel').hidden=q.st!='a';$('#new-req').hidden=q.st!='j'}
  
{const q0=D.reqs.find(x=>x.id==S.ap);if(q0&&q0.st=='a'&&!q0.seen)q0.seen=1}
$('#enter-panel').addEventListener('click',()=>{const q=D.reqs.find(x=>x.id==S.ap);S.role='d';S.did=q.did;redirect('dd')});
R();
