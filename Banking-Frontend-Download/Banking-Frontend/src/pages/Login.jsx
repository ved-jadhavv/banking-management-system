import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { getApiError } from "../api/client";
import ErrorMessage from "../components/ErrorMessage";

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: "", password: "" });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  async function submit(event) {
    event.preventDefault(); setError(""); setLoading(true);
    try { const result = await login(form); navigate(result.role === "ADMIN" ? "/admin" : "/customer"); }
    catch (e) { setError(getApiError(e)); } finally { setLoading(false); }
  }
  return <div className="grid min-h-screen bg-slate-950 lg:grid-cols-2">
    <section className="hidden flex-col justify-between bg-gradient-to-br from-teal-950 via-slate-900 to-slate-950 p-12 text-white lg:flex"><div className="flex items-center gap-3"><div className="grid h-11 w-11 place-items-center rounded-xl bg-teal-500 text-xl font-bold">N</div><span className="text-xl font-bold">Northstar Bank</span></div><div className="max-w-lg"><p className="mb-4 text-sm font-semibold uppercase tracking-[0.25em] text-teal-300">Banking made clear</p><h1 className="text-5xl font-bold leading-tight">Your money. Your plans. One secure place.</h1><p className="mt-6 text-lg leading-8 text-slate-300">A simple simulated banking portal for accounts, transfers and transaction history.</p></div><p className="text-xs text-slate-500">Demonstration application — not connected to real banking networks.</p></section>
    <section className="flex items-center justify-center px-5 py-12"><form onSubmit={submit} className="w-full max-w-md rounded-3xl bg-white p-8 shadow-2xl"><div className="mb-8"><p className="text-sm font-bold uppercase tracking-widest text-teal-700">Welcome back</p><h2 className="mt-2 text-3xl font-bold text-slate-900">Sign in</h2><p className="mt-2 text-sm text-slate-500">Access your banking dashboard.</p></div>
      <ErrorMessage message={error} /><label className="mb-2 block text-sm font-semibold text-slate-700">Email</label><input type="email" required autoComplete="username" value={form.email} onChange={e=>setForm({...form,email:e.target.value})} className="mb-5 w-full rounded-xl border border-slate-300 px-4 py-3 outline-none focus:border-teal-700 focus:ring-2 focus:ring-teal-100" placeholder="you@example.com" />
      <label className="mb-2 block text-sm font-semibold text-slate-700">Password</label><input type="password" required autoComplete="current-password" value={form.password} onChange={e=>setForm({...form,password:e.target.value})} className="mb-6 w-full rounded-xl border border-slate-300 px-4 py-3 outline-none focus:border-teal-700 focus:ring-2 focus:ring-teal-100" placeholder="Your password" />
      <button disabled={loading} className="w-full rounded-xl bg-teal-800 px-4 py-3 font-semibold text-white hover:bg-teal-900 disabled:opacity-60">{loading ? "Signing in..." : "Sign in"}</button><p className="mt-6 text-center text-sm text-slate-500">New customer? <Link to="/register" className="font-bold text-teal-800 hover:underline">Create an account</Link></p>
    </form></section>
  </div>;
}
