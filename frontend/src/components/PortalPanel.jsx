import { Car, IdCard, QrCode, ShieldCheck, UserCheck } from "lucide-react";

const items = [
  { title: "Student Portal", icon: IdCard, lines: ["Register vehicle", "Reserve smart slot", "Generate QR pass"] },
  { title: "Faculty Access", icon: UserCheck, lines: ["Priority allocation", "Reserved zones", "Fast gate entry"] },
  { title: "Security Console", icon: ShieldCheck, lines: ["ANPR verification", "QR scanning", "Blacklist alerts"] },
  { title: "Visitor Pass", icon: Car, lines: ["Temporary pass", "Main gate routing", "Digital identity"] }
];

export function PortalPanel() {
  return (
    <section className="grid gap-3 md:grid-cols-4">
      {items.map((item) => (
        <div key={item.title} className="rounded-lg border border-slate-200 bg-white p-4 shadow-sm">
          <div className="flex items-center gap-2">
            <item.icon className="text-cyan-500" size={20} />
            <h3 className="font-black text-slate-900">{item.title}</h3>
          </div>
          <ul className="mt-3 space-y-2 text-sm text-slate-600">
            {item.lines.map((line) => <li key={line} className="flex items-center gap-2"><QrCode size={14} />{line}</li>)}
          </ul>
        </div>
      ))}
    </section>
  );
}
