import { useState } from "react";
import { Plus, Pencil, Trash2, Star, MapPin, ArrowUpDown, Landmark, Flag, Briefcase, CalendarDays } from "lucide-react";

type Sort = "newest" | "rating";

interface Favorite {
  id: number;
  name: string;
  category: string;
  rating: number;
  reviews: number;
  date: string;
  notes: string;
  dist: string;
  color1: string;
  color2: string;
  rank: string;
}

const FAVORITES: Favorite[] = [
  {
    id: 3, name: "Eiffel Tower",
    category: "Attraction", rating: 4.9, reviews: 119420,
    date: "May 20, 2025",
    notes: "Night visits are breathtaking — book tickets early!",
    dist: "0.9 km", rank: "#1 of 1,847 things to do",
    color1: "#4527A0", color2: "#1A237E",
  },
  {
    id: 2, name: "Colosseum",
    category: "Attraction", rating: 4.7, reviews: 88310,
    date: "Apr 12, 2025",
    notes: "Historic and breathtaking — guided tour recommended",
    dist: "2.3 km", rank: "#1 of 1,102 things to do",
    color1: "#BF360C", color2: "#870000",
  },
  {
    id: 1, name: "Sagrada Família",
    category: "Attraction", rating: 4.8, reviews: 64750,
    date: "Mar 3, 2025",
    notes: "Gaudi's masterpiece — book tickets 3 weeks ahead",
    dist: "1.5 km", rank: "#1 of 2,341 things to do",
    color1: "#006064", color2: "#004D40",
  },
];

function StarRow({ rating }: { rating: number }) {
  return (
    <div style={{ display: "flex", gap: 1, alignItems: "center" }}>
      {[1, 2, 3, 4, 5].map(n => (
        <Star key={n} size={10}
          color="#FFB400"
          fill={n <= Math.round(rating) ? "#FFB400" : "none"}
          strokeWidth={2}
        />
      ))}
      <span style={{ fontSize: 10, fontWeight: 700, color: "#1A1A1A", marginLeft: 3 }}>{rating.toFixed(1)}</span>
    </div>
  );
}

