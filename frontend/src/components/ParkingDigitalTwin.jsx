import { Canvas } from "@react-three/fiber";
import { OrbitControls, Text } from "@react-three/drei";
import { useMemo, useState } from "react";
import * as THREE from "three";

const statusColor = {
  AVAILABLE: "#2af598",
  OCCUPIED: "#fb7185",
  RESERVED: "#fbbf24",
  EV_CHARGING: "#38bdf8",
  MAINTENANCE: "#94a3b8"
};

function Vehicle({ type, color }) {
  const width = type === "BIKE" ? 0.45 : type === "SEDAN" ? 0.8 : 1.05;
  const length = type === "BIKE" ? 0.95 : type === "SEDAN" ? 1.65 : 2.1;
  const height = type === "BIKE" ? 0.22 : type === "SUV" ? 0.55 : 0.42;
  return (
    <group position={[0, height / 2 + 0.04, 0]}>
      <mesh>
        <boxGeometry args={[width, height, length]} />
        <meshStandardMaterial color={color} metalness={0.25} roughness={0.38} />
      </mesh>
      {type !== "BIKE" && (
        <mesh position={[0, height * 0.65, -length * 0.1]}>
          <boxGeometry args={[width * 0.72, height * 0.55, length * 0.45]} />
          <meshStandardMaterial color="#dbeafe" transparent opacity={0.5} />
        </mesh>
      )}
    </group>
  );
}

function Slot({ slot, position, selected, onSelect }) {
  const color = statusColor[slot.status] || statusColor.AVAILABLE;
  const occupied = slot.status === "OCCUPIED" || slot.status === "RESERVED" || slot.status === "EV_CHARGING";
  const scaleZ = slot.spaceUnits >= 3 ? 1.18 : slot.spaceUnits === 2 ? 1 : 0.72;
  return (
    <group position={position} onClick={(event) => { event.stopPropagation(); onSelect(slot); }}>
      <mesh position={[0, 0.015, 0]} scale={[0.92, 1, scaleZ]}>
        <boxGeometry args={[1.4, 0.03, 1.9]} />
        <meshStandardMaterial color={color} emissive={color} emissiveIntensity={selected ? 0.45 : 0.12} />
      </mesh>
      <lineSegments position={[0, 0.04, 0]} scale={[0.96, 1, scaleZ]}>
        <edgesGeometry args={[new THREE.BoxGeometry(1.4, 0.04, 1.9)]} />
        <lineBasicMaterial color={selected ? "#ffffff" : "#263b58"} />
      </lineSegments>
      {occupied && <Vehicle type={slot.vehicleType} color={color} />}
    </group>
  );
}

export function ParkingDigitalTwin({ slots }) {
  const [selected, setSelected] = useState(slots[0]);
  const normalized = useMemo(() => slots.slice(0, 72), [slots]);

  return (
    <div className="grid gap-3 lg:grid-cols-[1fr_260px]">
      <div className="h-[520px] overflow-hidden rounded-lg border border-cyan-400/20 bg-[#07111f]">
        <Canvas camera={{ position: [7, 8, 10], fov: 48 }}>
          <ambientLight intensity={0.55} />
          <directionalLight position={[6, 10, 5]} intensity={1.15} />
          <fog attach="fog" args={["#07111f", 16, 32]} />
          <mesh rotation={[-Math.PI / 2, 0, 0]} position={[0, -0.02, 0]}>
            <planeGeometry args={[18, 18]} />
            <meshStandardMaterial color="#0b1728" />
          </mesh>
          <mesh position={[0, 0.01, 0]}>
            <boxGeometry args={[2.0, 0.02, 16]} />
            <meshStandardMaterial color="#111827" />
          </mesh>
          {normalized.map((slot, index) => {
            const row = Math.floor(index / 12);
            const col = index % 12;
            const side = row % 2 === 0 ? -1 : 1;
            const x = (col - 5.5) * 1.45;
            const z = (Math.floor(row / 2) - 1.5) * 3.3 + side * 1.05;
            return <Slot key={slot.slotCode || index} slot={slot} position={[x, 0, z]} selected={selected?.id === slot.id} onSelect={setSelected} />;
          })}
          <Text position={[0, 0.08, -8.4]} rotation={[-Math.PI / 2, 0, 0]} fontSize={0.35} color="#20e3ff">ENTRY LANE</Text>
          <OrbitControls enablePan enableZoom enableRotate maxPolarAngle={Math.PI / 2.1} />
        </Canvas>
      </div>
      <aside className="rounded-lg border border-cyan-400/20 bg-white/5 p-4">
        <p className="text-xs font-black uppercase text-cyan-200">Selected slot</p>
        <h3 className="mt-2 text-2xl font-black text-white">{selected?.slotCode || "No slot"}</h3>
        <div className="mt-4 space-y-3 text-sm text-slate-300">
          <p><span className="text-slate-500">Zone:</span> {selected?.zoneName}</p>
          <p><span className="text-slate-500">Status:</span> {selected?.status}</p>
          <p><span className="text-slate-500">Vehicle:</span> {selected?.vehicleType}</p>
          <p><span className="text-slate-500">Space units:</span> {selected?.spaceUnits || 1}</p>
        </div>
        <div className="mt-5 grid grid-cols-1 gap-2 text-xs text-slate-300">
          {Object.entries(statusColor).map(([status, color]) => (
            <div key={status} className="flex items-center gap-2">
              <span className="h-3 w-3 rounded-sm" style={{ background: color }} />
              {status.replace("_", " ")}
            </div>
          ))}
        </div>
      </aside>
    </div>
  );
}
