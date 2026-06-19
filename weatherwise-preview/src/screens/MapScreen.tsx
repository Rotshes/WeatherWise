import { useState } from "react";
import { Landmark, UtensilsCrossed, BedDouble, LayoutGrid, Navigation, Star, MapPin, ChevronUp, X, Compass } from "lucide-react";

type Filter = "All" | "Attractions" | "Restaurants" | "Hotels";

interface Marker {
  label: string;
  x: number;
  y: number;
  color: string;
  category: Filter;
  rating: number;
  dist: string;
}

const MARKERS: Marker[] = [
  { label: "Palace of Versailles", x: 55, y: 38,  color: "#1976D2", category: "Attractions", rating: 4.8, dist: "1.4 km" },
  { label: "Le Bernardin",         x: 195, y: 65, color: "#4CAF50", category: "Restaurants", rating: 4.7, dist: "0.8 km" },
  { label: "Hôtel de Ville",       x: 105, y: 105, color: "#9C27B0", category: "Hotels",      rating: 4.5, dist: "2.1 km" },
  { label: "Musée d'Orsay",        x: 240, y: 80, color: "#1976D2", category: "Attractions", rating: 4.9, dist: "1.9 km" },
  { label: "Café de Flore",        x: 160, y: 140, color: "#4CAF50", category: "Restaurants", rating: 4.4, dist: "1.2 km" },
];

const FILTER_ICONS: Record<Filter, React.ElementType> = {
  All: LayoutGrid,
  Attractions: Landmark,
  Restaurants: UtensilsCrossed,
  Hotels: BedDouble,
};

const FILTER_COLORS: Record<Filter, string> = {
  All: "#1976D2",
  Attractions: "#4CAF50",
  Restaurants: "#FF5722",
  Hotels: "#9C27B0",
};

