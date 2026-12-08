export const fields=[
  {name:'name',label:'Organisation name',required:true,max:150,section:'organisation'},
  {name:'industry',label:'Industry',max:100,section:'organisation'},
  {name:'website',label:'Website',max:255,section:'organisation',type:'url'},
  {name:'hrName',label:'HR contact name',required:true,max:120,section:'contact'},
  {name:'hrEmail',label:'HR email',required:true,max:254,section:'contact',type:'email'},
  {name:'hrPhone',label:'HR phone',required:true,max:25,section:'contact',type:'tel'},
  {name:'addressLine',label:'Street address',required:true,max:250,section:'address',wide:true},
  {name:'city',label:'City',required:true,max:100,section:'address'},
  {name:'state',label:'State / region',max:100,section:'address'},
  {name:'postalCode',label:'Postal code',max:20,section:'address'},
  {name:'country',label:'Country',required:true,max:100,section:'address'}
];
export const initialValues=record=>Object.fromEntries(fields.map(f=>[f.name,record?.[f.name] ?? '']));
export function normalize(values){return Object.fromEntries(fields.map(f=>{let v=String(values[f.name]??'').trim();if(f.name==='name')v=v.replace(/\s+/gu,' ');return [f.name,v||null];}));}
export function validate(values){
  const data=normalize(values),errors={};
  for(const f of fields){const v=data[f.name];if(f.required&&!v)errors[f.name]=`${f.label} is required.`;else if(v&&v.length>f.max)errors[f.name]=`Maximum ${f.max} characters.`;}
  if(data.hrEmail&&!/^[^\s@]+@[^\s@]+$/u.test(data.hrEmail))errors.hrEmail='Enter a valid email address.';
  if(data.hrPhone&&(!/^\+?[0-9() .-]{7,24}$/.test(data.hrPhone)||!/^\d{7,15}$/.test(data.hrPhone.replace(/\D/g,''))))errors.hrPhone='Enter a phone number containing 7–15 digits.';
  if(data.website){try{const u=new URL(data.website);if(!/^https?:$/.test(u.protocol)||!u.hostname||u.username||u.password||!/^https?:\/\//i.test(data.website)||/\s/u.test(data.website))throw Error();}catch{errors.website='Use an HTTP or HTTPS URL without credentials.';}}
  return errors;
}
