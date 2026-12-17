import { useEffect, useState } from 'react';
import { MapContainer, TileLayer, Marker } from 'react-leaflet';
import L from 'leaflet';
import { incidentApi } from '../api/apiClient';
import { maskName, maskPhone } from '../utils/kvkkMask';

const incidentPin = (type) => L.divIcon({
  html: `<div style="background:#da3633;border-radius:50% 50% 50% 0;width:28px;height:28px;transform:rotate(-45deg);border:2px solid #fff;box-shadow:0 2px 8px rgba(0,0,0,0.6);display:flex;align-items:center;justify-content:center">
    <span style="transform:rotate(45deg);font-size:13px">${{ SAGLIK: '🚑', POLIS: '🚔', ITFAIYE: '🚒' }[type] || '⚠️'}</span>
  </div>`,
  className: '',
  iconSize: [28, 28],
  iconAnchor: [14, 28],
});

const TYPE_ICON  = { SAGLIK: '🚑', POLIS: '🚔', ITFAIYE: '🚒' };
const TYPE_LABEL = { SAGLIK: 'Sağlık', POLIS: 'Polis', ITFAIYE: 'İtfaiye' };
const TEAM_ICON  = { AMBULANS: '🚑', POLIS: '🚔', ITFAIYE: '🚒' };

const PRIORITY_BADGE = { KRITIK: 'badge-red', YUKSEK: 'badge-orange', NORMAL: 'badge-yellow', DUSUK: 'badge-green' };
const PRIORITY_LABEL = { KRITIK: 'Kritik', YUKSEK: 'Yüksek', NORMAL: 'Normal', DUSUK: 'Düşük' };
const STATUS_BADGE  = { BEKLIYOR: 'badge-red', YONLENDIRILDI: 'badge-blue', COZULDU: 'badge-green' };
const STATUS_LABEL  = { BEKLIYOR: 'Bekliyor', YONLENDIRILDI: 'Yönlendirildi', COZULDU: 'Çözüldü' };
const TEAM_STATUS_LABEL = {
  MUSAIT: 'Müsait', INTIKAL_EDIYOR: 'İntikal Ediyor',
  MUDAHALE_EDIYOR: 'Müdahale Ediyor', MERKEZE_DONUYOR: 'Merkeze Dönüyor',
};
const TEAM_STATUS_BADGE = {
  MUSAIT: 'badge-green', INTIKAL_EDIYOR: 'badge-yellow',
  MUDAHALE_EDIYOR: 'badge-red', MERKEZE_DONUYOR: 'badge-blue',
};

