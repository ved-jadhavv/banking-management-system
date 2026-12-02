import { useEffect,useState } from "react";
import { Link } from "react-router-dom";
import { getMyTransactions } from "../api/transactionApi";
import { getApiError } from "../api/client";
import LoadingSpinner from "../components/LoadingSpinner";
import ErrorMessage from "../components/ErrorMessage";
import { money,dateTime } from "../utils";

export default function TransactionHistory(){
 const [page,setPage]=useState(0);const [type,setType]=useState("");const [fromDate,setFromDate]=useState("");const [toDate,setToDate]=useState("");
 const [data,setData]=useState(null);const [error,setError]=useState("");const [loading,setLoading]=useState(true);
 useEffect(()=>{
  setLoading(true);setError("");
  const filters={...(type?{type}:{}),...(fromDate?{fromDate:new Date(`${fromDate}T00:00:00`).toISOString()}:{}),...(toDate?{toDate:new Date(`${toDate}T23:59:59.999`).toISOString()}:{})};
  getMyTransactions(page,10,filters).then(setData).catch(e=>setError(getApiError(e))).finally(()=>setLoading(false));
 },[page,type,fromDate,toDate]);
 return <div><p className="text-sm font-semibold uppercase tracking-widest text-teal-700">Activity</p><h1 className="mb-6 mt-1 text-3xl font-bold">Transaction history</h1>
  <div className="mb-4 flex flex-wrap items-center gap-3"><label className="text-sm font-semibold">Type</label><select value={type} onChange={e=>{setType(e.target.value);setPage(0);}} className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"><option value="">All transactions</option><option value="TRANSFER">Transfer</option><option value="DEPOSIT">Deposit</option><option value="WITHDRAWAL">Withdrawal</option></select><label className="text-sm font-semibold">From</label><input type="date" value={fromDate} onChange={e=>{setFromDate(e.target.value);setPage(0);}} className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"/><label className="text-sm font-semibold">To</label><input type="date" value={toDate} onChange={e=>{setToDate(e.target.value);setPage(0);}} className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"/><button onClick={()=>{setType("");setFromDate("");setToDate("");setPage(0);}} className="rounded-lg border px-3 py-2 text-sm">Clear filters</button></div>
  <ErrorMessage message={error}/>{loading?<LoadingSpinner/>:<div className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm"><div className="overflow-x-auto"><table className="w-full min-w-[760px] text-left text-sm"><thead className="bg-slate-50 text-xs uppercase tracking-wide text-slate-500"><tr><th className="px-5 py-4">Reference</th><th className="px-5 py-4">Type</th><th className="px-5 py-4">Amount</th><th className="px-5 py-4">From</th><th className="px-5 py-4">To</th><th className="px-5 py-4">Date</th><th className="px-5 py-4">Status</th></tr></thead><tbody>{data?.content?.map(t=><tr key={t.referenceNumber} className="border-t border-slate-100"><td className="px-5 py-4 font-mono text-xs"><Link className="text-teal-800 hover:underline" to={`/customer/transactions/${encodeURIComponent(t.referenceNumber)}`}>{t.referenceNumber}</Link></td><td className="px-5 py-4">{t.type}</td><td className="px-5 py-4 font-bold">{money(t.amount)}</td><td className="px-5 py-4 font-mono text-xs">{t.fromAccountNumber||"—"}</td><td className="px-5 py-4 font-mono text-xs">{t.toAccountNumber||"—"}</td><td className="px-5 py-4">{dateTime(t.createdAt)}</td><td className="px-5 py-4">{t.status}</td></tr>)}</tbody></table></div>
   {!data?.content?.length&&<p className="p-6 text-sm text-slate-500">No transactions found.</p>}<div className="flex items-center justify-between border-t border-slate-100 px-5 py-4 text-sm"><span className="text-slate-500">Page {(data?.number||0)+1} of {Math.max(data?.totalPages||1,1)}</span><div className="flex gap-2"><button disabled={page===0} onClick={()=>setPage(p=>p-1)} className="rounded-lg border px-3 py-2 disabled:opacity-40">Previous</button><button disabled={!data||page+1>=data.totalPages} onClick={()=>setPage(p=>p+1)} className="rounded-lg border px-3 py-2 disabled:opacity-40">Next</button></div></div></div>}</div>;
}
