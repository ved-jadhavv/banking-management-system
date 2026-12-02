import { useEffect,useState } from "react";
import { getCustomers,setCustomerStatus } from "../api/adminApi";
import { getApiError } from "../api/client";
import LoadingSpinner from "../components/LoadingSpinner";
import ErrorMessage from "../components/ErrorMessage";
import { dateTime } from "../utils";

export default function AdminCustomers(){
 const [search,setSearch]=useState("");const [query,setQuery]=useState("");const [data,setData]=useState(null);const [page,setPage]=useState(0);const [error,setError]=useState("");const [loading,setLoading]=useState(true);
 async function refresh(){setLoading(true);try{setData(await getCustomers(query,page));}catch(e){setError(getApiError(e));}finally{setLoading(false);}}
 useEffect(()=>{refresh();},[query,page]);
 async function toggleCustomer(customer){setError("");try{await setCustomerStatus(customer.id,!customer.enabled);setData(prev=>({...prev,content:prev.content.map(c=>c.id===customer.id?{...c,enabled:!c.enabled}:c)}));}catch(e){setError(getApiError(e));}}
 return <div><p className="text-sm font-semibold uppercase tracking-widest text-teal-700">Admin management</p><h1 className="mb-6 mt-1 text-3xl font-bold">Customers</h1><ErrorMessage message={error}/><form onSubmit={e=>{e.preventDefault();setPage(0);setQuery(search);}} className="mb-4 flex gap-2"><input value={search} onChange={e=>setSearch(e.target.value)} placeholder="Search name, email or account number" className="min-w-0 flex-1 rounded-xl border border-slate-300 bg-white px-4 py-3"/><button className="rounded-xl bg-teal-800 px-5 font-semibold text-white">Search</button></form>
 {loading?<LoadingSpinner/>:<div className="overflow-x-auto rounded-2xl border border-slate-200 bg-white"><table className="w-full min-w-[720px] text-left text-sm"><thead className="bg-slate-50 text-xs uppercase text-slate-500"><tr><th className="px-5 py-4">Name</th><th className="px-5 py-4">Email</th><th className="px-5 py-4">Role</th><th className="px-5 py-4">Status</th><th className="px-5 py-4">Joined</th><th className="px-5 py-4">Action</th></tr></thead><tbody>{data?.content?.map(c=><tr key={c.id} className="border-t border-slate-100"><td className="px-5 py-4 font-semibold">{c.fullName}</td><td className="px-5 py-4">{c.email}</td><td className="px-5 py-4">{c.role}</td><td className="px-5 py-4">{c.enabled?"Enabled":"Disabled"}</td><td className="px-5 py-4">{dateTime(c.createdAt)}</td><td className="px-5 py-4"><button onClick={()=>toggleCustomer(c)} className="rounded-lg border px-3 py-1 text-xs">{c.enabled?"Disable":"Enable"}</button></td></tr>)}</tbody></table><div className="flex items-center justify-between border-t p-4 text-sm"><span>Page {(data?.number||0)+1} / {Math.max(data?.totalPages||1,1)}</span><div className="flex gap-2"><button disabled={page===0} onClick={()=>setPage(p=>p-1)} className="rounded-lg border px-3 py-2 disabled:opacity-40">Previous</button><button disabled={!data||page+1>=data.totalPages} onClick={()=>setPage(p=>p+1)} className="rounded-lg border px-3 py-2 disabled:opacity-40">Next</button></div></div></div>}
 </div>;
}
