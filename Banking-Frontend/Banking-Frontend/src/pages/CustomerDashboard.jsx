import { useEffect, useState } from "react";
import { getCustomerDashboard } from "../api/profileApi";
import { getApiError } from "../api/client";
import LoadingSpinner from "../components/LoadingSpinner";
import ErrorMessage from "../components/ErrorMessage";
import StatCard from "../components/StatCard";
import { money } from "../utils";
import TransactionTable from "../components/TransactionTable";

export default function CustomerDashboard(){
 const [data,setData]=useState(null);const [error,setError]=useState("");const [loading,setLoading]=useState(true);
 useEffect(()=>{getCustomerDashboard().then(setData).catch(e=>setError(getApiError(e))).finally(()=>setLoading(false));},[]);
 if(loading)return <LoadingSpinner label="Loading your dashboard..."/>;
 return <div><div className="mb-6"><p className="text-sm font-semibold uppercase tracking-widest text-teal-700">Customer overview</p><h1 className="mt-1 text-3xl font-bold text-slate-900">Good to see you, {data?.customerName}</h1><p className="mt-2 text-sm text-slate-500">Here is a summary of your accounts.</p></div><ErrorMessage message={error}/>
 <div className="grid gap-4 sm:grid-cols-2"><StatCard label="Total available balance" value={money(data?.totalBalance)} helper="Across your active and blocked accounts"/><StatCard label="Bank accounts" value={data?.accountCount ?? 0} helper="Accounts registered under your profile"/></div>
 <section className="mt-7 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm"><div className="mb-4 flex items-center justify-between"><h2 className="text-lg font-bold">Your accounts</h2><span className="text-xs text-slate-400">Account overview</span></div>{data?.accounts?.length?<div className="grid gap-3 md:grid-cols-2">{data.accounts.map(a=><div key={a.accountNumber} className="rounded-xl bg-slate-50 p-4"><div className="flex items-center justify-between"><span className="text-xs font-bold uppercase tracking-wider text-slate-500">{a.accountType}</span><span className={`rounded-full px-2 py-1 text-xs font-bold ${a.status==="ACTIVE"?"bg-emerald-100 text-emerald-700":"bg-rose-100 text-rose-700"}`}>{a.status}</span></div><p className="mt-3 font-mono text-lg font-bold">{a.accountNumber}</p><p className="mt-2 text-2xl font-bold">{money(a.balance)}</p></div>)}</div>:<p className="text-sm text-slate-500">No accounts found.</p>}</section>
 <section className="mt-7 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm"><h2 className="mb-4 text-lg font-bold">Recent transactions</h2><TransactionTable transactions={data?.recentTransactions || []}/></section></div>;
}
