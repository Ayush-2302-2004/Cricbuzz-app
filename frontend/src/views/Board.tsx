import {useState} from 'react';
import {api} from '../services/api';
import {useStatus} from '../controllers/useStatus';
export default function Board(){
  const [rows,setRows]=useState<{rank:number;name:string;points:number}[]>([]);
  const [status,run]=useStatus();
  return <section>
    <button onClick={()=>run(async()=>{
      const list=(await api('/matches/demo/leaderboard')).leaderboard??[];
      setRows(list);return list.length?'':'No points yet';
    })}>Load leaderboard</button>
    <p role="status">{status}</p>
    <ol>{rows.map(r=><li key={r.rank}>{r.name}: {r.points}</li>)}</ol>
  </section>;
}
