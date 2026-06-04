import React, { useEffect, useMemo, useState } from "react";
import { Activity, BellRing, BrainCircuit, CalendarClock, CarFront, KeyRound, Layers3, QrCode, ShieldCheck, Zap } from "lucide-react";
import { Area, AreaChart, Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { motion } from "framer-motion";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
import "./index.css";
import { api, fallbackSlots, fallbackZones, websocketEndpoint } from "./lib/api";
import { ParkingDigitalTwin } from "./components/ParkingDigitalTwin";

function Metric({ icon: Icon, label, value, detail }) {
  return (
    <motion.div initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} className="rounded-lg border border-cyan-400/15 bg-white/[0.06] p-4 shadow-2xl shadow-cyan-950/20">
      <div className="flex items-start justify-between gap-3">
        <div>
          <p className="text-xs font-black uppercase tracking-wide text-cyan-200/80">{label}</p>
          <p className="mt-2 text-3xl font-black text-white">{value}</p>
          <p className="mt-1 text-sm text-slate-400">{detail}</p>
        </div>
        <div className="rounded-md bg-cyan-400/10 p-2 text-cyan-200"><Icon size={20} /></div>
      </div>
    </motion.div>
  );
}

function BookingPanel({ zones, onReserve }) {
  const [zone, setZone] = useState("Zone A");
  const [vehicleType, setVehicleType] = useState("SEDAN");
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10));
  const [start, setStart] = useState("09:00");
  const [end, setEnd] = useState("11:00");

  return (
    <section className="rounded-lg border border-violet-400/20 bg-white/[0.06] p-4">
      <div className="flex items-center gap-2">
        <CalendarClock className="text-violet-300" size={20} />
        <h2 className="text-lg font-black text-white">Smart Booking Calendar</h2>
      </div>
      <div className="mt-4 grid gap-3 md:grid-cols-5">
        <select value={zone} onChange={(e) => setZone(e.target.value)} className="rounded-md border border-slate-700 bg-[#07111f] p-3 text-white">
          {zones.map((item) => <option key={item.zoneName}>{item.zoneName}</option>)}
        </select>
        <select value={vehicleType} onChange={(e) => setVehicleType(e.target.value)} className="rounded-md border border-slate-700 bg-[#07111f] p-3 text-white">
          <option>BIKE</option><option>SEDAN</option><option>SUV</option><option>EV</option>
        </select>
        <input value={date} onChange={(e) => setDate(e.target.value)} type="date" className="rounded-md border border-slate-700 bg-[#07111f] p-3 text-white" />
        <input value={start} onChange={(e) => setStart(e.target.value)} type="time" className="rounded-md border border-slate-700 bg-[#07111f] p-3 text-white" />
        <input value={end} onChange={(e) => setEnd(e.target.value)} type="time" className="rounded-md border border-slate-700 bg-[#07111f] p-3 text-white" />
      </div>
      <div className="mt-4 grid gap-2 md:grid-cols-12">
        {Array.from({ length: 12 }, (_, index) => (
          <div key={index} className={`h-12 rounded-md border text-center text-xs font-bold leading-[3rem] ${index % 4 === 0 ? "border-amber-400/50 bg-amber-400/20 text-amber-100" : index % 5 === 0 ? "border-rose-400/50 bg-rose-400/20 text-rose-100" : "border-emerald-400/50 bg-emerald-400/20 text-emerald-100"}`}>
            {8 + index}:00
          </div>
        ))}
      </div>
      <button onClick={() => onReserve({
        vehicleId: 1,
        preferredZone: zone,
        role: "STUDENT",
        needsEvCharging: vehicleType === "EV",
        reservedFrom: `${date}T${start}:00`,
        reservedUntil: `${date}T${end}:00`
      })} className="mt-4 rounded-md bg-cyan-300 px-5 py-3 font-black text-[#07111f] hover:bg-cyan-200">
        Reserve optimized slot
      </button>
    </section>
  );
}

