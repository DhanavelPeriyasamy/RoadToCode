import { BrowserRouter,Routes,Route,Link,Navigate,Outlet,useLocation } from 'react-router-dom';
import { AppProvider,useApp } from './context/AppContext';
import { Shell } from './layouts/Shell';
import Home from './pages/Home';
import Dashboard from './pages/Dashboard';
import Problems from './pages/Problems';
import Workspace from './pages/Workspace';
import { Contests,ContestDetail } from './pages/Contests';
import { Submissions,SubmissionDetail } from './pages/Submissions';
import Leaderboard from './pages/Leaderboard';
import Analytics from './pages/Analytics';
import { Auth,Profile,Settings } from './pages/Account';
import Community from './pages/Community';
import Admin from './pages/Admin';
import { Empty } from './components/UI';
function RequireAccount({admin=false}:{admin?:boolean}){const {profile,authLoading}=useApp();const location=useLocation();if(authLoading)return <Empty>Restoring your session…</Empty>;if(!profile)return <Navigate to="/login" state={{from:location.pathname+location.search}} replace/>;if(admin&&profile.role!=='ADMIN')return <Empty><h2>Access restricted</h2><p>Administrator permission is required.</p><Link to="/dashboard">Return to dashboard</Link></Empty>;return <Outlet/>;}
export default function App(){return <AppProvider><BrowserRouter><Routes>
<Route path="login" element={<Auth key="login"/>}/><Route path="register" element={<Auth key="register" register/>}/><Route path="signup" element={<Navigate to="/register" replace/>}/>
<Route element={<Shell/>}><Route index element={<Home/>}/><Route path="problems" element={<Problems/>}/><Route path="problems/:slug" element={<Workspace/>}/><Route path="contests" element={<Contests/>}/><Route path="contests/:id" element={<ContestDetail/>}/><Route path="leaderboard" element={<Leaderboard/>}/><Route path="profile/:username" element={<Profile/>}/><Route path="discussions" element={<Community/>}/>
<Route element={<RequireAccount/>}><Route path="dashboard" element={<Dashboard/>}/><Route path="submissions" element={<Submissions/>}/><Route path="submissions/:id" element={<SubmissionDetail/>}/><Route path="analytics" element={<Analytics/>}/><Route path="settings" element={<Settings/>}/></Route>
<Route element={<RequireAccount admin/>}><Route path="admin" element={<Admin/>}/></Route>
<Route path="*" element={<div className="empty"><h1>404 — Off the road</h1><Link to="/">Return home</Link></div>}/></Route></Routes></BrowserRouter></AppProvider>;}