export default function FavoritesScreen() {
  const [sort, setSort] = useState<Sort>("newest");
  const [favorites, setFavorites] = useState(FAVORITES);

  const sorted = [...favorites].sort((a, b) =>
    sort === "rating" ? b.rating - a.rating : b.id - a.id
  );

  const del = (id: number) => setFavorites(prev => prev.filter(f => f.id !== id));

  const totalPlaces = favorites.length;
  const cities = new Set(["Paris", "Rome", "Barcelona"]).size;

  return (
    <div style={{ flex: 1, display: "flex", flexDirection: "column", overflow: "hidden", background: "#F5F5F5" }}>
      {/* Header */}
      <div style={{
        background: "linear-gradient(135deg, #1565C0, #1976D2)",
        paddingTop: 32,
        paddingBottom: 16,
        paddingLeft: 16,
        paddingRight: 16,
        flexShrink: 0,
      }}>
        <h1 style={{ color: "#fff", fontSize: 20, fontWeight: 800, margin: "0 0 12px" }}>Saved Places</h1>

        {/* Trip stats */}
        <div style={{ display: "flex", gap: 8 }}>
          {[
            { Icon: Landmark,    label: "Places",  value: totalPlaces },
            { Icon: Flag,        label: "Cities",  value: cities },
            { Icon: CalendarDays, label: "Planned", value: "Jun 2025" },
          ].map(stat => (
            <div key={stat.label} style={{
              flex: 1,
              background: "rgba(255,255,255,0.13)",
              borderRadius: 10,
              padding: "8px 10px",
              display: "flex",
              alignItems: "center",
              gap: 6,
            }}>
              <stat.Icon size={14} color="rgba(255,255,255,0.8)" strokeWidth={1.8} />
              <div>
                <div style={{ color: "#fff", fontSize: 13, fontWeight: 800, lineHeight: 1 }}>
                  {typeof stat.value === "number" ? stat.value : stat.value}
                </div>
                <div style={{ color: "rgba(255,255,255,0.65)", fontSize: 9, marginTop: 1 }}>{stat.label}</div>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Sort bar */}
      <div style={{
        display: "flex",
        alignItems: "center",
        gap: 8,
        padding: "10px 14px 6px",
        background: "#F5F5F5",
        flexShrink: 0,
      }}>
        <ArrowUpDown size={12} color="#9E9E9E" />
        <span style={{ fontSize: 11, color: "#9E9E9E", fontWeight: 500 }}>Sort by:</span>
        {(["newest", "rating"] as Sort[]).map(s => (
          <button
            key={s}
            onClick={() => setSort(s)}
            style={{
              padding: "4px 12px",
              borderRadius: 20,
              border: `1.5px solid ${sort === s ? "#1976D2" : "#E0E0E0"}`,
              background: sort === s ? "#1976D2" : "#fff",
              color: sort === s ? "#fff" : "#666",
              fontSize: 11,
              fontWeight: 600,
              cursor: "pointer",
            }}
          >
            {s === "newest" ? "Newest first" : "Top rated"}
          </button>
        ))}
      </div>

      {/* List */}
      <div style={{ flex: 1, overflowY: "auto", padding: "4px 12px 80px", scrollbarWidth: "none" }}>
        {sorted.length === 0 ? (
          <div style={{
            display: "flex", flexDirection: "column", alignItems: "center",
            justifyContent: "center", height: "100%", gap: 12, padding: "40px 0",
          }}>
            <div style={{
              width: 64, height: 64,
              background: "#E3F2FD",
              borderRadius: "50%",
              display: "flex", alignItems: "center", justifyContent: "center",
            }}>
              <Briefcase size={28} color="#1976D2" strokeWidth={1.5} />
            </div>
            <div style={{ fontSize: 15, fontWeight: 700, color: "#1A1A1A" }}>No saved places yet</div>
            <div style={{ fontSize: 12, color: "#9E9E9E", textAlign: "center", maxWidth: 200, lineHeight: 1.5 }}>
              Explore destinations and tap the heart icon to save places for your trip
            </div>
          </div>
        ) : (
          sorted.map(fav => (
            <div key={fav.id} style={{
              background: "#fff",
              borderRadius: 14,
              padding: 12,
              marginBottom: 10,
              boxShadow: "0 2px 8px rgba(0,0,0,0.07)",
              border: "1px solid rgba(0,0,0,0.04)",
              display: "flex",
              gap: 12,
            }}>
              {/* Thumbnail */}
              <div style={{
                width: 76,
                height: 76,
                borderRadius: 10,
                background: `linear-gradient(150deg, ${fav.color1}, ${fav.color2})`,
                flexShrink: 0,
              }} />

              {/* Info */}
              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ fontSize: 13, fontWeight: 800, color: "#1A1A1A", marginBottom: 3, lineHeight: 1.3 }}>
                  {fav.name}
                </div>

                <StarRow rating={fav.rating} />

                <div style={{ fontSize: 9.5, color: "#9E9E9E", marginTop: 2 }}>{fav.rank}</div>

                <div style={{
                  fontSize: 11, color: "#666", marginTop: 5,
                  overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap",
                  fontStyle: "italic",
                  borderLeft: "2px solid #E3F2FD",
                  paddingLeft: 6,
                }}>
                  {fav.notes}
                </div>

                <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginTop: 8 }}>
                  <div style={{ display: "flex", alignItems: "center", gap: 3 }}>
                    <CalendarDays size={10} color="#BDBDBD" />
                    <span style={{ fontSize: 9.5, color: "#BDBDBD" }}>{fav.date}</span>
                    <span style={{ color: "#E0E0E0", margin: "0 3px" }}>·</span>
                    <MapPin size={10} color="#BDBDBD" />
                    <span style={{ fontSize: 9.5, color: "#BDBDBD" }}>{fav.dist}</span>
                  </div>
                  <div style={{ display: "flex", gap: 6 }}>
                    <button style={{
                      width: 28, height: 28,
                      background: "#F5F5F5",
                      border: "none", borderRadius: 8,
                      display: "flex", alignItems: "center", justifyContent: "center",
                      cursor: "pointer",
                    }}>
                      <Pencil size={12} color="#666" strokeWidth={2} />
                    </button>
                    <button
                      onClick={() => del(fav.id)}
                      style={{
                        width: 28, height: 28,
                        background: "#FFF0F0",
                        border: "none", borderRadius: 8,
                        display: "flex", alignItems: "center", justifyContent: "center",
                        cursor: "pointer",
                      }}
                    >
                      <Trash2 size={12} color="#D32F2F" strokeWidth={2} />
                    </button>
                  </div>
                </div>
              </div>
            </div>
          ))
        )}
      </div>

      {/* FAB */}
      <button style={{
        position: "absolute",
        bottom: 78,
        right: 16,
        width: 48, height: 48,
        background: "#E91E63",
        borderRadius: "50%",
        border: "none",
        boxShadow: "0 4px 16px rgba(233,30,99,0.4)",
        display: "flex", alignItems: "center", justifyContent: "center",
        cursor: "pointer",
        zIndex: 10,
      }}>
        <Plus size={22} color="#fff" strokeWidth={2.5} />
      </button>
    </div>
  );
}
