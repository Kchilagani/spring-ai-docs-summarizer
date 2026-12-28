const {test}=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const html=fs.readFileSync(__dirname+'/src/main/resources/static/compare.html','utf8');
const rank=require('node:vm').runInNewContext(html.split('<script>')[1].split('</script>')[0]+';rank');
for(const [q,id] of [
 ['Should I try again following an outage?', 'client-retry'],
 ['Should I abort if it is slow?', 'client-timeout'],
 ['Invalidate stored results if settings shift', 'cache-policy']
])test(q,()=>{
 assert.equal(rank(q).length,0);
 assert.equal(rank(q,true)[0].id,id);
});
test('baseline ranking and deduplication',()=>{
 const rows=rank('When does the client retry RETRY a failed request?');
 assert.equal(rows[0].id,'client-retry');
 assert.equal(rows[0].score,3);
 assert.equal(rows[1].id,'client-timeout');
 assert.equal(rows[1].score,1);
});
test('unrelated, blank and stop words',()=>{
 for(const q of ['Rotate signing certificates',' ','the and'])for(const mode of [true,false])
 assert.equal(rank(q,mode).length,0);
});
test('stable ties',()=>assert.equal(rank('request')[0].id,'client-retry'));
test('incidental overlap sends retry question to cache policy',()=>{
 const q='Should I try again after an outage?';
 assert.equal(rank(q)[0].id,'cache-policy');
 assert.equal(rank(q)[0].shared.join(','),'after');
 assert.equal(rank(q,true)[0].id,'client-retry');
});
