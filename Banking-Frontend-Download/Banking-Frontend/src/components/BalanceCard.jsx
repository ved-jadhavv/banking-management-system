import { money } from "../utils";
export default function BalanceCard({ title = "Available balance", balance, accountNumber }) {
  return <div className="rounded-2xl bg-gradient-to-br from-teal-950 to-teal-800 p-6 text-white shadow-lg"><p className="text-sm font-medium text-teal-100">{title}</p><p className="mt-3 text-3xl font-bold tracking-tight">{money(balance)}</p>{accountNumber && <p className="mt-4 font-mono text-sm tracking-wider text-teal-100">{accountNumber}</p>}</div>;
}
