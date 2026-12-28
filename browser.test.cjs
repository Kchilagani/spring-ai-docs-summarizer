const {test}=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const path=require('node:path');
const {pathToFileURL}=require('node:url');
const {execFileSync}=require('node:child_process');
const html=fs.readFileSync('src/main/resources/static/compare.html','utf8');
const checks=`
const topIds=()=>Array.from(document.querySelectorAll('article'),a=>a.querySelector('strong')?.textContent||'-').join('/');
const expected=['cache-policy/client-retry','-/client-timeout','-/cache-policy','client-retry/client-retry','-/-'];
const buttons=document.querySelectorAll('nav button');
if(buttons.length!==expected.length) throw Error('Missing examples');
buttons.forEach((button,i)=>{
 button.click();
 if(topIds()!==expected[i]) throw Error(button.textContent+' returned '+topIds());
 if(document.body.scrollWidth>innerWidth) throw Error('Overflow');
});
document.querySelector('input').value='Should I try again following an outage?';
document.querySelector('form').requestSubmit();
if(topIds()!=='-/client-retry') throw Error('Form submission failed');
document.body.dataset.verified='yes';
`;
for(const width of [390,1280])test('Chrome at '+width+'px',()=>{
 const dir=fs.mkdtempSync(path.join(require('node:os').tmpdir(),'retrieval-'));
 try {
  const file=path.join(dir,'demo.html');
  fs.writeFileSync(file,html.replace('</html>','<script>'+checks+'</script></html>'));
  const dom=execFileSync('google-chrome',['--headless','--disable-gpu','--user-data-dir='+dir,'--window-size='+width+',900','--dump-dom',pathToFileURL(file).href],{encoding:'utf8',timeout:30000});
  assert.match(dom,/<body data-verified="yes"/);
 } finally {fs.rmSync(dir,{recursive:true,force:true,maxRetries:3});}
});
