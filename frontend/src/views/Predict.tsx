import {api} from '../services/api';
import {useStatus} from '../controllers/useStatus';
export default function Predict({token,innings,over}:{token:string;innings:number;over:number}){
  const [status,run]=useStatus();
  if(over>20)return <p>No more overs this innings.</p>;
  return <section><h2>Runs in over {over}?</h2>
    {['0-5','6-10','11+'].map(bucket=><button key={bucket} onClick={()=>run(async()=>{
      await api('/matches/demo/predictions',{innings,over,bucket},token);return 'Prediction saved';
    })}>{bucket}</button>)}
    <p role="status">{status}</p></section>;
}
