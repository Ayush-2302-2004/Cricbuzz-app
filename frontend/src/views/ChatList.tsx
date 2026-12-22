import type {Chat} from '../models/types';
export default function ChatList({chats}:{chats:Chat[]}){
  if(!chats.length)return <p>No messages yet.</p>;
  return <ul>{chats.map(c=><li key={c.id}><b>{c.name}:</b> {c.text}</li>)}</ul>;
}
