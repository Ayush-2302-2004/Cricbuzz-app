import {FormEvent,useState} from 'react';
import {api} from '../services/api';
import {useStatus} from '../controllers/useStatus';
export default function Auth({onToken}:{onToken:(t:string)=>void}){
  const [signup,setSignup]=useState(false);
  const [status,run]=useStatus();
  const submit=(e:FormEvent<HTMLFormElement>)=>{
    e.preventDefault();
    const data=Object.fromEntries(new FormData(e.currentTarget));
    run(async()=>{onToken((await api('/auth/'+(signup?'signup':'login'),data)).token);return '';});
  };
  return <form onSubmit={submit}>
    {signup&&<label>Name<input name="name" required/></label>}
    <label>Email<input name="email" type="email" required/></label>
    <label>Password<input name="password" type="password" minLength={8} required/></label>
    <button>{signup?'Sign up':'Log in'}</button>
    <button type="button" onClick={()=>setSignup(!signup)}>{signup?'Have account? Log in':'New? Sign up'}</button>
    <p role="status">{status}</p>
  </form>;
}
