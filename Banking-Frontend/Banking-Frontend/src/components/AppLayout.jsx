import { Outlet } from "react-router-dom";
import Navbar from "./Navbar";
import Sidebar from "./Sidebar";

export default function AppLayout({ admin = false }) {
  return <div className="min-h-screen bg-slate-50">
    <Navbar admin={admin} />
    <div className="mx-auto grid max-w-7xl gap-6 px-4 py-6 sm:px-6 lg:grid-cols-[220px_1fr]">
      <Sidebar admin={admin} />
      <main className="min-w-0"><Outlet /></main>
    </div>
    <footer className="py-6 text-center text-xs text-slate-400">Simulated banking application · No real bank or payment network connected</footer>
  </div>;
}
