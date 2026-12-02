import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Navbar({ admin = false }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  function signOut() { logout(); navigate("/login"); }
  return <header className="sticky top-0 z-20 border-b border-slate-200 bg-white/95 backdrop-blur">
    <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-4 sm:px-6">
      <div className="flex items-center gap-3"><div className="grid h-10 w-10 place-items-center rounded-xl bg-teal-800 text-lg font-bold text-white">N</div><div><p className="font-bold tracking-tight text-slate-900">Northstar Bank</p><p className="text-xs text-slate-500">{admin ? "Administration" : "Digital banking"}</p></div></div>
      <div className="flex items-center gap-3"><div className="hidden text-right sm:block"><p className="text-sm font-semibold text-slate-800">{user?.fullName}</p><p className="text-xs text-slate-500">{user?.role}</p></div><button onClick={signOut} className="rounded-lg border border-slate-300 px-3 py-2 text-sm font-semibold text-slate-700 hover:bg-slate-100">Sign out</button></div>
    </div>
  </header>;
}