export default function MapScreen() {
  const [activeFilter, setActiveFilter] = useState<Filter>("All");
  const [selected, setSelected] = useState<Marker | null>(MARKERS[0]);

  const filters: Filter[] = ["All", "Attractions", "Restaurants", "Hotels"];
  const visible = MARKERS.filter(m => activeFilter === "All" || m.category === activeFilter);

  return (
    <div style={{ flex: 1, display: "flex", flexDirection: "column", overflow: "hidden", position: "relative" }}>
      {/* Status bar */}
      <div style={{ height: 32, background: "#1565C0", flexShrink: 0, zIndex: 10 }} />

      {/* Map */}
      <div style={{ flex: 1, position: "relative", overflow: "hidden" }}>
        {/* Map background */}
        <div style={{ position: "absolute", inset: 0, background: "#E8EAF6" }}>
          {/* Grid */}
          {Array.from({ length: 10 }, (_, i) => (
            <div key={`v${i}`} style={{
              position: "absolute", left: `${i * 11}%`, top: 0, bottom: 0,
              width: 1, background: "rgba(92,107,192,0.1)",
            }} />
          ))}
          {Array.from({ length: 10 }, (_, i) => (
            <div key={`h${i}`} style={{
              position: "absolute", top: `${i * 12}%`, left: 0, right: 0,
              height: 1, background: "rgba(92,107,192,0.1)",
            }} />
          ))}
          {/* Streets */}
          <div style={{ position: "absolute", top: "28%", left: 0, right: 0, height: 5, background: "rgba(255,255,255,0.8)", borderRadius: 2 }} />
          <div style={{ position: "absolute", top: "55%", left: 0, right: 0, height: 4, background: "rgba(255,255,255,0.65)", borderRadius: 2 }} />
          <div style={{ position: "absolute", top: "75%", left: 0, right: 0, height: 3, background: "rgba(255,255,255,0.5)", borderRadius: 2 }} />
          <div style={{ position: "absolute", left: "25%", top: 0, bottom: 0, width: 5, background: "rgba(255,255,255,0.8)", borderRadius: 2 }} />
          <div style={{ position: "absolute", left: "58%", top: 0, bottom: 0, width: 4, background: "rgba(255,255,255,0.65)", borderRadius: 2 }} />
          {/* Blocks */}
          <div style={{ position: "absolute", top: "30%", left: "10%", width: "14%", height: "23%", background: "rgba(197,202,233,0.4)", borderRadius: 4 }} />
          <div style={{ position: "absolute", top: "30%", left: "30%", width: "25%", height: "23%", background: "rgba(197,202,233,0.4)", borderRadius: 4 }} />
          <div style={{ position: "absolute", top: "57%", left: "10%", width: "44%", height: "16%", background: "rgba(197,202,233,0.4)", borderRadius: 4 }} />
          <div style={{ position: "absolute", top: "30%", left: "62%", width: "30%", height: "43%", background: "rgba(197,202,233,0.4)", borderRadius: 4 }} />
          {/* Label */}
          <div style={{
            position: "absolute", top: "50%", left: "50%",
            transform: "translate(-50%, -50%)",
            color: "rgba(92,107,192,0.15)", fontSize: 10, fontWeight: 800,
            letterSpacing: 3, textTransform: "uppercase",
          }}>
            MAP VIEW
          </div>

          {/* User location dot */}
          <div style={{
            position: "absolute", left: 180, top: 130,
            width: 16, height: 16,
            background: "#1976D2",
            borderRadius: "50%",
            border: "2.5px solid #fff",
            boxShadow: "0 0 0 6px rgba(25,118,210,0.2)",
            zIndex: 5,
          }} />

          {/* Markers */}
          {visible.map(m => (
            <button
              key={m.label}
              onClick={() => setSelected(m)}
              style={{
                position: "absolute", left: m.x, top: m.y,
                background: selected?.label === m.label ? m.color : "#fff",
                border: `2.5px solid ${m.color}`,
                borderRadius: selected?.label === m.label ? 8 : "50%",
                width: selected?.label === m.label ? "auto" : 32,
                height: 32,
                padding: selected?.label === m.label ? "0 8px" : 0,
                display: "flex", alignItems: "center", justifyContent: "center",
                gap: 4,
                cursor: "pointer",
                zIndex: selected?.label === m.label ? 15 : 5,
                boxShadow: selected?.label === m.label
                  ? `0 4px 12px ${m.color}55`
                  : "0 2px 8px rgba(0,0,0,0.2)",
                transition: "all 0.2s",
                whiteSpace: "nowrap",
              }}
            >
              <MapPin size={12} color={selected?.label === m.label ? "#fff" : m.color} fill={selected?.label === m.label ? "rgba(255,255,255,0.3)" : "none"} strokeWidth={2.5} />
              {selected?.label === m.label && (
                <span style={{ color: "#fff", fontSize: 9, fontWeight: 700 }}>
                  {m.label.split(" ").slice(0, 2).join(" ")}
                </span>
              )}
            </button>
          ))}
        </div>

        {/* Top filter card */}
        <div style={{
          position: "absolute", top: 10, left: 10, right: 10,
          background: "#fff",
          borderRadius: 16,
          padding: "10px 12px",
          boxShadow: "0 4px 20px rgba(0,0,0,0.12)",
          zIndex: 20,
        }}>
          <div style={{ display: "flex", gap: 6, marginBottom: 8 }}>
            {filters.map(f => {
              const Icon = FILTER_ICONS[f];
              const color = FILTER_COLORS[f];
              const isActive = f === activeFilter;
              return (
                <button
                  key={f}
                  onClick={() => setActiveFilter(f)}
                  style={{
                    display: "flex", alignItems: "center", gap: 4,
                    padding: "5px 10px",
                    borderRadius: 20,
                    border: `1.5px solid ${isActive ? color : "#E0E0E0"}`,
                    background: isActive ? color : "#fff",
                    cursor: "pointer",
                    transition: "all 0.15s",
                  }}
                >
                  <Icon size={11} color={isActive ? "#fff" : "#9E9E9E"} strokeWidth={2} />
                  <span style={{ fontSize: 10, fontWeight: 600, color: isActive ? "#fff" : "#9E9E9E" }}>{f}</span>
                </button>
              );
            })}
          </div>
          <div style={{ fontSize: 10, color: "#9E9E9E", paddingLeft: 2 }}>
            <span style={{ fontWeight: 700, color: "#1A1A1A" }}>{visible.length}</span> places found nearby
          </div>
        </div>

        {/* FAB */}
        <button style={{
          position: "absolute",
          bottom: selected ? 208 : 16,
          right: 12,
          width: 42, height: 42,
          background: "#1976D2",
          borderRadius: "50%",
          border: "none",
          boxShadow: "0 4px 14px rgba(25,118,210,0.4)",
          display: "flex", alignItems: "center", justifyContent: "center",
          cursor: "pointer",
          zIndex: 20,
          transition: "bottom 0.3s",
        }}>
          <Compass size={18} color="#fff" strokeWidth={2} />
        </button>

        {/* Bottom sheet */}
        {selected && (
          <div style={{
            position: "absolute", bottom: 0, left: 0, right: 0,
            background: "#fff",
            borderTopLeftRadius: 20,
            borderTopRightRadius: 20,
            boxShadow: "0 -4px 24px rgba(0,0,0,0.1)",
            zIndex: 30,
            padding: "8px 16px 16px",
          }}>
            {/* Handle */}
            <div style={{ display: "flex", justifyContent: "center", marginBottom: 10 }}>
              <div style={{ width: 32, height: 3.5, background: "#E0E0E0", borderRadius: 2 }} />
            </div>

            <div style={{ display: "flex", gap: 12 }}>
              <div style={{
                width: 72, height: 72,
                borderRadius: 12,
                background: `linear-gradient(150deg, ${selected.color}cc, ${selected.color}66)`,
                flexShrink: 0,
                display: "flex", alignItems: "center", justifyContent: "center",
              }}>
                <MapPin size={24} color="#fff" strokeWidth={1.5} />
              </div>
              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ fontSize: 15, fontWeight: 800, color: "#1A1A1A", lineHeight: 1.3 }}>{selected.label}</div>
                <div style={{ display: "flex", alignItems: "center", gap: 6, marginTop: 4 }}>
                  <div style={{ display: "flex", alignItems: "center", gap: 2 }}>
                    {[1,2,3,4,5].map(n => (
                      <Star key={n} size={11} color="#FFB400" fill={n <= Math.round(selected.rating) ? "#FFB400" : "none"} strokeWidth={2} />
                    ))}
                  </div>
                  <span style={{ fontSize: 11, fontWeight: 700, color: "#1A1A1A" }}>{selected.rating}</span>
                </div>
                <div style={{ display: "flex", alignItems: "center", gap: 3, marginTop: 3 }}>
                  <MapPin size={10} color="#9E9E9E" />
                  <span style={{ fontSize: 11, color: "#9E9E9E" }}>{selected.dist} · {selected.category}</span>
                </div>
              </div>
              <button onClick={() => setSelected(null)} style={{
                background: "none", border: "none", cursor: "pointer", alignSelf: "flex-start", padding: 0,
              }}>
                <X size={16} color="#BDBDBD" />
              </button>
            </div>

            <div style={{ display: "flex", gap: 8, marginTop: 14 }}>
              <button style={{
                flex: 1, padding: "10px 0",
                background: "#1976D2", color: "#fff",
                border: "none", borderRadius: 10,
                fontSize: 13, fontWeight: 700, cursor: "pointer",
                display: "flex", alignItems: "center", justifyContent: "center", gap: 6,
              }}>
                <Navigation size={14} color="#fff" strokeWidth={2.5} />
                Directions
              </button>
              <button style={{
                flex: 1, padding: "10px 0",
                background: "#fff", color: "#1976D2",
                border: "1.5px solid #1976D2", borderRadius: 10,
                fontSize: 13, fontWeight: 700, cursor: "pointer",
                display: "flex", alignItems: "center", justifyContent: "center", gap: 6,
              }}>
                <Star size={14} color="#1976D2" strokeWidth={2} />
                Save
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
