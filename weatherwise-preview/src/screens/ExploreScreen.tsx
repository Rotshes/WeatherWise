import { useState } from "react";
import { Search, MapPin, Star, Heart, Landmark, UtensilsCrossed, BedDouble, Filter, X } from "lucide-react";

type Category = "Attractions" | "Restaurants" | "Hotels";

interface Place {
  name: string;
  category: Category;
  rating: number;
  reviews: number;
  dist: string;
  rank: string;
  price?: string;
  tags: string[];
  color1: string;
  color2: string;
  saved: boolean;
}

const PLACES: Place[] = [
  {
    name: "Louvre Museum",
    category: "Attractions",
    rating: 4.9, reviews: 98420,
    dist: "0.8 km",
    rank: "#1 of 1,847 things to do",
    tags: ["Must-see", "Art & History"],
    color1: "#4527A0", color2: "#1A237E",
    saved: false,
  },
  {
    name: "Notre Dame Cathedral",
    category: "Attractions",
    rating: 4.8, reviews: 74310,
    dist: "1.3 km",
    rank: "#2 of 1,847 things to do",
    tags: ["Iconic", "Architecture"],
    color1: "#E65100", color2: "#BF360C",
    saved: true,
  },
  {
    name: "Arc de Triomphe",
    category: "Attractions",
    rating: 4.7, reviews: 56180,
    dist: "2.1 km",
    rank: "#3 of 1,847 things to do",
    tags: ["Monument"],
    color1: "#00695C", color2: "#004D40",
    saved: false,
  },
  {
    name: "Musée d'Orsay",
    category: "Attractions",
    rating: 4.8, reviews: 43750,
    dist: "1.9 km",
    rank: "#4 of 1,847 things to do",
    tags: ["Art", "Impressionism"],
    color1: "#880E4F", color2: "#4A148C",
    saved: false,
  },
  {
    name: "Le Grand Véfour",
    category: "Restaurants",
    rating: 4.7, reviews: 3210,
    dist: "1.1 km",
    rank: "#5 of 18,430 restaurants",
    price: "$$$$",
    tags: ["French Cuisine", "Fine Dining"],
    color1: "#BF360C", color2: "#870000",
    saved: false,
  },
  {
    name: "Café de Flore",
    category: "Restaurants",
    rating: 4.3, reviews: 12840,
    dist: "1.4 km",
    rank: "#28 of 18,430 restaurants",
    price: "$$$",
    tags: ["Café", "Breakfast"],
    color1: "#E65100", color2: "#FF6D00",
    saved: true,
  },
  {
    name: "Hôtel Ritz Paris",
    category: "Hotels",
    rating: 4.9, reviews: 8730,
    dist: "0.6 km",
    rank: "#1 of 1,905 hotels",
    price: "$$$$",
    tags: ["Luxury", "5-Star"],
    color1: "#4A148C", color2: "#311B92",
    saved: false,
  },
  {
    name: "Le Meurice",
    category: "Hotels",
    rating: 4.8, reviews: 6540,
    dist: "0.9 km",
    rank: "#2 of 1,905 hotels",
    price: "$$$$",
    tags: ["Historic", "Palace Hotel"],
    color1: "#1B5E20", color2: "#0D47A1",
    saved: false,
  },
];

const CATEGORY_META: Record<Category, { Icon: React.ElementType; color: string; bg: string }> = {
  Attractions: { Icon: Landmark,        color: "#4CAF50", bg: "#E8F5E9" },
  Restaurants: { Icon: UtensilsCrossed, color: "#FF5722", bg: "#FBE9E7" },
  Hotels:      { Icon: BedDouble,       color: "#9C27B0", bg: "#F3E5F5" },
};

