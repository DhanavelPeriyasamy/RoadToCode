import { BrowserRouter, Routes, Route, Link } from 'react-router-dom';
import { AppProvider } from './context/AppContext';
import { Shell } from './layouts/Shell';
import Home from './pages/Home';
import Dashboard from './pages/Dashboard';
import Problems from './pages/Problems';
import Workspace from './pages/Workspace';
import { Contests, ContestDetail } from './pages/Contests';
import { Submissions, SubmissionDetail } from './pages/Submissions';
import Leaderboard from './pages/Leaderboard';
import Analytics from './pages/Analytics';
import { Auth, Profile, Settings } from './pages/Account';
import Community from './pages/Community';
import Admin from './pages/Admin';
export default function App(){return <AppProvider><BrowserRouter><Routes><Route element={<Shell/>}><Route index element={<Home/>}/><Route path="dashboard" element={<Dashboard/>}/><Route path="problems" element={<Problems/>}/><Route path="problems/:slug" element={<Workspace/>}/><Route path="contests" element={<Contests/>}/><Route path="contests/:id" element={<ContestDetail/>}/><Route path="leaderboard" element={<Leaderboard/>}/><Route path="submissions" element={<Submissions/>}/><Route path="submissions/:id" element={<SubmissionDetail/>}/><Route path="analytics" element={<Analytics/>}/><Route path="login" element={<Auth/>}/><Route path="register" element={<Auth register/>}/><Route path="profile/:username" element={<Profile/>}/><Route path="settings" element={<Settings/>}/><Route path="discussions" element={<Community/>}/><Route path="admin" element={<Admin/>}/><Route path="*" element={<div className="empty"><h1>404 — Off the road</h1><Link to="/">Return home</Link></div>}/></Route></Routes></BrowserRouter></AppProvider>;}
