import { useState } from 'react';
import { MapContainer, TileLayer, Marker, useMapEvents } from 'react-leaflet';
import L from 'leaflet';
import { incidentApi } from '../api/apiClient';

const TYPES = [
  { value: 'SAGLIK', label: '🚑 Sağlık' },
  { value: 'POLIS', label: '🚔 Polis' },
  { value: 'ITFAIYE', label: '🚒 İtfaiye' },
];

const PRIORITIES = [
  { value: 'KRITIK', label: '🔴 Kritik' },
  { value: 'YUKSEK', label: '🟠 Yüksek' },
  { value: 'NORMAL', label: '🟡 Normal' },
  { value: 'DUSUK', label: '🟢 Düşük' },
];

const pinIcon = L.divIcon({
  html: `<div style="background:#da3633;border-radius:50% 50% 50% 0;width:24px;height:24px;transform:rotate(-45deg);border:2px solid #fff;box-shadow:0 2px 6px rgba(0,0,0,0.5)"></div>`,
  className: '',
  iconSize: [24, 24],
  iconAnchor: [12, 24],
});

function ClickHandler({ onPick }) {
  useMapEvents({ click: (e) => onPick(e.latlng.lat, e.latlng.lng) });
  return null;
}

export default function CreateIncidentModal({ onClose, onCreated }) {
  const [form, setForm] = useState({
    callerName: '',
    callerPhone: '',
    type: 'SAGLIK',
    priority: 'NORMAL',
    description: '',
    location: { latitude: 41.0082, longitude: 28.9784, fullAddress: '' },
  });
  const [loading, setLoading] = useState(false);

  const set = (field, val) => setForm((f) => ({ ...f, [field]: val }));
  const setLoc = (field, val) =>
    setForm((f) => ({ ...f, location: { ...f.location, [field]: val } }));

  const handleMapClick = (lat, lng) => {
    setForm((f) => ({
      ...f,
      location: { ...f.location, latitude: parseFloat(lat.toFixed(6)), longitude: parseFloat(lng.toFixed(6)) },
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await incidentApi.create(form);
      onCreated(res.data);
      onClose();
    } catch (err) {
      alert(err.response?.data?.error || 'Hata oluştu!');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" style={{ maxWidth: 560 }} onClick={(e) => e.stopPropagation()}>
        <h3>Yeni İhbar Kaydı</h3>
        <form onSubmit={handleSubmit}>
          <div className="form-row">
            <div className="form-group">
              <label>Arayan Adı</label>
              <input required value={form.callerName} onChange={(e) => set('callerName', e.target.value)} placeholder="Ad Soyad" />
            </div>
            <div className="form-group">
              <label>Telefon</label>
              <input required value={form.callerPhone} onChange={(e) => set('callerPhone', e.target.value)} placeholder="0555 000 0000" />
            </div>
          </div>
          <div className="form-row">
            <div className="form-group">
              <label>Olay Türü</label>
              <select value={form.type} onChange={(e) => set('type', e.target.value)}>
                {TYPES.map((t) => <option key={t.value} value={t.value}>{t.label}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label>Öncelik</label>
              <select value={form.priority} onChange={(e) => set('priority', e.target.value)}>
                {PRIORITIES.map((p) => <option key={p.value} value={p.value}>{p.label}</option>)}
              </select>
            </div>
          </div>

          {/* Mini harita — tıklayarak konum seç */}
          <div className="form-group">
            <label>Konum — haritaya tıklayarak pin koy</label>
            <div style={{ height: 200, borderRadius: 6, overflow: 'hidden', border: '1px solid var(--border)' }}>
              <MapContainer
                center={[form.location.latitude, form.location.longitude]}
                zoom={12}
                style={{ height: '100%', width: '100%' }}
                zoomControl={true}
              >
                <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
                <ClickHandler onPick={handleMapClick} />
                <Marker
                  position={[form.location.latitude, form.location.longitude]}
                  icon={pinIcon}
                />
              </MapContainer>
            </div>
            <div style={{ display: 'flex', gap: 8, marginTop: 6, fontSize: 12, color: 'var(--text-secondary)' }}>
              <span>Enlem: <strong style={{ color: 'var(--text)' }}>{form.location.latitude}</strong></span>
              <span>Boylam: <strong style={{ color: 'var(--text)' }}>{form.location.longitude}</strong></span>
            </div>
          </div>

          <div className="form-group">
            <label>Adres (isteğe bağlı)</label>
            <input value={form.location.fullAddress} onChange={(e) => setLoc('fullAddress', e.target.value)} placeholder="Kadıköy, İstanbul" />
          </div>
          <div className="form-group">
            <label>Açıklama</label>
            <textarea value={form.description} onChange={(e) => set('description', e.target.value)} placeholder="Olay açıklaması..." />
          </div>
          <div className="modal-footer">
            <button type="button" className="btn" onClick={onClose}>İptal</button>
            <button type="submit" className="btn btn-danger" disabled={loading}>
              {loading ? 'Kaydediliyor...' : 'İhbar Oluştur'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
