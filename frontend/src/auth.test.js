import {describe,it,expect} from 'vitest';
import {canAccessRole} from './auth.js';

describe('role route guards',()=>{
 it('allows admin routes',()=>expect(canAccessRole('admin','/students')).toBe(true));
 it('limits faculty routes',()=>{expect(canAccessRole('faculty','/attendance')).toBe(true);expect(canAccessRole('faculty','/students')).toBe(false);});
 it('limits student to dashboard',()=>{expect(canAccessRole('student','/dashboard')).toBe(true);expect(canAccessRole('student','/attendance')).toBe(false);});
});