export default function App() {
  const [summary, setSummary] = useState(null);
  const [zones, setZones] = useState(fallbackZones);
  const [slots, setSlots] = useState(fallbackSlots);
  const [predictions, setPredictions] = useState([]);
  const [booking, setBooking] = useState(null);

  useEffect(() => {
    api.dashboard().then(setSummary);
    api.zones().then(setZones);
    api.slots().then((data) => setSlots(data.map((slot, index) => ({
      ...slot,
      status: slot.status === "AVAILABLE" && index % 13 === 0 ? "EV_CHARGING" : slot.status,
      spaceUnits: slot.spaceUnits || (slot.vehicleType === "BIKE" ? 1 : slot.vehicleType === "FOUR_WHEELER" ? 2 : 3)
    }))));
    api.predictions().then(setPredictions);
    const timer = setInterval(() => {
      setSlots((current) => current.map((slot, index) => index === Math.floor(Date.now() / 3500) % current.length
        ? { ...slot, status: slot.status === "AVAILABLE" ? "RESERVED" : "AVAILABLE" }
        : slot));
    }, 3500);

    const client = new Client({
      webSocketFactory: () => new SockJS(websocketEndpoint()),
      reconnectDelay: 4000,
      debug: () => {}
    });
    client.onConnect = () => {
      client.subscribe("/topic/parking/availability", (message) => {
        const liveZones = JSON.parse(message.body);
        setZones(liveZones);
      });
      client.subscribe("/topic/parking/slots", (message) => {
        const liveSlots = JSON.parse(message.body);
        setSlots(liveSlots);
      });
    };
    client.activate();

    return () => {
      clearInterval(timer);
      client.deactivate();
    };
  }, []);

  const chartData = useMemo(() => zones.map((zone) => ({
    name: zone.zoneName,
    utilization: zone.spaceUtilization || zone.occupancyPercent,
    free: zone.available
  })), [zones]);

  async function reserve(payload) {
    const result = await api.reserve(payload);
    setBooking(result);
    setSlots((current) => current.map((slot) => slot.zoneName === payload.preferredZone && slot.status === "AVAILABLE"
      ? { ...slot, status: "RESERVED" }
      : slot));
  }

  return (
    <main className="min-h-screen bg-[#07111f] text-slate-100">
      <header className="border-b border-cyan-400/10 bg-[radial-gradient(circle_at_top_left,#12345b_0,#07111f_48%)]">
        <div className="mx-auto flex max-w-7xl flex-col gap-6 px-4 py-6 md:flex-row md:items-center md:justify-between">
          <div>
            <div className="flex items-center gap-3">
              <div className="rounded-lg bg-cyan-300 p-3 text-[#07111f]"><Layers3 size={30} /></div>
              <div>
                <p className="text-sm font-bold text-cyan-200">Smart Parking Reservation and Space Optimization System</p>
                <h1 className="text-2xl font-black text-white md:text-4xl">Real-Time Intelligent Parking Platform</h1>
              </div>
            </div>
            <p className="mt-3 max-w-3xl text-sm text-slate-300 md:text-base">
              Generic smart-city digital twin for students, professors, visitors, security teams, and admins. No real campus photos or exact building replicas.
            </p>
          </div>
          <div className="rounded-lg border border-cyan-300/20 bg-cyan-300/10 px-4 py-3">
            <p className="text-xs font-black uppercase text-cyan-200">AI allocation state</p>
            <p className="text-xl font-black text-cyan-100">{summary?.aiStatus || "OPTIMIZING"}</p>
          </div>
        </div>
      </header>

      <div className="mx-auto max-w-7xl space-y-5 px-4 py-5">
        <section className="grid gap-3 md:grid-cols-4">
          <Metric icon={CarFront} label="Registered Vehicles" value={summary?.totalVehicles ?? 428} detail="Bike, sedan, SUV, EV" />
          <Metric icon={Activity} label="Occupied Slots" value={summary?.occupiedSlots ?? 213} detail={`${summary?.campusOccupancyPercent ?? 56.1}% live load`} />
          <Metric icon={BrainCircuit} label="Active Bookings" value={summary?.activePasses ?? 96} detail="QR pass ready" />
          <Metric icon={ShieldCheck} label="Security Alerts" value={summary?.alertsToday ?? 4} detail="Entry and QR checks" />
        </section>

        <section className="rounded-lg border border-cyan-400/15 bg-white/[0.04] p-4">
          <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
            <h2 className="text-xl font-black text-white">Interactive 3D Smart Parking Digital Twin</h2>
            <div className="flex gap-2 text-xs font-bold text-slate-300">
              <span className="rounded bg-emerald-400/20 px-2 py-1 text-emerald-200">Available</span>
              <span className="rounded bg-rose-400/20 px-2 py-1 text-rose-200">Occupied</span>
              <span className="rounded bg-amber-400/20 px-2 py-1 text-amber-200">Reserved</span>
              <span className="rounded bg-sky-400/20 px-2 py-1 text-sky-200">EV</span>
            </div>
          </div>
          <ParkingDigitalTwin slots={slots} />
        </section>

        <BookingPanel zones={zones} onReserve={reserve} />

        <section className="grid gap-3 md:grid-cols-2 xl:grid-cols-3">
          {zones.map((zone) => (
            <motion.div key={zone.zoneName} initial={{ opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }} className="rounded-lg border border-cyan-400/15 bg-white/[0.055] p-4">
              <div className="flex items-start justify-between gap-3">
                <div>
                  <p className="text-xs font-black uppercase tracking-wide text-cyan-200/80">{zone.zoneType}</p>
                  <h3 className="mt-1 text-xl font-black text-white">{zone.zoneName}</h3>
                </div>
                <span className="rounded-md border border-emerald-300/25 bg-emerald-300/10 px-2 py-1 text-sm font-black text-emerald-200">{zone.available} free</span>
              </div>
              <div className="mt-4 h-2 overflow-hidden rounded bg-slate-900">
                <div className="h-full bg-cyan-300" style={{ width: `${Math.min(100, zone.spaceUtilization || zone.occupancyPercent || 0)}%` }} />
              </div>
              <div className="mt-4 grid grid-cols-3 gap-2 text-sm">
                <div className="rounded-md bg-black/20 p-2">
                  <p className="text-slate-500">Reserved</p>
                  <p className="font-black text-amber-200">{zone.reserved ?? 0}</p>
                </div>
                <div className="rounded-md bg-black/20 p-2">
                  <p className="text-slate-500">Vehicles</p>
                  <p className="font-black text-white">{zone.vehicleCount ?? zone.occupied}</p>
                </div>
                <div className="rounded-md bg-black/20 p-2">
                  <p className="text-slate-500">Next</p>
                  <p className="font-black text-cyan-100">{zone.nextAvailableAt || "Now"}</p>
                </div>
              </div>
            </motion.div>
          ))}
        </section>

        {booking && (
          <div className="rounded-lg border border-emerald-400/25 bg-emerald-400/10 p-4 text-emerald-100">
            <div className="flex items-center gap-2 font-black"><QrCode size={18} /> Booking confirmed</div>
            <p className="mt-2 text-sm">QR payload: <span className="font-mono">{booking.qrPayload}</span></p>
          </div>
        )}

        <section className="grid gap-4 lg:grid-cols-2">
          <div className="rounded-lg border border-cyan-400/15 bg-white/[0.05] p-4">
            <h2 className="text-lg font-black text-white">Space Utilization Analytics</h2>
            <div className="mt-4 h-72">
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={chartData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#1e3658" />
                  <XAxis dataKey="name" tick={{ fontSize: 11, fill: "#94a3b8" }} />
                  <YAxis tick={{ fill: "#94a3b8" }} />
                  <Tooltip contentStyle={{ background: "#0d1b2f", border: "1px solid #164e63", color: "#fff" }} />
                  <Area type="monotone" dataKey="utilization" stroke="#20e3ff" fill="#164e63" />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          </div>

          <div className="rounded-lg border border-cyan-400/15 bg-white/[0.05] p-4">
            <h2 className="text-lg font-black text-white">Future Free Slot Forecast</h2>
            <div className="mt-4 h-72">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={chartData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#1e3658" />
                  <XAxis dataKey="name" tick={{ fontSize: 11, fill: "#94a3b8" }} />
                  <YAxis tick={{ fill: "#94a3b8" }} />
                  <Tooltip contentStyle={{ background: "#0d1b2f", border: "1px solid #164e63", color: "#fff" }} />
                  <Bar dataKey="free" fill="#8b5cf6" radius={[6, 6, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>
        </section>

        <section className="grid gap-3 lg:grid-cols-3">
          {predictions.map((prediction) => (
            <div key={prediction.zoneName} className="rounded-lg border border-violet-400/15 bg-white/[0.06] p-4">
              <div className="flex items-center gap-2">
                <Zap className="text-violet-300" size={19} />
                <h3 className="font-black text-white">{prediction.zoneName}</h3>
              </div>
              <p className="mt-3 text-3xl font-black text-cyan-100">{prediction.predictedOccupancyPercent}%</p>
              <p className="mt-1 text-sm text-slate-400">Peak window: {prediction.peakWindow}</p>
              <p className="mt-3 rounded-md bg-black/20 p-3 text-sm font-semibold text-slate-200">{prediction.recommendation}</p>
            </div>
          ))}
        </section>

        <footer className="flex flex-col gap-3 rounded-lg border border-cyan-400/15 bg-white/[0.05] p-4 text-slate-200 md:flex-row md:items-center md:justify-between">
          <div className="flex items-center gap-2"><BellRing className="text-cyan-300" size={18} /> Notifications: booking confirmation, reminders, expiry alerts, and availability alerts.</div>
          <div className="flex items-center gap-2"><KeyRound className="text-violet-300" size={18} /> Roles: Student | Professor | Visitor | Security | Admin</div>
        </footer>
      </div>
    </main>
  );
}
