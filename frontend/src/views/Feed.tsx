import type {Ball} from '../models/types';
export default function Feed({balls}:{balls:Ball[]}){
  if(!balls.length)return <p>Waiting for first ball…</p>;
  return <ul>{balls.slice(-30).reverse().map(b=>
    <li key={b.seq}><b>{b.over}.{b.ball}</b> {b.wicket?'W':b.extra?`${b.runs} ${b.extra}`:b.runs}</li>)}</ul>;
}
