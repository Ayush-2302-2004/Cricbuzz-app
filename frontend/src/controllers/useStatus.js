import {useState} from 'react';
export function useStatus(){
  const [status,setStatus]=useState('');
  const run=async(f)=>{
    setStatus('Working…');
    try{setStatus(await f());}catch(e){setStatus(e.message);}
  };
  return [status,run];
}
