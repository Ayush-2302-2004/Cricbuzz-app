import {useState} from 'react';
import {api} from '../services/api';
import {useStatus} from '../controllers/useStatus';
export default function Send({token,path,field,title}){
  const [value,setValue]=useState('');
  const [status,run]=useStatus();
  const submit=(e)=>{
    e.preventDefault();
    run(async()=>{const r=await api('/matches/demo/'+path,{[field]:value},token);setValue('');return r.answer??'Sent';});
  };
  return <form onSubmit={submit}>
    <label>{title}<input value={value} onChange={e=>setValue(e.target.value)} maxLength={300} required/></label>
    <button>Send</button><p role="status">{status}</p>
  </form>;
}
