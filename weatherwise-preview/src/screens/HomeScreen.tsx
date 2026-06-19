import { useState } from "react";
import {
  Search, MapPin, ChevronRight, Star, Heart,
  Landmark, UtensilsCrossed, BedDouble, CloudSun, Globe, Bookmark,
  TrendingUp, Compass
} from "lucide-react";

type Tab = "home" | "explore" | "weather" | "favorites" | "map";

interface Props {
  onNavigate: (tab: Tab) => void;
}

const CATEGORIES = [
  { label: "Attractions", Icon: Landmark,         color: "#4CAF50", bg: "#E8F5E9", tab: "explore" as Tab },
  { label: "Restaurants", Icon: UtensilsCrossed,  color: "#FF5722", bg: "#FBE9E7", tab: "explore" as Tab },
  { label: "Hotels",      Icon: BedDouble,        color: "#9C27B0", bg: "#F3E5F5", tab: "explore" as Tab },
  { label: "Weather",     Icon: CloudSun,         color: "#2196F3", bg: "#E3F2FD", tab: "weather" as Tab },
  { label: "Countries",   Icon: Globe,            color: "#FF9800", bg: "#FFF3E0", tab: "explore" as Tab },
  { label: "Saved",       Icon: Bookmark,         color: "#E91E63", bg: "#FCE4EC", tab: "favorites" as Tab },
];

const NEARBY = [
  { name: "Jaffa Port",      category: "Attraction", dist: "1.2 km", rating: 4.6, reviews: 4820, color: "#4CAF50" },
  { name: "Sarona Market",   category: "Restaurant", dist: "2.1 km", rating: 4.4, reviews: 2310, color: "#FF5722" },
  { name: "Tel Aviv Museum", category: "Attraction", dist: "3.4 km", rating: 4.7, reviews: 6590, color: "#2196F3" },
];

const DESTINATIONS = [
  { city: "Paris",       country: "France",  color1: "#1565C0", color2: "#283593", rank: "#1 destination in Europe",   saved: false },
  { city: "Tokyo",       country: "Japan",   color1: "#880E4F", color2: "#4A148C", rank: "#3 destination in Asia",     saved: true },
  { city: "New York",    country: "USA",     color1: "#1B5E20", color2: "#1A237E", rank: "#1 city in North America",   saved: false },
];

function RatingBubble({ rating, size = "sm" }: { rating: number; size?: "sm" | "md" }) {
  const sz = size === "md" ? 34 : 28;
  const fs = size === "md" ? 12 : 10;
  return (
    <div style={{
      width: sz, height: sz,
      background: rating >= 4.5 ? "#00AA6C" : rating >= 4.0 ? "#2196F3" : "#FF9800",
      borderRadius: "50% 50% 50% 0",
      display: "flex", alignItems: "center", justifyContent: "center",
      color: "#fff", fontWeight: 800, fontSize: fs,
      transform: "rotate(-45deg)",
      flexShrink: 0,
    }}>
      <span style={{ transform: "rotate(45deg)" }}>{rating.toFixed(1)}</span>
    </div>
  );
}

