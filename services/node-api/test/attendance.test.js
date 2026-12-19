const test=require('node:test');
const assert=require('node:assert/strict');
const {attendancePercentage}=require('../src/attendance');

test('zero attendance is 0 percent',()=>assert.equal(attendancePercentage(0,20),0));
test('partial attendance is calculated',()=>assert.equal(attendancePercentage(15,20),75));
test('full attendance is 100 percent',()=>assert.equal(attendancePercentage(20,20),100));
test('invalid attendance totals return 0',()=>assert.equal(attendancePercentage(5,0),0));
