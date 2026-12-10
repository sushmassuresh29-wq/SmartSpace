import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api/client';
import { toast } from 'sonner';
import { BrainCircuit, CheckCircle2, Lightbulb, MapPin, Search, Sparkles, Users } from 'lucide-react';

type Suggestion = { room: { id: string; name: string; type: string; capacity: number; floor: number; features: string[] }; score: number; reason: string; breakdown?: Record<string, number> };
const localDateTime = (d: Date) => new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
export default function AIAssistant() {
  const navigate = useNavigate();
  const [attendees, setAttendees] = useState(30);
  const [startTime, setStartTime] = useState(localDateTime(new Date(Date.now() + 3600000)));
  const [endTime, setEndTime] = useState(localDateTime(new Date(Date.now() + 7200000)));
  const [equipment, setEquipment] = useState<string[]>(['PROJECTOR']);
  const [results, setResults] = useState<Suggestion[]>([]);
  const [loading, setLoading] = useState(false);
  const options = ['PROJECTOR', 'WHITEBOARD', 'COMPUTER', 'MICROPHONE', 'ACCESSIBLE'];
  const toggle = (v: string) => setEquipment(old => old.includes(v) ? old.filter(x => x !== v) : [...old, v]);
  const search = async () => {
    if (new Date(endTime) <= new Date(startTime)) { toast.error('End time must be after start time.'); return; }
    setLoading(true);
    try {
      const response = await api.post('/recommendations', { attendees, startTime: new Date(startTime).toISOString(), endTime: new Date(endTime).toISOString(), equipment, accessibilityRequired: equipment.includes('ACCESSIBLE') });
      setResults(response.data || []);
      if (!response.data?.length) toast.info('No matching available rooms. Try a different time or fewer requirements.');
    } catch (e: any) { toast.error(e.response?.data?.message || 'Could not generate recommendations.'); }
    finally { setLoading(false); }
  };
  return <>
    <div className="page-heading"><div><span className="eyebrow">SMART CAMPUS INTELLIGENCE</span><h1>AI space assistant</h1><p>Describe your university activity and get room recommendations based on live availability, capacity and required features.</p></div><span className="soft-pill"><Sparkles size={14}/>Smart recommendations</span></div>
    <div className="ai-layout">
      <section className="panel ai-form"><div className="ai-intro"><div className="ai-mark"><BrainCircuit size={23}/></div><div><h2>What space do you need?</h2><p>For lectures, lab sessions, project meetings, seminars or study groups.</p></div></div>
        <label>Number of participants</label><div className="field-icon"><Users size={16}/><input type="number" min="1" max="1000" value={attendees} onChange={e=>setAttendees(Math.max(1, Number(e.target.value)))}/></div>
        <div className="two-col ai-time"><div><label>Start date & time</label><input type="datetime-local" value={startTime} onChange={e=>setStartTime(e.target.value)}/></div><div><label>End date & time</label><input type="datetime-local" value={endTime} onChange={e=>setEndTime(e.target.value)}/></div></div>
        <label>Required equipment and facilities</label><div className="ai-chips">{options.map(x=><button type="button" key={x} className={equipment.includes(x)?'ai-chip selected':'ai-chip'} onClick={()=>toggle(x)}>{equipment.includes(x)&&<CheckCircle2 size={13}/>} {x.replaceAll('_',' ')}</button>)}</div>
        <button className="primary-btn" onClick={search} disabled={loading}><Sparkles size={16}/>{loading?'Finding suitable spaces…':'Recommend campus spaces'}</button>
        <p className="muted ai-disclaimer"><Lightbulb size={14}/> Recommendations use the university's existing room inventory and booking records. Final availability is rechecked when a booking is submitted.</p>
      </section>
      <section className="ai-results"><div className="panel ai-tip"><Search size={19}/><div><b>Try a university request</b><p>“Find a classroom for 60 students with a projector for tomorrow's lecture.”</p></div></div>
        <div className="section-title"><div><h2>Recommended spaces</h2><p className="muted">Top matches returned by SmartSpace recommendation engine.</p></div></div>
        {results.length===0?<div className="panel empty-state ai-empty"><BrainCircuit size={28}/><b>Your recommendations will appear here.</b><p>Choose your requirements and select Recommend campus spaces.</p></div>:<div className="ai-recommend-list">{results.map(x=><article className="panel ai-recommend" key={x.room.id}><div className="ai-recommend-top"><span className="ai-score"><Sparkles size={14}/>{x.score}/100 match</span><span className="room-type">{x.room.type}</span></div><h3>{x.room.name}</h3><p>{x.reason}</p><div className="room-meta"><span><Users size={14}/>{x.room.capacity} seats</span><span><MapPin size={14}/>Floor {x.room.floor ?? '—'}</span></div><div className="tag-row">{(x.room.features||[]).map(f=><span key={f}>{f.replaceAll('_',' ')}</span>)}</div><button className="outline-btn" onClick={()=>navigate('/rooms')}>Continue to room booking</button></article>)}</div>}
      </section>
    </div>
  </>;
}
