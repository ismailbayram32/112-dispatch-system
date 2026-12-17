import { MapContainer, TileLayer, Marker, Popup, Polyline, useMap } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import { useEffect } from 'react';
import { maskName, maskPhone } from '../utils/kvkkMask';

// Fix Leaflet default icons
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
  iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
  shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
});

const makeIcon = (emoji, color) =>
  L.divIcon({
    html: `<div style="background:${color};border-radius:50%;width:32px;height:32px;display:flex;align-items:center;justify-content:center;font-size:16px;border:2px solid rgba(255,255,255,0.3);box-shadow:0 2px 8px rgba(0,0,0,0.5)">${emoji}</div>`,
    className: '',
    iconSize: [32, 32],
    iconAnchor: [16, 16],
  });

const incidentColors = { BEKLIYOR: '#da3633', YONLENDIRILDI: '#1f6feb', COZULDU: '#238636' };
const incidentIcons = { SAGLIK: '🚑', POLIS: '🚔', ITFAIYE: '🚒' };
const teamColors = { MUSAIT: '#238636', INTIKAL_EDIYOR: '#d29922', MUDAHALE_EDIYOR: '#da3633', TESISE_GECIYOR: '#e3613a', MERKEZE_DONUYOR: '#1f6feb' };
const teamIcons = { AMBULANS: '🚑', POLIS: '🚔', ITFAIYE: '🚒' };
const STATUS_LABEL = { BEKLIYOR: 'Bekliyor', YONLENDIRILDI: 'Yönlendirildi', COZULDU: 'Çözüldü' };
const TEAM_LABEL = { MUSAIT: 'Müsait', INTIKAL_EDIYOR: 'İntikal Ediyor', MUDAHALE_EDIYOR: 'Müdahale Ediyor', TESISE_GECIYOR: 'Tesise Geçiyor', MERKEZE_DONUYOR: 'Merkeze Dönüyor' };

function FlyTo({ target }) {
  const map = useMap();
  useEffect(() => {
    if (target?.location?.latitude) {
      map.flyTo([target.location.latitude, target.location.longitude], 14, { duration: 1 });
    }
  }, [target, map]);
  return null;
}

export default function LiveMap({ incidents, teams, facilities, routes = {}, selectedIncident }) {
  return (
    <div className="map-container">
      <MapContainer
        center={[41.0082, 28.9784]}
        zoom={11}
        style={{ height: '100%', width: '100%' }}
        zoomControl={true}
      >
        <TileLayer
          attribution='&copy; OpenStreetMap'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        <FlyTo target={selectedIncident} />

        {Object.entries(routes).map(([teamId, route]) => (
          route.waypoints && (
            <Polyline
              key={`route-${teamId}`}
              positions={route.waypoints.map(([lat, lng]) => [lat, lng])}
              pathOptions={{
                color: route.returning ? '#00e5ff' : '#ff1744',
                weight: 6,
                opacity: 0.9,
                dashArray: route.returning ? '12 6' : null,
              }}
            />
          )
        ))}

        {incidents.filter((i) => i.status !== 'COZULDU' && i.location).map((inc) => (
          <Marker
            key={`inc-${inc.id}`}
            position={[inc.location.latitude, inc.location.longitude]}
            icon={makeIcon(incidentIcons[inc.type] || '⚠️', incidentColors[inc.status] || '#da3633')}
          >
            <Popup>
              <strong>#{inc.id} — {maskName(inc.callerName)}</strong><br />
              {inc.location.fullAddress}<br />
              Durum: {STATUS_LABEL[inc.status]}<br />
              Tel: {maskPhone(inc.callerPhone)}
            </Popup>
          </Marker>
        ))}

        {teams.filter((t) => t.lastKnownLocation).map((team) => (
          <Marker
            key={`team-${team.id}`}
            position={[team.lastKnownLocation.latitude, team.lastKnownLocation.longitude]}
            icon={makeIcon(teamIcons[team.type] || '🚗', teamColors[team.status] || '#238636')}
          >
            <Popup>
              <strong>{team.teamCode}</strong><br />
              Tip: {team.type}<br />
              Durum: {TEAM_LABEL[team.status]}
            </Popup>
          </Marker>
        ))}

        {facilities.filter((f) => f.location).map((fac) => (
          <Marker
            key={`fac-${fac.id}`}
            position={[fac.location.latitude, fac.location.longitude]}
            icon={makeIcon(
              fac.type === 'HASTANE' ? '🏥' : fac.type === 'POLIS_MERKEZI' ? '🚔' : '🔥',
              fac.type === 'HASTANE' ? '#6e40c9' : fac.type === 'POLIS_MERKEZI' ? '#1f6feb' : '#e3613a'
            )}
          >
            <Popup>
              <strong>{fac.name}</strong><br />
              {fac.type === 'HASTANE' ? 'Hastane' : fac.type === 'POLIS_MERKEZI' ? 'Polis Merkezi' : 'İtfaiye İstasyonu'}<br />
              Doluluk: {fac.currentOccupancy}/{fac.totalCapacity}
            </Popup>
          </Marker>
        ))}
      </MapContainer>
    </div>
  );
}
