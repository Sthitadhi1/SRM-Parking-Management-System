import { Zap } from "lucide-react";

const positions = ["col-span-2", "", "", "col-span-2", "", "", "", "col-span-2", ""];

export function CampusMap({ zones }) {
  return (
    <section className="rounded-lg border border-slate-200 bg-white p-4 shadow-sm">
      <div className="flex items-center justify-between gap-3">
        <h2 className="text-lg font-black text-slate-900">Smart Parking Zone Map</h2>
        <span className="rounded-md bg-cyan-300 px-3 py-1 text-xs font-bold text-slate-950">LIVE</span>
      </div>
      <div className="mt-4 grid grid-cols-2 gap-3 md:grid-cols-4">
        {zones.map((zone, index) => {
          const high = zone.occupancyPercent > 75;
          const mid = zone.occupancyPercent > 60;
          return (
            <div key={zone.zoneName} className={`${positions[index] || ""} rounded-lg border border-slate-200 p-3`}>
              <div className={`map-slot ${high ? "bg-rose-100 text-rose-700" : mid ? "bg-amber-100 text-amber-700" : "bg-emerald-100 text-emerald-700"}`}>
                {zone.zoneName.replace(" Parking", "")}
              </div>
              <div className="mt-3 flex items-center justify-between text-sm">
                <span className="font-bold">{zone.available} free</span>
                <span>{zone.occupancyPercent}%</span>
              </div>
              <div className="mt-2 h-2 rounded-full bg-slate-100">
                <div className={`h-2 rounded-full ${high ? "bg-rose-500" : mid ? "bg-amber-500" : "bg-emerald-500"}`} style={{ width: `${zone.occupancyPercent}%` }} />
              </div>
              <div className="mt-2 flex items-center justify-between text-xs text-slate-500">
                <span>{zone.nearestGate}</span>
                {zone.evEnabled && <Zap size={14} className="text-emerald-500" />}
              </div>
            </div>
          );
        })}
      </div>
    </section>
  );
}
