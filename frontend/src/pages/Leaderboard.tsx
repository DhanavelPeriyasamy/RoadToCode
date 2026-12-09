import { Trophy } from 'lucide-react';
import { PageHeader, Empty } from '../components/UI';
export default function Leaderboard(){return <><PageHeader eyebrow="RANKINGS" title="Leaderboard" description="Compare coding performance and contest results."/><section className="panel section"><Trophy size={38} className="purple"/><h2>Global rankings</h2><Empty>Rankings will appear when evaluated submissions are available.</Empty></section></>;}
