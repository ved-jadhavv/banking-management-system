export default function LoadingSpinner({ label = "Loading..." }) {
  return <div className="flex items-center justify-center gap-3 py-10 text-sm text-slate-500" role="status">
    <span className="h-6 w-6 animate-spin rounded-full border-2 border-teal-700 border-t-transparent" />{label}
  </div>;
}
