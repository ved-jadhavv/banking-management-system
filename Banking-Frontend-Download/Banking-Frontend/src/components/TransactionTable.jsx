import { money, dateTime } from "../utils";
export default function TransactionTable({ transactions = [] }) {
  if (!transactions.length) return <p className="text-sm text-slate-500">No transactions yet.</p>;
  return <div className="overflow-x-auto"><table className="w-full min-w-[620px] text-left text-sm"><thead className="text-xs uppercase text-slate-400"><tr><th className="pb-3">Reference</th><th>Type</th><th>Amount</th><th>Date</th><th>Status</th></tr></thead><tbody>{transactions.map(t => <tr key={t.referenceNumber} className="border-t border-slate-100"><td className="py-3 font-mono text-xs">{t.referenceNumber}</td><td>{t.type}</td><td className="font-semibold">{money(t.amount)}</td><td>{dateTime(t.createdAt)}</td><td>{t.status}</td></tr>)}</tbody></table></div>;
}
