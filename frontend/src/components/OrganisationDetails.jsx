import { fields } from '../utils/validation.js';
export default function OrganisationDetails({record,onClose,onEdit}){
 return <section className="editor"><span className="eyebrow">ORGANISATION PROFILE / #{record.id}</span><h2>{record.name}</h2><p>Organisation, HR contact and address information.</p><dl className="details">{fields.map(f=><div key={f.name}><dt>{f.label}</dt><dd>{record[f.name]||'—'}</dd></div>)}<div><dt>Last updated</dt><dd>{record.updatedAt?new Date(record.updatedAt).toLocaleString():'—'}</dd></div></dl><div className="actions"><button className="secondary" onClick={onClose}>Back to directory</button>{onEdit&&<button onClick={onEdit}>Edit organisation</button>}</div></section>;
}