function RatingStars({ rating }: { rating: number }) {
  const full = Math.floor(rating);
  const half = rating % 1 >= 0.3 && rating % 1 < 0.8;
  const empty = 5 - full - (half ? 1 : 0);
  return (
    <div style={{ display: "flex", alignItems: "center", gap: 1 }}>
      {Array.from({ length: full }).map((_, i) => (
        <Star key={`f${i}`} size={11} color="#FFB400" fill="#FFB400" />
      ))}
      {half && <Star size={11} color="#FFB400" fill="none" strokeWidth={2} />}
      {Array.from({ length: empty }).map((_, i) => (
        <Star key={`e${i}`} size={11} color="#E0E0E0" fill="#E0E0E0" />
      ))}
    </div>
  );
}

export default function ExploreScreen() {
  const [searchVal, setSearchVal] = useState("");
  const [city, setCity] = useState("Paris");
  const [activeCategory, setActiveCategory] = useState<Category>("Attractions");
  const [saved, setSaved] = useState<Record<string, boolean>>(
    Object.fromEntries(PLACES.map(p => [p.name, p.saved]))
  );

  const filtered = PLACES.filter(p => p.category === activeCategory);

  const toggleSave = (name: string) => {
    setSaved(prev => ({ ...prev, [name]: !prev[name] }));
  };

  const handleSearch = () => {
    if (searchVal.trim()) setCity(searchVal.trim());
    setSearchVal("");
  };

  return (
    <div style={{ flex: 1, display: "flex", flexDirection: "column", overflow: "hidden", background: "#F5F5F5" }}>
      {/* Status bar */}
      <div style={{ height: 32, background: "#1565C0", flexShrink: 0 }} />

      {/* Search header */}
      <div style={{
        background: "#1976D2",
        padding: "10px 14px 14px",
        flexShrink: 0,
      }}>
        <div style={{ display: "flex", gap: 8 }}>
          <div style={{
            flex: 1,
            background: "#fff",
            borderRadius: 10,
            display: "flex",
            alignItems: "center",
            padding: "0 12px",
            gap: 8,
          }}>
            <Search size={14} color="#9E9E9E" strokeWidth={2} />
            <input
              value={searchVal}
              onChange={e => setSearchVal(e.target.value)}
              onKeyDown={e => e.key === "Enter" && handleSearch()}
              placeholder="City, landmark, restaurant…"
              style={{
                flex: 1,
                border: "none",
                outline: "none",
                fontSize: 12,
                color: "#1A1A1A",
                background: "transparent",
                padding: "9px 0",
              }}
            />
            {searchVal && (
              <button onClick={() => setSearchVal("")} style={{ background: "none", border: "none", cursor: "pointer", display: "flex" }}>
                <X size={12} color="#9E9E9E" />
              </button>
            )}
          </div>
          <button
            onClick={handleSearch}
            style={{
              background: "#1565C0",
              color: "#fff",
              border: "none",
              borderRadius: 10,
              padding: "0 14px",
              fontSize: 12,
              fontWeight: 700,
              cursor: "pointer",
            }}
          >
            Search
          </button>
        </div>
      </div>

      {/* Category tabs */}
      <div style={{
        display: "flex",
        background: "#fff",
        borderBottom: "1px solid #F0F0F0",
        flexShrink: 0,
      }}>
        {(["Attractions", "Restaurants", "Hotels"] as Category[]).map(cat => {
          const { Icon, color } = CATEGORY_META[cat];
          const isActive = cat === activeCategory;
          return (
            <button
              key={cat}
              onClick={() => setActiveCategory(cat)}
              style={{
                flex: 1,
                display: "flex",
                flexDirection: "column",
                alignItems: "center",
                gap: 3,
                padding: "10px 4px 8px",
                background: "none",
                border: "none",
                cursor: "pointer",
                borderBottom: isActive ? `2.5px solid ${color}` : "2.5px solid transparent",
                transition: "border-color 0.15s",
              }}
            >
              <Icon size={16} color={isActive ? color : "#BDBDBD"} strokeWidth={isActive ? 2.5 : 1.8} />
              <span style={{ fontSize: 10, fontWeight: isActive ? 700 : 500, color: isActive ? color : "#BDBDBD" }}>
                {cat}
              </span>
            </button>
          );
        })}
      </div>

      {/* Results count + filter */}
      <div style={{
        display: "flex",
        alignItems: "center",
        justifyContent: "space-between",
        padding: "10px 14px 6px",
        background: "#F5F5F5",
        flexShrink: 0,
      }}>
        <span style={{ fontSize: 12, color: "#666" }}>
          <span style={{ fontWeight: 700, color: "#1A1A1A" }}>{filtered.length}</span> results in <span style={{ fontWeight: 700, color: "#1976D2" }}>{city}</span>
        </span>
        <button style={{
          display: "flex",
          alignItems: "center",
          gap: 4,
          background: "#E3F2FD",
          border: "none",
          borderRadius: 8,
          padding: "4px 10px",
          cursor: "pointer",
        }}>
          <Filter size={11} color="#1976D2" />
          <span style={{ fontSize: 11, color: "#1976D2", fontWeight: 600 }}>Filter</span>
        </button>
      </div>

      {/* List */}
      <div style={{ flex: 1, overflowY: "auto", padding: "4px 12px 80px", scrollbarWidth: "none" }}>
        {filtered.map(place => {
          const { color, bg } = CATEGORY_META[place.category];
          return (
            <div key={place.name} style={{
              background: "#fff",
              borderRadius: 14,
              marginBottom: 10,
              overflow: "hidden",
              boxShadow: "0 2px 8px rgba(0,0,0,0.07)",
              border: "1px solid rgba(0,0,0,0.04)",
              display: "flex",
            }}>
              {/* Thumbnail */}
              <div style={{
                width: 88,
                background: `linear-gradient(150deg, ${place.color1}, ${place.color2})`,
                flexShrink: 0,
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
              }} />

              {/* Info */}
              <div style={{ flex: 1, padding: "11px 12px 11px 10px", minWidth: 0 }}>
                <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start" }}>
                  <div style={{ fontSize: 13, fontWeight: 800, color: "#1A1A1A", lineHeight: 1.3, flex: 1, marginRight: 6 }}>
                    {place.name}
                  </div>
                  <button
                    onClick={() => toggleSave(place.name)}
                    style={{ background: "none", border: "none", cursor: "pointer", padding: 0, flexShrink: 0, lineHeight: 1 }}
                  >
                    <Heart
                      size={16}
                      color={saved[place.name] ? "#E91E63" : "#BDBDBD"}
                      fill={saved[place.name] ? "#E91E63" : "none"}
                      strokeWidth={2}
                    />
                  </button>
                </div>

                {/* Rating */}
                <div style={{ display: "flex", alignItems: "center", gap: 5, marginTop: 4 }}>
                  <RatingStars rating={place.rating} />
                  <span style={{ fontSize: 10, fontWeight: 700, color: "#1A1A1A" }}>{place.rating}</span>
                  <span style={{ fontSize: 10, color: "#9E9E9E" }}>({(place.reviews / 1000).toFixed(0)}K)</span>
                </div>

                {/* Rank */}
                <div style={{ fontSize: 9.5, color: "#9E9E9E", marginTop: 2 }}>{place.rank}</div>

                {/* Tags + distance */}
                <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginTop: 7 }}>
                  <div style={{ display: "flex", gap: 4, flexWrap: "wrap" }}>
                    {place.tags.slice(0, 2).map(tag => (
                      <span key={tag} style={{
                        background: bg,
                        color: color,
                        fontSize: 9,
                        fontWeight: 700,
                        padding: "2px 6px",
                        borderRadius: 5,
                      }}>{tag}</span>
                    ))}
                    {place.price && (
                      <span style={{
                        background: "#F5F5F5",
                        color: "#666",
                        fontSize: 9,
                        fontWeight: 700,
                        padding: "2px 6px",
                        borderRadius: 5,
                      }}>{place.price}</span>
                    )}
                  </div>
                  <div style={{ display: "flex", alignItems: "center", gap: 3, flexShrink: 0 }}>
                    <MapPin size={10} color="#9E9E9E" strokeWidth={2} />
                    <span style={{ fontSize: 10, color: "#9E9E9E" }}>{place.dist}</span>
                  </div>
                </div>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
