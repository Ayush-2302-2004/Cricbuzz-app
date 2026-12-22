import {useState} from 'react';
export function useStatus(){
  const [status,setStatus]=useState('');
  const run=async(f:()=>Promise<string>)=>{
    setStatus('Working…');
    try{setStatus(await f());}catch(e){setStatus((e as Error).message);}
  };
  return [status,run] as const;
}
