const test=require('node:test');const assert=require('node:assert/strict');const path=require('path');const os=require('os');
process.env.DATABASE_FILE=path.join(os.tmpdir(),`scms-test-${process.pid}.db`);
process.env.JWT_SECRET='test-jwt-secret';
process.env.INTERNAL_SERVICE_SECRET='test-internal-secret';
const {app}=require('../src/server');

let server;base='';test.before(async()=>{await new Promise(resolve=>{server=app.listen(0,'127.0.0.1',()=>{base=`http://127.0.0.1:${server.address().port}`;resolve();});});});test.after(async()=>{await new Promise(resolve=>server.close(resolve));});
async function request(path,opt={}){const r=await fetch(base+path,opt);const text=await r.text();return {status:r.status,body:text?JSON.parse(text):null};}

test('faculty and student login',async()=>{for(const [email,password,name] of [['faculty@northbridge.edu','Faculty@123','faculty'],['student@northbridge.edu','Student@123','student']]){const r=await request('/api/auth/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email,password})});assert.equal(r.status,200);assert.equal(r.body.user.name,name);}});

test('student mutations require authentication',async()=>{const denied=await request('/api/students',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({rollNo:'TEST-1',name:'Test',department:'Computer Science',email:'test@example.edu'})});assert.equal(denied.status,401);});

test('student role cannot add or modify students',async()=>{const login=await request('/api/auth/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email:'student@northbridge.edu',password:'Student@123'})});const headers={Authorization:`Bearer ${login.body.token}`,'Content-Type':'application/json'};const denied=await request('/api/students',{method:'POST',headers,body:JSON.stringify({rollNo:'TEST-1',name:'Test',department:'Computer Science',email:'test@example.edu'})});assert.equal(denied.status,403);});

test('shared mutations require internal service key',async()=>{const r=await request('/api/shared/results',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({studentId:'TEST',subject:'Test',marks:50})});assert.equal(r.status,403);});
