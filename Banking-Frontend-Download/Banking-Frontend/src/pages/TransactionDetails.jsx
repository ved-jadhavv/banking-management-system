import { useEffect,useState } from "react";
import { Link,useParams } from "react-router-dom";
import { getTransaction } from "../api/transactionApi";
import { getApiError } from "../api/client";
import LoadingSpinner from "../components/LoadingSpinner";
import ErrorMessage from "../components/ErrorMessage";
import { money,dateTime } from "../utils";

export default function TransactionDetails(){
  const { referenceNumber }=useParams();const [data,setData]=useState(null);const [error,setError]=useState("");const [loading,setLoading]=useState(true);
  useEffect(()=>{getTransaction(referenceNumber).then(setData).catch(e=>setError(getApiError(e))).finally(()=>setLoading(false));},[referenceNumber]);
  return <div className="max-w-2xl"><Link to="/customer/transactions" className="text-sm font-semibold text-teal-800 hover:underline">← Back to transactions</Link><p className="mt-5 text-sm font-semibold uppercase tracking-widest text-teal-700">Transaction record</p><h1 className="mb-6 mt-1 break-all text-2xl font-bold">Transaction details</h1><ErrorMessage message={error}/>{loading?<LoadingSpinner/>:data&&<section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"><p className="text-sm text-slate-500">Transaction amount</p><p className="mt-1 text-3xl font-bold">{money(data.amount)}</p><div className="mt-6 grid gap-4 sm:grid-cols-2">{[["Reference",data.referenceNumber],["Type",data.type],["Status",data.status],["Date",dateTime(data.createdAt)],["From account",data.fromAccountNumber||"—"],["To account",data.toAccountNumber||"—"],["Description",data.description||"—"]].map(([label,value])=><div key={label} className="rounded-xl bg-slate-50 p-4"><p className="text-xs font-bold uppercase tracking-wide text-slate-400">{label}</p><p className="mt-1 break-all text-sm font-semibold text-slate-800">{value}</p></div>)}</div></section>}</div>;
}
