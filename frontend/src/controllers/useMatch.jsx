import {useEffect,useState} from 'react';
import  {Ball,Chat} from '../models/types';
export function useMatch(matchId:string){
  const [balls,setBalls]=useState<Ball[]>([]);   // current innings only
  const [chats,setChats]=useState<Chat[]>([]);
  const [online,setOnline]=useState(false);
  useEffect(()=>{
    let ws:WebSocket,timer:number,last=0,stop=false,delay=500;
    const connect=()=>{
      const scheme=location.protocol==='https:'?'wss':'ws';
      ws=new WebSocket(`${scheme}://${location.host}/ws?matchId=${matchId}&since=${last}`);
      ws.onopen=()=>{setOnline(true);delay=500;};
      ws.onmessage=e=>{
        const b=JSON.parse(e.data) as Ball|Chat;
        if(b.type==='chat'){setChats(p=>[...p.slice(-49),b]);return;}
        if(b.type!=='ball'||b.seq<=last)return;
        last=b.seq;
        setBalls(p=>p.length&&p[p.length-1].innings!==b.innings?[b]:[...p,b]);
      };
      ws.onclose=()=>{
        setOnline(false);
        if(!stop){timer=window.setTimeout(connect,delay+Math.random()*500);delay=Math.min(delay*2,10000);}
      };
    };
    connect();
    return ()=>{stop=true;clearTimeout(timer);ws.close();};
  },[matchId]);
  return {balls,chats,online};
}
