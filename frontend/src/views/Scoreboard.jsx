export default function Scoreboard({balls,online,title}){
  const runs=balls.reduce((n,b)=>n+b.runs,0);
  const legal=balls.filter(b=>b.legal).length;
  return <header aria-live="polite">
    <small>{title||'Demo match'} · Innings {balls.at(-1)?.innings??1} · {online?'Live':'Reconnecting…'}</small>
    <h1>{runs}/{balls.filter(b=>b.wicket).length}</h1>
    <p>{Math.floor(legal/6)}.{legal%6} overs · RR {legal?(runs*6/legal).toFixed(2):'0.00'}</p>
  </header>;
}
