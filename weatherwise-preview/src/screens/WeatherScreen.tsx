import { useState } from "react";
import { Search, Wind, Droplets, Thermometer, Sun, Cloud, CloudRain, CloudLightning, X } from "lucide-react";

interface ForecastDay {
  day: string;
  short: string;
  WeatherIcon: React.ElementType;
  iconColor: string;
  high: number;
  low: number;
  humidity: number;
  condition: string;
}

const FORECAST: ForecastDay[] = [
  { day: "Monday",    short: "Mon", WeatherIcon: Sun,           iconColor: "#FFB400", high: 24, low: 18, humidity: 60, condition: "Sunny" },
  { day: "Tuesday",   short: "Tue", WeatherIcon: Cloud,         iconColor: "#90A4AE", high: 22, low: 17, humidity: 65, condition: "Cloudy" },
  { day: "Wednesday", short: "Wed", WeatherIcon: CloudRain,     iconColor: "#42A5F5", high: 19, low: 15, humidity: 82, condition: "Rain" },
  { day: "Thursday",  short: "Thu", WeatherIcon: CloudLightning, iconColor: "#7E57C2", high: 21, low: 16, humidity: 70, condition: "Thunderstorm" },
  { day: "Friday",    short: "Fri", WeatherIcon: Sun,           iconColor: "#FFB400", high: 25, low: 19, humidity: 55, condition: "Sunny" },
];

