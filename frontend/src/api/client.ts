import axios from 'axios';
export const api=axios.create({baseURL:import.meta.env.VITE_API_URL||'/api',headers:{'Content-Type':'application/json'}});
api.interceptors.request.use(c=>{const t=localStorage.getItem('smartspace-token');if(t)c.headers.Authorization=`Bearer ${t}`;return c;});
api.interceptors.response.use(r=>r,e=>{if(e.response?.status===401&&location.pathname!=='/login'){localStorage.removeItem('smartspace-token');location.href='/login';}return Promise.reject(e);});
export type Room={id:string;name:string;type:string;capacity:number;floor:number;status:string;buildingId:string;latitude:number;longitude:number;features:string[]};
export type User={id:string;name:string;email:string;role:'ADMIN'|'FACULTY'|'STUDENT'|'FACILITY_MANAGER'|'TECHNICIAN'};
