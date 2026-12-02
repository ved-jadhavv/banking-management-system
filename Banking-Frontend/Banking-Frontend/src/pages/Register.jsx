import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { getApiError } from "../api/client";
import ErrorMessage from "../components/ErrorMessage";

export default function Register() {
  const { register } = useAuth(); const navigate = useNavigate();
  const [form,setForm]=useState({fullName:"",email:"",password:"",accountType:"SAVINGS"});
  const [error,setError]=useState(""); const [loading,setLoading]=useState(false);
  async function submit(e){e.preventDefault();setError("");setLoading(true);try{await register(form);navigate("/customer");}catch(err){setError(getApiError(err));}finally{setLoading(false);}}
  return <div className="flex min-h-screen items-center justify-center bg-slate-950 px-4 py-10"><form onSubmit={submit} className="w-full max-w-lg rounded-3xl bg-white p-8 shadow-2xl"><div className="mb-7"><p className="text-sm font-bold uppercase tracking-widest text-teal-700">Northstar Bank</p><h1 className="mt-2 text-3xl font-bold text-slate-900">Create your account</h1><p className="mt-2 text-sm text-slate-500">Your first account will be created automatically.</p></div><ErrorMessage message={error}/>
    <label className="mb-1 block text-sm font-semibold">Full name</label><input required maxLength="120" value={form.fullName} onChange={e=>setForm({...form,fullName:e.target.value})} className="mb-4 w-full rounded-xl border border-slate-300 px-4 py-3" />
    <label className="mb-1 block text-sm font-semibold">Email</label><input type="email" required value={form.email} onChange={e=>setForm({...form,email:e.target.value})} className="mb-4 w-full rounded-xl border border-slate-300 px-4 py-3" />
    <label className="mb-1 block text-sm font-semibold">Password (minimum 8 characters)</label><input type="password" minLength="8" required value={form.password} onChange={e=>setForm({...form,password:e.target.value})} className="mb-4 w-full rounded-xl border border-slate-300 px-4 py-3" />
    <label className="mb-1 block text-sm font-semibold">Account type</label><select value={form.accountType} onChange={e=>setForm({...form,accountType:e.target.value})} className="mb-6 w-full rounded-xl border border-slate-300 bg-white px-4 py-3"><option value="SAVINGS">Savings</option><option value="CURRENT">Current</option></select>
    <button disabled={loading} className="w-full rounded-xl bg-teal-800 px-4 py-3 font-semibold text-white hover:bg-teal-900 disabled:opacity-60">{loading?"Creating account...":"Register"}</button><p className="mt-5 text-center text-sm text-slate-500">Already registered? <Link to="/login" className="font-bold text-teal-800">Sign in</Link></p>
    <p className="mt-5 text-xs leading-5 text-slate-400">Public registration always creates a CUSTOMER account. Administrator accounts are provisioned separately by the server.</p></form></div>;
}
