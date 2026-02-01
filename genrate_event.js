const fs = require("fs");

const events = [];
const baseTime = new Date("2026-02-01T08:00:00Z").getTime();

for (let i = 1; i <= 1000; i++) {
  events.push({
    eventId: `EVT-${String(i).padStart(4, "0")}`,
    eventTime: new Date(baseTime + i * 60000).toISOString(),
    machineId: `M-001`,
    durationMs: Math.floor(Math.random() * 2000) + 500,
    defectCount: Math.floor(Math.random() * 3),
    factoryId: "F-01",
    lineId: `L-${String((i % 5) + 1).padStart(2, "0")}`
  });
}

fs.writeFileSync("events-1000.json", JSON.stringify(events, null, 2));
console.log("✅ events-1000.json created with 1000 events");
