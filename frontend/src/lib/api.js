const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

async function request(path, options, fallback) {
  try {
    const response = await fetch(`${API_BASE}${path}`, {
      headers: { "Content-Type": "application/json", ...(options?.headers || {}) },
      ...options
    });
    if (!response.ok) throw new Error(response.statusText);
    return await response.json();
  } catch {
    return fallback;
  }
}

export function websocketEndpoint() {
  return `${API_BASE}/ws/parking`;
}

export const fallbackZones = [
  { zoneName: "Zone A", zoneType: "GENERAL", capacity: 96, occupied: 51, reserved: 13, available: 32, occupancyPercent: 53.1, spaceUtilization: 61.2, nextAvailableAt: "15:30", evEnabled: false },
  { zoneName: "Zone B", zoneType: "GENERAL", capacity: 82, occupied: 39, reserved: 9, available: 34, occupancyPercent: 47.6, spaceUtilization: 54.8, nextAvailableAt: "14:45", evEnabled: false },
  { zoneName: "Zone C", zoneType: "GENERAL", capacity: 76, occupied: 58, reserved: 10, available: 8, occupancyPercent: 76.3, spaceUtilization: 83.1, nextAvailableAt: "16:10", evEnabled: false },
  { zoneName: "Faculty Zone", zoneType: "FACULTY", capacity: 54, occupied: 29, reserved: 15, available: 10, occupancyPercent: 53.7, spaceUtilization: 70.3, nextAvailableAt: "13:20", evEnabled: false },
  { zoneName: "Visitor Zone", zoneType: "VISITOR", capacity: 42, occupied: 19, reserved: 7, available: 16, occupancyPercent: 45.2, spaceUtilization: 49.5, nextAvailableAt: "Now", evEnabled: false },
  { zoneName: "EV Zone", zoneType: "EV", capacity: 30, occupied: 17, reserved: 6, available: 7, occupancyPercent: 56.7, spaceUtilization: 76.0, nextAvailableAt: "15:00", evEnabled: true }
];

export const fallbackSlots = Array.from({ length: 72 }, (_, index) => {
  const zones = ["Zone A", "Zone B", "Zone C", "Faculty Zone", "Visitor Zone", "EV Zone"];
  const statusCycle = ["AVAILABLE", "OCCUPIED", "RESERVED", "AVAILABLE", "MAINTENANCE", "EV_CHARGING"];
  const vehicleCycle = ["BIKE", "SEDAN", "SUV", "EV"];
  return {
    id: index + 1,
    slotCode: `S-${String(index + 1).padStart(3, "0")}`,
    zoneName: zones[index % zones.length],
    status: statusCycle[index % statusCycle.length],
    vehicleType: vehicleCycle[index % vehicleCycle.length],
    spaceUnits: vehicleCycle[index % vehicleCycle.length] === "BIKE" ? 1 : vehicleCycle[index % vehicleCycle.length] === "SEDAN" ? 2 : 3
  };
});

export const api = {
  dashboard: () => request("/api/smart-campus/dashboard", undefined, {
    totalVehicles: 428,
    totalSlots: 380,
    occupiedSlots: 213,
    activePasses: 96,
    campusOccupancyPercent: 56.1,
    alertsToday: 4,
    aiStatus: "OPTIMIZING"
  }),
  zones: () => request("/api/smart-campus/zones/availability", undefined, fallbackZones),
  slots: () => request("/api/slots", undefined, fallbackSlots),
  predictions: () => request("/api/smart-campus/ai/predictions", undefined, [
    { zoneName: "Zone C", predictedOccupancyPercent: 88.2, congestionScore: 0.82, peakWindow: "17:00-18:30", recommendation: "Route new sedan bookings to Zone B" },
    { zoneName: "EV Zone", predictedOccupancyPercent: 71.4, congestionScore: 0.65, peakWindow: "10:30-12:00", recommendation: "Hold two charging bays for active EV reservations" },
    { zoneName: "Visitor Zone", predictedOccupancyPercent: 59.1, congestionScore: 0.48, peakWindow: "14:00-15:30", recommendation: "Accept temporary visitor bookings" }
  ]),
  reserve: (payload) => request("/api/smart-campus/reservations", { method: "POST", body: JSON.stringify(payload) }, {
    id: Date.now(),
    status: "CONFIRMED",
    qrPayload: `SMART-PARK|${payload.vehicleId}|${payload.preferredZone}|${Date.now()}`
  })
};
