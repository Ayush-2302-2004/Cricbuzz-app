import {useState} from 'react';
import {useMatch} from './controllers/useMatch';
import Scoreboard from './views/Scoreboard';
import Feed from './views/Feed';
import ChatList from './views/ChatList';
import Auth from './views/Auth';
import Predict from './views/Predict';
import Send from './views/Send';
import Board from './views/Board';
const TABS=['Feed','Predict','Board','Chat','Ask'] as const;

export default function App(){
  const {balls,chats,online}=useMatch('demo');
  const [tab,setTab]=useState<typeof TABS[number]>('Feed');
  const [token,setToken]=useState(()=>localStorage.getItem('token')??'');
  const logIn=(t:string)=>{localStorage.setItem('token',t);setToken(t);};
  const legal=balls.filter(b=>b.legal).length;
  const needsLogin=tab==='Predict'||tab==='Chat'||tab==='Ask';
  return <main>
    <Scoreboard balls={balls} online={online}/>
    <nav>{TABS.map(t=><button key={t} aria-pressed={t===tab} onClick={()=>setTab(t)}>{t}</button>)}</nav>
    {tab==='Feed'&&<Feed balls={balls}/>}
    {tab==='Board'&&<Board/>}
    {tab==='Chat'&&<ChatList chats={chats}/>}
    {needsLogin&&!token&&<Auth onToken={logIn}/>}
    {token&&tab==='Predict'&&<Predict token={token} innings={balls.at(-1)?.innings??1} over={Math.floor(legal/6)+(legal%6?2:1)}/>}
    {token&&tab==='Chat'&&<Send key="chat" token={token} path="chat" field="text" title="Chat message"/>}
    {token&&tab==='Ask'&&<Send key="ask" token={token} path="ask" field="question" title="Ask the match"/>}
    {token&&<button onClick={()=>logIn('')}>Log out</button>}
  </main>;
}
