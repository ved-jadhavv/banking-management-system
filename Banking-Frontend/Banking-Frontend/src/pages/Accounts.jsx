import { useEffect,useState } from "react";
import { createAccount,getMyAccounts } from "../api/accountApi";
import { getApiError } from "../api/client";
import LoadingSpinner from "../components/LoadingSpinner";
import ErrorMessage from "../components/ErrorMessage";
import { money,dateTime } from "../utils";

export default function Accounts(){const [items,setItems]=useState([]);const [type,setType]=useState("SAVINGS");const [error,setError]=useState("");const [loading,setLoading]=useState(true);const [saving,setSaving]=useState(false);
 async function refresh(){setLoading(true);try{setItems(await getMyAccounts());}catch(e){setError(getApiError(e));}finally{setLoading(false);}}
 useEffect(()=>{refresh();},[]);
 async function add(){setSaving(true);setError("");try{await createAccount(type);await refresh();}catch(e){setError(getApiError(e));}finally{setSaving(false);}}
 return <div><div className="mb-6 flex flex-wrap items-end justify-between gap-3"><div><p className="text-sm font-semibold uppercase tracking-widest text-teal-700">Account management</p><h1 className="mt-1 text-3xl font-bold">My accounts</h1></div><div className="flex gap-2"><select value={type} onChange={e=>setType(e.target.value)} className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"><option value="SAVINGS">Savings</option><option value="CURRENT">Current</option></select><button onClick={add} disabled={saving} className="rounded-lg bg-teal-800 px-4 py-2 text-sm font-semibold text-white disabled:opacity-60">{saving?"Creating...":"Open account"}</button></div></div><ErrorMessage message={error}/>{loading?<LoadingSpinner/>:<div className="grid gap-4 md:grid-cols-2">{items.map(a=><div key={a.accountNumber} className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"><div className="flex justify-between"><span className="text-sm font-bold text-teal-800">{a.accountType} ACCOUNT</span><span className="text-xs font-semibold text-slate-500">{a.status}</span></div><p className="mt-5 font-mono text-xl font-bold">{a.accountNumber}</p><p className="mt-1 text-sm text-slate-400">Opened {dateTime(a.createdAt)}</p><p className="mt-5 text-sm text-slate-500">Available balance</p><p className="text-3xl font-bold">{money(a.balance)}</p></div>)}</div>}</div>;
}
