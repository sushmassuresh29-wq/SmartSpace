import {BrowserRouter,Routes,Route,Navigate} from 'react-router-dom';
import {QueryClient,QueryClientProvider} from '@tanstack/react-query';
import {Toaster} from 'sonner';
import {AuthProvider,useAuth} from './contexts/AuthContext';
import {ThemeProvider} from './contexts/ThemeContext';
import AppLayout from './layouts/AppLayout';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import Rooms from './pages/Rooms';
import Bookings from './pages/Bookings';
import Equipment from './pages/Equipment';
import CampusMap from './pages/CampusMap';
import AIAssistant from './pages/AIAssistant';
import {Analytics,SettingsPage,Resources} from './pages/GenericPages';
import Notifications from './pages/Notifications';
import Maintenance from './pages/Maintenance';
import Events from './pages/Events';
import NoticeBoard from './pages/NoticeBoard';

const qc=new QueryClient({defaultOptions:{queries:{staleTime:15000,retry:1,refetchOnWindowFocus:true}}});
function Guard({children,admin=false}:{children:JSX.Element;admin?:boolean}){
 const {user,ready}=useAuth();
 if(!ready)return <div className="loading-box">Restoring your SmartSpace session…</div>;
 if(!user)return <Navigate to="/login" replace/>;
 if(admin&&user.role!=='ADMIN'&&user.role!=='FACILITY_MANAGER')return <Navigate to="/" replace/>;
 return children;
}
function Router(){
 const {user,ready}=useAuth();
 if(!ready)return <div className="loading-box">Restoring your SmartSpace session…</div>;
 return <Routes>
  <Route path="/login" element={user?<Navigate to="/"/>:<Login/>}/>
  <Route element={<Guard><AppLayout/></Guard>}>
   <Route index element={<Dashboard/>}/>
   <Route path="rooms" element={<Rooms/>}/>
   <Route path="bookings" element={<Bookings/>}/>
   <Route path="equipment" element={<Equipment/>}/>
   <Route path="campus-map" element={<CampusMap/>}/>
   <Route path="ai-assistant" element={<AIAssistant/>}/>
   <Route path="analytics" element={<Analytics/>}/>
   <Route path="maintenance" element={<Maintenance/>}/>
   <Route path="events" element={<Events/>}/>
   <Route path="notice-board" element={<NoticeBoard/>}/>
   <Route path="notifications" element={<Notifications/>}/>
   <Route path="settings" element={<SettingsPage/>}/>
   <Route path="resources" element={<Guard admin><Resources/></Guard>}/>
  </Route>
  <Route path="*" element={<Navigate to="/"/>}/>
 </Routes>;
}
export default function App(){return <QueryClientProvider client={qc}><ThemeProvider><AuthProvider><BrowserRouter><Router/><Toaster position="top-right" richColors/></BrowserRouter></AuthProvider></ThemeProvider></QueryClientProvider>}