function fmtDT(dt) {
  if (!dt) return '—';
  return new Date(dt).toLocaleString('tr-TR', { day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit' });
}

function Row({ label, children }) {
  return (
    <div className="detail-row">
      <span className="detail-label">{label}</span>
      <span className="detail-value">{children}</span>
    </div>
  );
}

function Section({ title, children }) {
  return (
    <div className="detail-section">
      <div className="detail-section-title">{title}</div>
      {children}
    </div>
  );
}

export default function IncidentDetail({ incident, onBack, onUpdate }) {
  const [dispatch, setDispatch] = useState(null);
  const [assigning, setAssigning] = useState(false);

  useEffect(() => {
    if (!incident) return;
    setDispatch(null);
    if (incident.status !== 'BEKLIYOR') {
      incidentApi.getDispatch(incident.id)
        .then(r => setDispatch(r.data))
        .catch(() => {});
    }
  }, [incident?.id, incident?.status]);

  if (!incident) return null;

  const handleAssign = async () => {
    setAssigning(true);
    try {
      await incidentApi.assign(incident.id);
      onUpdate();
      // dispatch bilgisini yenile
      incidentApi.getDispatch(incident.id)
        .then(r => setDispatch(r.data))
        .catch(() => {});
    } catch (err) {
      alert(err.response?.data?.error || err.response?.data || 'Ekip atanamadı!');
    } finally {
      setAssigning(false);
    }
  };

  const loc = incident.location;
  const locStr = loc?.fullAddress || (loc ? `${loc.latitude?.toFixed(5)}, ${loc.longitude?.toFixed(5)}` : '—');

  return (
    <div className="incident-detail">
      {/* Header */}
      <div className="detail-header">
        <button className="btn-back" onClick={onBack}>← Geri</button>
        <div className="detail-title">
          <span className="detail-id">#{incident.id}</span>
          <span style={{ fontSize: 20 }}>{TYPE_ICON[incident.type] || '⚠️'}</span>
        </div>
      </div>

      {/* Badges */}
      <div className="detail-badges">
        <span className={`badge ${STATUS_BADGE[incident.status]}`}>{STATUS_LABEL[incident.status]}</span>
        <span className={`badge ${PRIORITY_BADGE[incident.priority]}`}>{PRIORITY_LABEL[incident.priority]}</span>
        <span className="badge badge-gray">{TYPE_LABEL[incident.type]}</span>
      </div>

      <div className="detail-scroll">

        {/* Arayan */}
        <Section title="Arayan">
          <Row label="Ad Soyad">{maskName(incident.callerName)}</Row>
          <Row label="Telefon">
            {incident.callerPhone
              ? <a href={`tel:${incident.callerPhone}`} className="detail-phone">{maskPhone(incident.callerPhone)}</a>
              : '—'}
          </Row>
        </Section>

        {/* Konum */}
        <Section title="Konum">
          {loc?.latitude && (
            <div style={{ margin: '0 14px 10px', borderRadius: 6, overflow: 'hidden', border: '1px solid var(--border)', height: 140 }}>
              <MapContainer
                key={`${loc.latitude}-${loc.longitude}`}
                center={[loc.latitude, loc.longitude]}
                zoom={15}
                style={{ height: '100%', width: '100%' }}
                zoomControl={false}
                dragging={false}
                scrollWheelZoom={false}
                doubleClickZoom={false}
                attributionControl={false}
              >
                <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
                <Marker position={[loc.latitude, loc.longitude]} icon={incidentPin(incident.type)} />
              </MapContainer>
            </div>
          )}
          <Row label="Adres">{locStr}</Row>
          {loc?.latitude && (
            <Row label="Koordinat">
              <span style={{ fontFamily: 'monospace', fontSize: 11 }}>
                {loc.latitude.toFixed(5)}, {loc.longitude.toFixed(5)}
              </span>
            </Row>
          )}
        </Section>

        {/* Açıklama */}
        {incident.description && (
          <Section title="Açıklama">
            <div className="detail-description">{incident.description}</div>
          </Section>
        )}

        {/* Zaman çizelgesi */}
        <Section title="Zaman Çizelgesi">
          <Row label="İhbar">{fmtDT(incident.createdAt)}</Row>
          <Row label="Yönlendirildi">{dispatch ? fmtDT(dispatch.dispatchedAt) : '—'}</Row>
          <Row label="Varış">{dispatch ? fmtDT(dispatch.arrivedAtSceneAt) : '—'}</Row>
          <Row label="Tamamlandı">{dispatch ? fmtDT(dispatch.completedAt) : '—'}</Row>
        </Section>

        {/* Atanan ekip */}
        {dispatch && (dispatch.assignedTeam || dispatch.assignedTeamCode) && (
          <Section title="Atanan Ekip">
            <div className="detail-team-card">
              <span style={{ fontSize: 24 }}>
                {TEAM_ICON[dispatch.assignedTeam?.type] || '🚗'}
              </span>
              <div style={{ flex: 1 }}>
                <div style={{ fontWeight: 600, fontSize: 14 }}>
                  {dispatch.assignedTeam?.teamCode || dispatch.assignedTeamCode || '—'}
                </div>
                <div style={{ fontSize: 12, color: 'var(--text-secondary)', marginTop: 2 }}>
                  {dispatch.assignedTeam?.type || 'Geçmiş kayıt'}
                </div>
              </div>
              {dispatch.assignedTeam ? (
                <span className={`badge ${TEAM_STATUS_BADGE[dispatch.assignedTeam.status] || 'badge-gray'}`}>
                  {TEAM_STATUS_LABEL[dispatch.assignedTeam.status] || dispatch.assignedTeam.status}
                </span>
              ) : (
                <span className="badge badge-green">Çözüldü</span>
              )}
            </div>
          </Section>
        )}

        {/* Aksiyon */}
        {incident.status === 'BEKLIYOR' && (
          <div style={{ padding: '0 14px 14px' }}>
            <button
              className="btn btn-primary"
              style={{ width: '100%', padding: '10px' }}
              onClick={handleAssign}
              disabled={assigning}
            >
              {assigning ? 'Atanıyor...' : '⚡ En Yakın Ekibi Ata'}
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