export default function WeatherScreen() {
  const [inputVal, setInputVal] = useState("");
  const [city, setCity] = useState("Tel Aviv");
  const [country, setCountry] = useState("IL");

  const handleSearch = () => {
    if (inputVal.trim()) {
      setCity(inputVal.trim());
      setCountry("");
      setInputVal("");
    }
  };

  return (
    <div style={{ flex: 1, display: "flex", flexDirection: "column", overflow: "hidden", background: "#F5F5F5" }}>
      {/* Status bar */}
      <div style={{ height: 32, background: "#1565C0", flexShrink: 0 }} />

      <div style={{ flex: 1, overflowY: "auto", scrollbarWidth: "none" }}>
        {/* Search */}
        <div style={{
          background: "#1976D2",
          padding: "10px 14px 14px",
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
                value={inputVal}
                onChange={e => setInputVal(e.target.value)}
                onKeyDown={e => e.key === "Enter" && handleSearch()}
                placeholder="Enter city name…"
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
              {inputVal && (
                <button onClick={() => setInputVal("")} style={{ background: "none", border: "none", cursor: "pointer", display: "flex" }}>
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

        {/* Main weather card */}
        <div style={{
          background: "linear-gradient(150deg, #1565C0 0%, #1976D2 50%, #1E88E5 100%)",
          margin: 14,
          borderRadius: 20,
          padding: "22px 20px 20px",
          boxShadow: "0 6px 24px rgba(21,101,192,0.3)",
          position: "relative",
          overflow: "hidden",
        }}>
          {/* Background circles */}
          <div style={{
            position: "absolute", top: -30, right: -20,
            width: 130, height: 130,
            borderRadius: "50%",
            background: "rgba(255,255,255,0.06)",
          }} />
          <div style={{
            position: "absolute", top: 10, right: 30,
            width: 70, height: 70,
            borderRadius: "50%",
            background: "rgba(255,255,255,0.04)",
          }} />

          {/* Location */}
          <div style={{ display: "flex", alignItems: "center", gap: 5, marginBottom: 12 }}>
            <Search size={12} color="rgba(255,255,255,0.7)" strokeWidth={2} />
            <span style={{ color: "rgba(255,255,255,0.85)", fontSize: 13, fontWeight: 600 }}>
              {city}{country ? `, ${country}` : ""}
            </span>
          </div>

          {/* Temperature */}
          <div style={{ display: "flex", alignItems: "flex-start", justifyContent: "space-between" }}>
            <div>
              <div style={{ display: "flex", alignItems: "flex-start" }}>
                <span style={{ color: "#fff", fontSize: 60, fontWeight: 900, lineHeight: 1 }}>22</span>
                <span style={{ color: "rgba(255,255,255,0.8)", fontSize: 28, fontWeight: 400, marginTop: 6 }}>°C</span>
              </div>
              <div style={{ color: "rgba(255,255,255,0.85)", fontSize: 15, fontWeight: 500, marginTop: 2 }}>
                Partly Cloudy
              </div>
              <div style={{ color: "rgba(255,255,255,0.55)", fontSize: 11, marginTop: 3 }}>
                Today, {new Date().toLocaleDateString("en-US", { weekday: "long" })}
              </div>
            </div>
            <Sun size={64} color="#FFE082" strokeWidth={1.2} style={{ marginTop: -4 }} />
          </div>

          {/* Details row */}
          <div style={{
            display: "flex",
            marginTop: 18,
            background: "rgba(0,0,0,0.15)",
            borderRadius: 12,
            overflow: "hidden",
          }}>
            {[
              { Icon: Droplets,    label: "Humidity",   value: "65%" },
              { Icon: Wind,        label: "Wind",       value: "3.2 m/s" },
              { Icon: Thermometer, label: "Feels like", value: "20°C" },
            ].map((item, i) => (
              <div key={item.label} style={{
                flex: 1,
                padding: "10px 8px",
                textAlign: "center",
                borderLeft: i > 0 ? "1px solid rgba(255,255,255,0.12)" : "none",
                display: "flex",
                flexDirection: "column",
                alignItems: "center",
                gap: 4,
              }}>
                <item.Icon size={16} color="rgba(255,255,255,0.7)" strokeWidth={1.8} />
                <div style={{ color: "#fff", fontSize: 13, fontWeight: 800 }}>{item.value}</div>
                <div style={{ color: "rgba(255,255,255,0.55)", fontSize: 9.5 }}>{item.label}</div>
              </div>
            ))}
          </div>
        </div>

        {/* 5-Day Forecast */}
        <div style={{ padding: "0 14px 24px" }}>
          <div style={{ fontSize: 14, fontWeight: 800, color: "#1A1A1A", marginBottom: 10 }}>
            5-Day Forecast
          </div>
          <div style={{
            background: "#fff",
            borderRadius: 16,
            overflow: "hidden",
            boxShadow: "0 2px 10px rgba(0,0,0,0.06)",
            border: "1px solid rgba(0,0,0,0.04)",
          }}>
            {FORECAST.map((day, idx) => {
              const isToday = idx === 0;
              return (
                <div key={day.short} style={{
                  display: "flex",
                  alignItems: "center",
                  padding: "13px 16px",
                  borderBottom: idx < FORECAST.length - 1 ? "1px solid #F5F5F5" : "none",
                  background: isToday ? "#F8FBFF" : "transparent",
                  gap: 12,
                }}>
                  {/* Day */}
                  <div style={{ width: 38 }}>
                    <div style={{ fontSize: 11, fontWeight: isToday ? 700 : 600, color: isToday ? "#1976D2" : "#1A1A1A" }}>
                      {isToday ? "Today" : day.short}
                    </div>
                    {isToday && <div style={{ fontSize: 9, color: "#1976D2", fontWeight: 600 }}>Now</div>}
                  </div>

                  {/* Icon + condition */}
                  <div style={{ width: 80, display: "flex", alignItems: "center", gap: 6 }}>
                    <day.WeatherIcon size={20} color={day.iconColor} strokeWidth={1.6} />
                    <span style={{ fontSize: 10, color: "#757575" }}>{day.condition}</span>
                  </div>

                  {/* Temps */}
                  <div style={{ flex: 1, display: "flex", alignItems: "center", gap: 6, justifyContent: "center" }}>
                    <span style={{ fontSize: 13, fontWeight: 800, color: "#E65100" }}>{day.high}°</span>
                    <div style={{
                      flex: 1,
                      height: 4,
                      background: "#F0F0F0",
                      borderRadius: 2,
                      overflow: "hidden",
                      maxWidth: 50,
                    }}>
                      <div style={{
                        width: `${((day.high - day.low) / 10) * 100}%`,
                        height: "100%",
                        background: `linear-gradient(90deg, #42A5F5, #EF6C00)`,
                        borderRadius: 2,
                      }} />
                    </div>
                    <span style={{ fontSize: 12, color: "#1976D2", fontWeight: 600 }}>{day.low}°</span>
                  </div>

                  {/* Humidity */}
                  <div style={{ display: "flex", alignItems: "center", gap: 4, width: 56 }}>
                    <Droplets size={11} color="#42A5F5" strokeWidth={2} />
                    <div style={{ flex: 1 }}>
                      <div style={{ height: 4, background: "#E3F2FD", borderRadius: 2, overflow: "hidden" }}>
                        <div style={{
                          width: `${day.humidity}%`,
                          height: "100%",
                          background: "#1976D2",
                          borderRadius: 2,
                        }} />
                      </div>
                      <div style={{ fontSize: 9, color: "#9E9E9E", marginTop: 1, textAlign: "right" }}>{day.humidity}%</div>
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
}
