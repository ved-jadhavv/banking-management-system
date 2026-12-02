import { NavLink } from "react-router-dom";

const customerLinks = [["Overview", "/customer"], ["My accounts", "/customer/accounts"], ["Transfer money", "/customer/transfer"], ["Transactions", "/customer/transactions"], ["Profile", "/customer/profile"]];
const adminLinks = [["Overview", "/admin"], ["Customers", "/admin/customers"], ["Accounts", "/admin/accounts"], ["Transactions", "/admin/transactions"]];

export default function Sidebar({ admin = false }) {
  return <aside className="rounded-2xl border border-slate-200 bg-white p-3 shadow-sm"><p className="px-3 pb-2 pt-1 text-xs font-bold uppercase tracking-wider text-slate-400">Menu</p><nav className="flex gap-2 overflow-x-auto lg:flex-col">{(admin ? adminLinks : customerLinks).map(([label, path]) => <NavLink key={path} to={path} end className={({ isActive }) => `whitespace-nowrap rounded-xl px-3 py-2.5 text-sm font-medium transition ${isActive ? "bg-teal-800 text-white" : "text-slate-600 hover:bg-slate-100"}`}>{label}</NavLink>)}</nav></aside>;
}
