export async function api(path:string,body?:unknown,token?:string){
  const res=await fetch('/api'+path,{
    method:body?'POST':'GET',
    headers:{'Content-Type':'application/json',...(token?{Authorization:'Bearer '+token}:{})},
    body:body?JSON.stringify(body):undefined});
  if(!res.ok){
    const msg:Record<number,string>={400:'Check your input',401:'Please log in again',409:'Already exists or locked',
      422:'Message blocked',429:'Too fast, wait a moment',501:'Not built yet'};
    throw new Error(msg[res.status]??'Request failed ('+res.status+')');
  }
  const text=await res.text();
  return text?JSON.parse(text):{};
}
