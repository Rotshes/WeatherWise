import { useState } from "react";
import { Home, Search, CloudSun, Heart, Map } from "lucide-react";
import HomeScreen from "@/screens/HomeScreen";
import ExploreScreen from "@/screens/ExploreScreen";
import WeatherScreen from "@/screens/WeatherScreen";
import FavoritesScreen from "@/screens/FavoritesScreen";
import MapScreen from "@/screens/MapScreen";
import "./index.css";

type Tab = "home" | "explore" | "weather" | "favorites" | "map";

const TABS: { id: Tab; label: string; Icon: React.ElementType }[] = [
  { id: "home",      label: "Home",      Icon: Home },
  { id: "explore",   label: "Explore",   Icon: Search },
  { id: "weather",   label: "Weather",   Icon: CloudSun },
  { id: "favorites", label: "Saved",     Icon: Heart },
  { id: "map",       label: "Map",       Icon: Map },
];

const SCREEN_NAMES: Record<Tab, string> = {
  home: "Home",
  explore: "Explore",
  weather: "Weather",
  favorites: "Saved Places",
  map: "Map",
};

export default function App() {
  const [activeTab, setActiveTab] = useState<Tab>("home");
  const [animating, setAnimating] = useState(false);

  const switchTab = (tab: Tab) => {
    if (tab === activeTab || animating) return;
    setAnimating(true);
    setTimeout(() => {
      setActiveTab(tab);
      setAnimating(false);
    }, 160);
  };

  const renderScreen = () => {
    switch (activeTab) {
      case "home":      return <HomeScreen onNavigate={switchTab} />;
      case "explore":   return <ExploreScreen />;
      case "weather":   return <WeatherScreen />;
      case "favorites": return <FavoritesScreen />;
      case "map":       return <MapScreen />;
    }
  };

  return (
    <div style={{
      minHeight: "100vh",
      background: "linear-gradient(160deg, #e8f4fd 0%, #f0f7ff 60%, #eaf2ff 100%)",
      display: "flex",
      flexDirection: "column",
      alignItems: "center",
      justifyContent: "flex-start",
      padding: "28px 16px 28px",
      fontFamily: "'Segoe UI', system-ui, -apple-system, sans-serif",
    }}>
      {/* Page header */}
      <div style={{ marginBottom: 20, textAlign: "center" }}>
        <div style={{ display: "flex", alignItems: "center", justifyContent: "center", gap: 8 }}>
          <Map size={22} color="#1976D2" strokeWidth={2.5} />
          <h1 style={{ color: "#1976D2", fontSize: 26, fontWeight: 800, letterSpacing: "-0.5px", margin: 0 }}>
            WeatherWise
          </h1>
        </div>
        <p style={{ color: "#9E9E9E", fontSize: 12, margin: "3px 0 0", fontWeight: 500, letterSpacing: 0.3 }}>
          {SCREEN_NAMES[activeTab].toUpperCase()}
        </p>
      </div>

      {/* Phone frame */}
      <div style={{
        width: 390,
        height: 844,
        background: "#111",
        borderRadius: 50,
        padding: 11,
        boxShadow: "0 0 0 1.5px #2a2a2a, 0 0 0 3px #1a1a1a, 0 40px 100px rgba(0,0,0,0.5), 0 10px 30px rgba(0,0,0,0.3)",
        position: "relative",
        flexShrink: 0,
      }}>
        {/* Volume buttons */}
        <div style={{ position: "absolute", left: -4, top: 100, width: 4, height: 28, background: "#333", borderRadius: "4px 0 0 4px" }} />
        <div style={{ position: "absolute", left: -4, top: 138, width: 4, height: 44, background: "#333", borderRadius: "4px 0 0 4px" }} />
        <div style={{ position: "absolute", left: -4, top: 192, width: 4, height: 44, background: "#333", borderRadius: "4px 0 0 4px" }} />
        {/* Power button */}
        <div style={{ position: "absolute", right: -4, top: 150, width: 4, height: 56, background: "#333", borderRadius: "0 4px 4px 0" }} />

        {/* Screen */}
        <div style={{
          width: "100%",
          height: "100%",
          background: "#F5F5F5",
          borderRadius: 40,
          overflow: "hidden",
          display: "flex",
          flexDirection: "column",
          position: "relative",
        }}>
          {/* Notch */}
          <div style={{
            position: "absolute",
            top: 0,
            left: "50%",
            transform: "translateX(-50%)",
            width: 110,
            height: 30,
            background: "#111",
            borderBottomLeftRadius: 16,
            borderBottomRightRadius: 16,
            zIndex: 100,
          }} />

          {/* Content */}
          <div style={{
            flex: 1,
            overflow: "hidden",
            opacity: animating ? 0 : 1,
            transform: animating ? "translateY(8px) scale(0.99)" : "translateY(0) scale(1)",
            transition: "opacity 0.16s ease, transform 0.16s ease",
            display: "flex",
            flexDirection: "column",
          }}>
            {renderScreen()}
          </div>

          {/* Bottom navigation */}
          <div style={{
            background: "#FFFFFF",
            borderTop: "1px solid rgba(0,0,0,0.07)",
            display: "flex",
            alignItems: "center",
            paddingTop: 6,
            paddingBottom: 6,
            boxShadow: "0 -1px 12px rgba(0,0,0,0.06)",
            flexShrink: 0,
            zIndex: 50,
          }}>
            {TABS.map(({ id, label, Icon }) => {
              const isActive = id === activeTab;
              return (
                <button
                  key={id}
                  onClick={() => switchTab(id)}
                  style={{
                    flex: 1,
                    display: "flex",
                    flexDirection: "column",
                    alignItems: "center",
                    justifyContent: "center",
                    paddingTop: 6,
                    paddingBottom: 6,
                    background: "transparent",
                    border: "none",
                    cursor: "pointer",
                    gap: 3,
                    outline: "none",
                    position: "relative",
                  }}
                >
                  {isActive && (
                    <div style={{
                      position: "absolute",
                      top: 0,
                      width: 28,
                      height: 2,
                      background: "#1976D2",
                      borderBottomLeftRadius: 2,
                      borderBottomRightRadius: 2,
                    }} />
                  )}
                  <Icon
                    size={20}
                    color={isActive ? "#1976D2" : "#BDBDBD"}
                    strokeWidth={isActive ? 2.5 : 1.8}
                    fill={isActive && id === "favorites" ? "#1976D2" : "none"}
                  />
                  <span style={{
                    fontSize: 9.5,
                    fontWeight: isActive ? 700 : 500,
                    color: isActive ? "#1976D2" : "#BDBDBD",
                    letterSpacing: 0.1,
                  }}>
                    {label}
                  </span>
                </button>
              );
            })}
          </div>

          {/* Home indicator */}
          <div style={{
            background: "#FFFFFF",
            display: "flex",
            justifyContent: "center",
            paddingBottom: 8,
            paddingTop: 4,
            flexShrink: 0,
          }}>
            <div style={{ width: 90, height: 3.5, background: "#222", borderRadius: 2, opacity: 0.7 }} />
          </div>
        </div>
      </div>
    </div>
  );
}
