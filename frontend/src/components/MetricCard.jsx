import { motion } from "framer-motion";

export function MetricCard({ icon: Icon, label, value, tone = "bg-white", detail }) {
  return (
    <motion.div initial={{ opacity: 0, y: 12 }} animate={{ opacity: 1, y: 0 }} className={`${tone} rounded-lg border border-slate-200 p-4 shadow-sm`}>
      <div className="flex items-start justify-between gap-3">
        <div>
          <p className="text-xs font-semibold uppercase tracking-wide text-slate-500">{label}</p>
          <p className="mt-2 text-3xl font-black text-slate-950">{value}</p>
          {detail && <p className="mt-1 text-sm text-slate-600">{detail}</p>}
        </div>
        {Icon && <div className="rounded-md bg-slate-950 p-2 text-white"><Icon size={20} /></div>}
      </div>
    </motion.div>
  );
}
