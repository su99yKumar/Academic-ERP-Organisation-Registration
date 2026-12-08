import { describe,it,expect } from 'vitest';
import { validate,normalize,initialValues } from '../src/utils/validation.js';
const valid={name:'Demo',hrName:'HR',hrEmail:'hr@example.org',hrPhone:'+91 90000 00000',addressLine:'Demo Road',city:'Pune',country:'India'};
describe('organisation validation',()=>{
 it('requires all mandatory fields',()=>expect(Object.keys(validate(initialValues())).sort()).toEqual(['addressLine','city','country','hrEmail','hrName','hrPhone','name']));
 it('accepts valid data',()=>expect(validate(valid)).toEqual({}));
 it('normalizes and rejects whitespace',()=>{expect(normalize({...valid,name:'  A   B  '}).name).toBe('A B');expect(validate({...valid,name:'   '}).name).toBeTruthy();});
 it('validates boundaries',()=>{expect(validate({...valid,name:'x'.repeat(150)}).name).toBeUndefined();expect(validate({...valid,name:'x'.repeat(151)}).name).toBeTruthy();});
 it('rejects invalid contact and URL',()=>{expect(validate({...valid,hrEmail:'bad',hrPhone:'-------',website:'javascript:alert(1)'})).toMatchObject({hrEmail:expect.any(String),hrPhone:expect.any(String),website:expect.any(String)});});
 it('keeps Unicode and optional fields',()=>{expect(validate({...valid,name:'ತಂತ್ರಜ್ಞಾನ'})).toEqual({});expect(normalize(valid).website).toBeNull();});
});