export default function HomeScreen({ onNavigate }: Props) {
  const [savedDests, setSavedDests] = useState<boolean[]>(DESTINATIONS.map(d => d.saved));

  return (
    <div style={{ flex: 1, display: "flex", flexDirection: "column", overflow: "hidden", background: "#F5F5F5" }}>
      {/* Status bar */}
      <div style={{
        height: 32,
        background: "#1565C0",
        flexShrink: 0,
        display: "flex",
        alignItems: "flex-end",
        justifyContent: "flex-end",
        paddingRight: 16,
        paddingBottom: 4,
      }}>
        <span style={{ color: "rgba(255,255,255,0.7)", fontSize: 10, fontWeight: 600 }}>9:41</span>
      </div>

      <div style={{ flex: 1, overflowY: "auto", overflowX: "hidden", scrollbarWidth: "none" }}>
        {/* Hero header */}
        <div style={{
          background: "linear-gradient(150deg, #1565C0 0%, #1976D2 55%, #1E88E5 100%)",
          borderBottomLeftRadius: 28,
          borderBottomRightRadius: 28,
          padding: "18px 16px 22px",
        }}>
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start", marginBottom: 14 }}>
            <div>
              <div style={{ color: "rgba(255,255,255,0.75)", fontSize: 12, fontWeight: 500 }}>Good morning</div>
              <h1 style={{ color: "#fff", fontSize: 20, fontWeight: 800, margin: "2px 0 0", lineHeight: 1.2 }}>
                Where to next?
              </h1>
            </div>
            <div style={{
              width: 36, height: 36,
              background: "rgba(255,255,255,0.15)",
              borderRadius: "50%",
              display: "flex", alignItems: "center", justifyContent: "center",
            }}>
              <Compass size={18} color="#fff" />
            </div>
          </div>

          {/* Search bar */}
          <div
            onClick={() => onNavigate("explore")}
            style={{
              background: "#fff",
              borderRadius: 12,
              padding: "11px 14px",
              display: "flex",
              alignItems: "center",
              gap: 10,
              boxShadow: "0 4px 20px rgba(0,0,0,0.18)",
              cursor: "pointer",
              marginBottom: 14,
            }}
          >
            <Search size={16} color="#9E9E9E" strokeWidth={2} />
            <span style={{ color: "#9E9E9E", fontSize: 13, flex: 1 }}>Search destinations, cities…</span>
            <div style={{
              background: "#1976D2",
              borderRadius: 8,
              padding: "4px 10px",
              color: "#fff",
              fontSize: 11,
              fontWeight: 700,
            }}>
              Go
            </div>
          </div>

          {/* Weather strip */}
          <div style={{
            background: "rgba(255,255,255,0.12)",
            borderRadius: 12,
            padding: "10px 14px",
            display: "flex",
            alignItems: "center",
            gap: 10,
            cursor: "pointer",
            border: "1px solid rgba(255,255,255,0.15)",
          }}
            onClick={() => onNavigate("weather")}
          >
            <CloudSun size={24} color="#FFE082" strokeWidth={1.8} />
            <div>
              <div style={{ display: "flex", alignItems: "baseline", gap: 4 }}>
                <span style={{ color: "#fff", fontSize: 22, fontWeight: 800, lineHeight: 1 }}>22°C</span>
                <span style={{ color: "rgba(255,255,255,0.7)", fontSize: 11 }}>Tel Aviv, IL</span>
              </div>
              <span style={{ color: "rgba(255,255,255,0.6)", fontSize: 10 }}>Partly Cloudy · Humidity 65% · Wind 3.2 m/s</span>
            </div>
            <ChevronRight size={14} color="rgba(255,255,255,0.5)" style={{ marginLeft: "auto" }} />
          </div>
        </div>

        {/* Category grid */}
        <div style={{ padding: "18px 16px 0" }}>
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 12 }}>
            <span style={{ fontSize: 15, fontWeight: 800, color: "#1A1A1A" }}>Browse</span>
          </div>
          <div style={{ display: "grid", gridTemplateColumns: "repeat(3, 1fr)", gap: 8 }}>
            {CATEGORIES.map((cat) => (
              <button
                key={cat.label}
                onClick={() => onNavigate(cat.tab)}
                style={{
                  background: cat.bg,
                  borderRadius: 12,
                  padding: "14px 8px 12px",
                  display: "flex",
                  flexDirection: "column",
                  alignItems: "center",
                  gap: 6,
                  border: "1px solid rgba(0,0,0,0.04)",
                  cursor: "pointer",
                  transition: "transform 0.1s, box-shadow 0.1s",
                }}
                onMouseDown={(e) => (e.currentTarget.style.transform = "scale(0.95)")}
                onMouseUp={(e) => (e.currentTarget.style.transform = "scale(1)")}
                onMouseLeave={(e) => (e.currentTarget.style.transform = "scale(1)")}
              >
                <cat.Icon size={22} color={cat.color} strokeWidth={1.8} />
                <span style={{ fontSize: 10, fontWeight: 700, color: "#333", textAlign: "center", lineHeight: 1.2 }}>
                  {cat.label}
                </span>
              </button>
            ))}
          </div>
        </div>

        {/* Nearby section */}
        <div style={{ padding: "18px 16px 0" }}>
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 10 }}>
            <div style={{ display: "flex", alignItems: "center", gap: 6 }}>
              <MapPin size={14} color="#1976D2" strokeWidth={2.5} />
              <span style={{ fontSize: 14, fontWeight: 800, color: "#1A1A1A" }}>Nearby</span>
            </div>
            <button
              onClick={() => onNavigate("explore")}
              style={{ background: "none", border: "none", cursor: "pointer", display: "flex", alignItems: "center", gap: 2 }}
            >
              <span style={{ fontSize: 12, color: "#1976D2", fontWeight: 600 }}>See all</span>
              <ChevronRight size={12} color="#1976D2" />
            </button>
          </div>
          <div style={{ display: "flex", gap: 10, overflowX: "auto", paddingBottom: 4, scrollbarWidth: "none" }}>
            {NEARBY.map((item) => (
              <div key={item.name} style={{
                minWidth: 160,
                background: "#fff",
                borderRadius: 14,
                overflow: "hidden",
                boxShadow: "0 2px 10px rgba(0,0,0,0.08)",
                flexShrink: 0,
                border: "1px solid rgba(0,0,0,0.04)",
              }}>
                {/* Image placeholder */}
                <div style={{
                  height: 96,
                  background: `linear-gradient(135deg, ${item.color}99, ${item.color}55)`,
                  position: "relative",
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                }}>
                  <div style={{
                    position: "absolute",
                    top: 8, right: 8,
                    background: "rgba(255,255,255,0.85)",
                    borderRadius: 20,
                    padding: "3px 7px",
                    display: "flex",
                    alignItems: "center",
                    gap: 3,
                  }}>
                    <MapPin size={9} color="#1976D2" strokeWidth={2.5} />
                    <span style={{ fontSize: 9, color: "#1976D2", fontWeight: 700 }}>{item.dist}</span>
                  </div>
                </div>
                <div style={{ padding: "10px 10px 12px" }}>
                  <div style={{ fontSize: 12, fontWeight: 700, color: "#1A1A1A", marginBottom: 5, lineHeight: 1.3 }}>
                    {item.name}
                  </div>
                  <div style={{ display: "flex", alignItems: "center", gap: 4 }}>
                    <RatingBubble rating={item.rating} />
                    <div>
                      <div style={{ display: "flex", alignItems: "center", gap: 2 }}>
                        <Star size={9} color="#FFB400" fill="#FFB400" />
                        <span style={{ fontSize: 10, color: "#666", fontWeight: 600 }}>
                          {item.reviews.toLocaleString()} reviews
                        </span>
                      </div>
                      <div style={{ fontSize: 9.5, color: "#9E9E9E" }}>{item.category}</div>
                    </div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Trending destinations */}
        <div style={{ padding: "18px 16px 24px" }}>
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 10 }}>
            <div style={{ display: "flex", alignItems: "center", gap: 6 }}>
              <TrendingUp size={14} color="#1976D2" strokeWidth={2.5} />
              <span style={{ fontSize: 14, fontWeight: 800, color: "#1A1A1A" }}>Trending</span>
            </div>
            <button style={{ background: "none", border: "none", cursor: "pointer", display: "flex", alignItems: "center", gap: 2 }}>
              <span style={{ fontSize: 12, color: "#1976D2", fontWeight: 600 }}>See all</span>
              <ChevronRight size={12} color="#1976D2" />
            </button>
          </div>
          <div style={{ display: "flex", gap: 10, overflowX: "auto", paddingBottom: 4, scrollbarWidth: "none" }}>
            {DESTINATIONS.map((dest, i) => (
              <div key={dest.city} style={{
                minWidth: 220,
                height: 140,
                borderRadius: 14,
                background: `linear-gradient(150deg, ${dest.color1}, ${dest.color2})`,
                position: "relative",
                overflow: "hidden",
                flexShrink: 0,
                boxShadow: "0 4px 16px rgba(0,0,0,0.15)",
                cursor: "pointer",
                border: "1px solid rgba(255,255,255,0.1)",
              }}>
                {/* Subtle grid texture */}
                <div style={{
                  position: "absolute", inset: 0,
                  backgroundImage: "radial-gradient(circle, rgba(255,255,255,0.06) 1px, transparent 1px)",
                  backgroundSize: "20px 20px",
                }} />
                {/* Save button */}
                <button
                  onClick={() => setSavedDests(prev => { const n = [...prev]; n[i] = !n[i]; return n; })}
                  style={{
                    position: "absolute", top: 10, right: 10,
                    background: "rgba(255,255,255,0.2)",
                    border: "none",
                    borderRadius: "50%",
                    width: 30, height: 30,
                    display: "flex", alignItems: "center", justifyContent: "center",
                    cursor: "pointer",
                    backdropFilter: "blur(4px)",
                  }}
                >
                  <Heart
                    size={14}
                    color="#fff"
                    fill={savedDests[i] ? "#fff" : "none"}
                    strokeWidth={2}
                  />
                </button>
                {/* Content */}
                <div style={{
                  position: "absolute",
                  bottom: 0, left: 0, right: 0,
                  background: "linear-gradient(transparent, rgba(0,0,0,0.6))",
                  padding: "20px 12px 12px",
                }}>
                  <div style={{ color: "#fff", fontSize: 16, fontWeight: 800, lineHeight: 1.1 }}>{dest.city}</div>
                  <div style={{ color: "rgba(255,255,255,0.75)", fontSize: 10, marginTop: 1 }}>{dest.country}</div>
                  <div style={{
                    display: "inline-block",
                    marginTop: 5,
                    background: "rgba(255,255,255,0.2)",
                    borderRadius: 4,
                    padding: "2px 6px",
                  }}>
                    <span style={{ color: "rgba(255,255,255,0.9)", fontSize: 9, fontWeight: 600 }}>{dest.rank}</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
