import { useEffect,useState } from "react";
import { getCustomers,getAccounts,getTransactions } from "../api/adminApi";
import { getApiError } from "../api/client";
import StatCard from "../components/StatCard";
import LoadingSpinner from "../components/LoadingSpinner";
import ErrorMessage from "../components/ErrorMessage";

export default function AdminDashboard(){const [stats,setStats]=useState(null);const [error,setError]=useState("");const [loading,setLoading]=useState(true);
 useEffect(()=>{Promise.all([getCustomers(),getAccounts(),getTransactions()]).then(([c,a,t])=>setStats({customers:c.totalElements,accounts:a.totalElements,transactions:t.totalElements})).catch(e=>setError(getApiError(e))).finally(()=>setLoading(false));},[]);
 return <div><p className="text-sm font-semibold uppercase tracking-widest text-teal-700">Administration</p><h1 className="mb-6 mt-1 text-3xl font-bold">Admin overview</h1><ErrorMessage message={error}/>{loading?<LoadingSpinner/>:<div className="grid gap-4 sm:grid-cols-3"><StatCard label="Registered customers" value={stats?.customers??0}/><StatCard label="Bank accounts" value={stats?.accounts??0}/><StatCard label="Transactions" value={stats?.transactions??0}/></div>}<div className="mt-6 rounded-2xl border border-amber-200 bg-amber-50 p-5 text-sm leading-6 text-amber-900"><strong>Admin reminder:</strong> This interface is for a simulated banking system. Review account activity and customer requests carefully. No real bank settlement or payment network is connected.</div></div>;
}
