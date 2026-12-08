import { useRef,useState } from 'react';
import { fields,initialValues,normalize,validate } from '../utils/validation.js';
export default function OrganisationForm({record,onSave,onCancel}){
  const [values,setValues]=useState(()=>initialValues(record));const [errors,setErrors]=useState({});const [message,setMessage]=useState('');const [busy,setBusy]=useState(false);const submitting=useRef(false);const form=useRef(null);
  async function submit(e){e.preventDefault();if(submitting.current)return;const found=validate(values);setErrors(found);setMessage('');if(Object.keys(found).length){setMessage('Please correct the highlighted fields.');form.current?.elements.namedItem(Object.keys(found)[0])?.focus();return;}
    submitting.current=true;setBusy(true);
    try{await onSave({...normalize(values),...(record?{version:record.version}:{})});}
    catch(e){setMessage(e.message);setErrors(e.fieldErrors||{});}
    finally{submitting.current=false;setBusy(false);}
  }
  return <form ref={form} onSubmit={submit} noValidate className="editor"><div className="form-head"><div><span className="eyebrow">OUTREACH / ORGANISATIONS</span><h2>{record?'Edit organisation':'Register organisation'}</h2><p>Fields marked * are required.</p></div></div>
  {message&&<div role="alert" className="alert error">{message}</div>}
  {[['organisation','Organisation information'],['contact','HR contact details'],['address','Address']].map(([key,title])=><fieldset key={key} disabled={busy}><legend>{title}</legend><div className="fields">{fields.filter(f=>f.section===key).map(f=><div key={f.name} className={f.wide?'wide':''}><label htmlFor={`field-${f.name}`}>{f.label}{f.required?' *':''}</label><input id={`field-${f.name}`} name={f.name} type={f.type||'text'} maxLength={f.max} required={f.required} value={values[f.name]} aria-invalid={!!errors[f.name]} aria-describedby={errors[f.name]?`error-${f.name}`:undefined} onChange={e=>{setValues(v=>({...v,[f.name]:e.target.value}));setErrors(v=>({...v,[f.name]:undefined}));}}/>{errors[f.name]&&<small id={`error-${f.name}`} className="field-error">{errors[f.name]}</small>}</div>)}</div></fieldset>)}
  <div className="actions"><button type="button" className="secondary" onClick={onCancel} disabled={busy}>Cancel</button><button type="submit" disabled={busy}>{busy?'Saving…':record?'Save changes':'Register organisation'}</button></div></form>;
}
