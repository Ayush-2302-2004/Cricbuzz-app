import {useState} from 'react';
import {useMatch} from './controllers/useMatch';
import Scoreboard from './views/Scoreboard';
import Feed from './views/Feed';
import ChatList from './views/ChatList';
import Auth from './views/Auth';
import Predict from './views/Predict';
import Send from './views/Send';
import Board from './views/Board';
const TABS=['Feed','Predict','Board','Chat','Ask'];

export default function App(){
  const {balls,chats,online,match,loadState,error,retry}=useMatch('demo');
  const [tab,setTab]=useState('Feed');
  const [token,setToken]=useState(()=>localStorage.getItem('token')??'');
  const logIn=(t)=>{localStorage.setItem('token',t);setToken(t);};
  const legal=balls.filter(b=>b.legal).length;
  const needsLogin=tab==='Predict'||tab==='Chat'||tab==='Ask';

  if(loadState==='loading'){
    return <main>
      <p className="load-status" role="status">Loading demo match…</p>
    </main>;
  }

  if(loadState==='error'){
    return <main>
      <div className="load-error" role="alert">
        <p>{error||'Could not load the match.'}</p>
        <button type="button" onClick={retry}>Retry</button>
      </div>
    </main>;
  }

  return <main>
    <Scoreboard balls={balls} online={online} title={match?.title}/>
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
