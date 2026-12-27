import {useCallback,useEffect,useRef,useState} from 'react';
import {api} from '../services/api';

/** Apply deliveries in seq order; keep current innings; skip duplicates. */
function foldBalls(existing,incoming,lastApplied){
  let last=lastApplied;
  let next=existing;
  for(const b of incoming){
    if(!b||(b.type&&b.type!=='ball')||b.seq<=last)continue;
    if(next.some(x=>x.seq===b.seq)){last=Math.max(last,b.seq);continue;}
    last=b.seq;
    next=next.length&&next[next.length-1].innings!==b.innings?[b]:[...next,b];
  }
  return {balls:next,last};
}

export function useMatch(matchId){
  const [balls,setBalls]=useState([]);
  const [chats,setChats]=useState([]);
  const [online,setOnline]=useState(false);
  const [match,setMatch]=useState(null);
  const [loadState,setLoadState]=useState('loading'); // loading | ready | error
  const [error,setError]=useState('');
  const [attempt,setAttempt]=useState(0);
  const lastSeq=useRef(0);

  const retry=useCallback(()=>{
    setLoadState('loading');
    setError('');
    setBalls([]);
    setChats([]);
    setMatch(null);
    setOnline(false);
    lastSeq.current=0;
    setAttempt(n=>n+1);
  },[]);

  useEffect(()=>{
    let cancelled=false;
    let ws,timer,stop=false,delay=500;

    const applyBall=b=>{
      if(b.type==='chat'){setChats(p=>[...p.slice(-49),b]);return;}
      if(b.type!=='ball'||b.seq<=lastSeq.current)return;
      lastSeq.current=b.seq;
      setBalls(p=>{
        if(p.some(x=>x.seq===b.seq))return p;
        if(p.length&&p[p.length-1].innings!==b.innings)return [b];
        return [...p,b];
      });
    };

    const connect=()=>{
      if(stop||cancelled)return;
      const scheme=location.protocol==='https:'?'wss':'ws';
      ws=new WebSocket(`${scheme}://${location.host}/ws?matchId=${encodeURIComponent(matchId)}&since=${lastSeq.current}`);
      ws.onopen=()=>{if(!cancelled){setOnline(true);delay=500;}};
      ws.onmessage=e=>{
        try{applyBall(JSON.parse(e.data));}catch{/* ignore malformed */}
      };
      ws.onclose=()=>{
        if(cancelled)return;
        setOnline(false);
        if(!stop){
          timer=window.setTimeout(connect,delay+Math.random()*500);
          delay=Math.min(delay*2,10000);
        }
      };
    };

    (async()=>{
      try{
        const {matches}=await api('/matches');
        const found=(matches??[]).find(m=>m.id===matchId);
        if(!found)throw new Error('Demo match not found');
        const {balls:stored}=await api(`/matches/${encodeURIComponent(matchId)}/balls?since=0`);
        if(cancelled)return;
        const ordered=[...(stored??[])].sort((a,b)=>a.seq-b.seq);
        const {balls:hydrated,last}=foldBalls([],ordered,0);
        lastSeq.current=last;
        setMatch(found);
        setBalls(hydrated);
        setLoadState('ready');
        connect();
      }catch(e){
        if(cancelled)return;
        setError(e.message||'Failed to load match');
        setLoadState('error');
      }
    })();

    return()=>{
      cancelled=true;
      stop=true;
      clearTimeout(timer);
      if(ws){ws.onclose=null;ws.close();}
    };
  },[matchId,attempt]);

  return {balls,chats,online,match,loadState,error,retry};
}
