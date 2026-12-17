import { useState } from 'react';
import { incidentApi } from '../api/apiClient';
import { maskName } from '../utils/kvkkMask';

const TYPE_ICON = { SAGLIK: '🚑', POLIS: '🚔', ITFAIYE: '🚒' };
const PRIORITY_BADGE = {
  KRITIK: 'badge-red',
  YUKSEK: 'badge-orange',
  NORMAL: 'badge-yellow',
  DUSUK: 'badge-green',
};
const PRIORITY_LABEL = { KRITIK: 'Kritik', YUKSEK: 'Yüksek', NORMAL: 'Normal', DUSUK: 'Düşük' };
const STATUS_BADGE = { BEKLIYOR: 'badge-red', YONLENDIRILDI: 'badge-blue', COZULDU: 'badge-green' };
const STATUS_LABEL = { BEKLIYOR: 'Bekliyor', YONLENDIRILDI: 'Yönlendirildi', COZULDU: 'Çözüldü' };

function fmtTime(dt) {
  if (!dt) return '';
  const d = new Date(dt);
  return d.toLocaleTimeString('tr-TR', { hour: '2-digit', minute: '2-digit' });
}

const COLLAPSED_COUNT = 5;

export default function IncidentList({ incidents, selected, onSelect, onUpdate, onAdd }) {
  const [historyOpen, setHistoryOpen] = useState(false);

  const handleAssign = async (e, id) => {
    e.stopPropagation();
    try {
      await incidentApi.assign(id);
      onUpdate();
    } catch (err) {
      alert(err.response?.data?.error || err.response?.data || 'Ekip atanamadı!');
    }
  };

  const active   = incidents.filter((i) => i.status !== 'COZULDU');
  const resolved = incidents.filter((i) => i.status === 'COZULDU')
                            .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));
  const displayed = historyOpen ? resolved : resolved.slice(0, COLLAPSED_COUNT);

  return (
    <>
      <div className="panel-header">
        <h3>İhbarlar ({active.length})</h3>
        <button className="btn btn-danger btn-sm" onClick={onAdd}>+ Yeni</button>
      </div>
      <div className="panel-body">

        {/* ── Aktif ihbarlar ── */}
        {active.length === 0 && (
          <div style={{ color: 'var(--text-secondary)', fontSize: 13, padding: '12px 0', textAlign: 'center' }}>
            Bekleyen ihbar yok
          </div>
        )}
        {active.map((inc) => (
          <div
            key={inc.id}
            className={`incident-card ${selected?.id === inc.id ? 'selected' : ''}`}
            onClick={() => onSelect(inc)}
          >
            <div className="incident-header">
              <span className="incident-id">#{inc.id} {TYPE_ICON[inc.type]}</span>
              <span className={`badge ${PRIORITY_BADGE[inc.priority]}`}>{PRIORITY_LABEL[inc.priority]}</span>
            </div>
            <div className="incident-caller">{maskName(inc.callerName)}</div>
            <div className="incident-address">
              {inc.location?.fullAddress || `${inc.location?.latitude?.toFixed(4)}, ${inc.location?.longitude?.toFixed(4)}`}
            </div>
            <div className="incident-footer">
              <span className={`badge ${STATUS_BADGE[inc.status]}`}>{STATUS_LABEL[inc.status]}</span>
              <div style={{ display: 'flex', gap: 6, alignItems: 'center' }}>
                <span className="incident-time">{fmtTime(inc.createdAt)}</span>
                {inc.status === 'BEKLIYOR' && (
                  <button className="btn btn-primary btn-sm" onClick={(e) => handleAssign(e, inc.id)}>
                    Ata
                  </button>
                )}
              </div>
            </div>
          </div>
        ))}

        {/* ── Geçmiş ihbarlar ── */}
        {resolved.length > 0 && (
          <>
            <div className="section-title" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <span>Geçmiş ({resolved.length})</span>
              {resolved.length > COLLAPSED_COUNT && (
                <button
                  onClick={() => setHistoryOpen((v) => !v)}
                  style={{ background: 'none', border: 'none', color: 'var(--accent-blue)', fontSize: 11, cursor: 'pointer', padding: 0 }}
                >
                  {historyOpen ? 'Daralt' : `Tümü (${resolved.length})`}
                </button>
              )}
            </div>
            {displayed.map((inc) => (
              <div
                key={inc.id}
                className={`incident-card ${selected?.id === inc.id ? 'selected' : ''}`}
                onClick={() => onSelect(inc)}
                style={{ opacity: 0.6 }}
              >
                <div className="incident-header">
                  <span className="incident-id">#{inc.id} {TYPE_ICON[inc.type]}</span>
                  <span className={`badge ${PRIORITY_BADGE[inc.priority] || 'badge-green'}`}>
                    {PRIORITY_LABEL[inc.priority] || inc.priority}
                  </span>
                </div>
                <div className="incident-caller">{maskName(inc.callerName)}</div>
                <div className="incident-footer">
                  <span className="badge badge-green">Çözüldü</span>
                  <span className="incident-time">{fmtTime(inc.createdAt)}</span>
                </div>
              </div>
            ))}
          </>
        )}
      </div>
    </>
  );
}
