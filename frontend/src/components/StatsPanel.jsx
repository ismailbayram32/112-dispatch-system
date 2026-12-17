import { useEffect, useState, useCallback } from 'react';
import { reportApi, facilityApi } from '../api/apiClient';

const TYPE_LABEL     = { SAGLIK: '🚑 Sağlık', POLIS: '🚔 Polis', ITFAIYE: '🚒 İtfaiye' };
const PRIORITY_LABEL = { KRITIK: 'Kritik', YUKSEK: 'Yüksek', NORMAL: 'Normal', DUSUK: 'Düşük' };
const PRIORITY_COLOR = { KRITIK: '#f85149', YUKSEK: '#f0883e', NORMAL: '#e3b341', DUSUK: '#3fb950' };
const TYPE_COLOR     = { SAGLIK: '#58a6ff', POLIS: '#bc8cff', ITFAIYE: '#f0883e' };
const TEAM_STATUS_LABEL = {
  MUSAIT: 'Müsait', INTIKAL_EDIYOR: 'İntikal Ediyor',
  MUDAHALE_EDIYOR: 'Müdahale Ediyor', MERKEZE_DONUYOR: 'Merkeze Dönüyor',
  TESISE_GECIYOR: 'Tesise Geçiyor',
};
const TEAM_STATUS_COLOR = {
  MUSAIT: '#3fb950', INTIKAL_EDIYOR: '#e3b341',
  MUDAHALE_EDIYOR: '#f85149', MERKEZE_DONUYOR: '#58a6ff',
  TESISE_GECIYOR: '#bc8cff',
};
const TEAM_TYPE_LABEL = { AMBULANS: '🚑 Ambulans', POLIS: '🚔 Polis', ITFAIYE: '🚒 İtfaiye' };

function BarChart({ items, maxOverride }) {
  const max = maxOverride ?? Math.max(...items.map((i) => i.value), 1);
  return (
    <div className="stats-barchart">
      {items.map(({ key, label, value, color }) => (
        <div key={key} className="stats-bar-row">
          <div className="stats-bar-label">{label}</div>
          <div className="stats-bar-track">
            <div
              className="stats-bar-fill"
              style={{ width: `${(value / max) * 100}%`, background: color }}
            />
          </div>
          <div className="stats-bar-value">{value}</div>
        </div>
      ))}
    </div>
  );
}

function StatCard({ label, value, color, sub }) {
  return (
    <div className="stats-card">
      <div className="stats-card-value" style={{ color }}>{value}</div>
      <div className="stats-card-label">{label}</div>
      {sub && <div className="stats-card-sub">{sub}</div>}
    </div>
  );
}

function Section({ title, children }) {
  return (
    <div className="stats-section">
      <div className="stats-section-title">{title}</div>
      {children}
    </div>
  );
}

function fmtMin(m) {
  if (!m || m === 0) return '—';
  if (m < 1) return `${Math.round(m * 60)}s`;
  return `${m.toFixed(1)} dk`;
}

export default function StatsPanel() {
  const [stats, setStats] = useState(null);
  const [facilities, setFacilities] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    const [sRes, fRes] = await Promise.allSettled([
      reportApi.getStats(),
      facilityApi.getAll(),
    ]);
    if (sRes.status === 'fulfilled') setStats(sRes.value.data);
    if (fRes.status === 'fulfilled') setFacilities(fRes.value.data);
    setLoading(false);
  }, []);

  useEffect(() => {
    load();
    const interval = setInterval(load, 15000);
    return () => clearInterval(interval);
  }, [load]);

  if (loading) {
    return <div className="stats-loading">İstatistikler yükleniyor…</div>;
  }

  if (!stats) {
    return <div className="stats-loading">Veri alınamadı.</div>;
  }

  const incidentTypeItems = Object.entries(stats.incidentsByType || {}).map(([k, v]) => ({
    key: k, label: TYPE_LABEL[k] || k, value: v, color: TYPE_COLOR[k] || '#8b949e',
  }));

  const incidentPriorityItems = Object.entries(stats.incidentsByPriority || {}).map(([k, v]) => ({
    key: k, label: PRIORITY_LABEL[k] || k, value: v, color: PRIORITY_COLOR[k] || '#8b949e',
  }));

  const teamStatusItems = Object.entries(stats.teamsByStatus || {})
    .filter(([, v]) => v > 0)
    .map(([k, v]) => ({
      key: k, label: TEAM_STATUS_LABEL[k] || k, value: v, color: TEAM_STATUS_COLOR[k] || '#8b949e',
    }));

  const teamTypeItems = Object.entries(stats.teamsByType || {}).map(([k, v]) => ({
    key: k, label: TEAM_TYPE_LABEL[k] || k, value: v, color: TYPE_COLOR[k] || '#8b949e',
  }));

  const hospitals = facilities.filter((f) => f.totalCapacity > 0);

  return (
    <div className="stats-panel">
      {/* Özet Kartları */}
      <div className="stats-cards-row">
        <StatCard label="Toplam İhbar"   value={stats.totalIncidents}   color="#e6edf3" />
        <StatCard label="Bekliyor"        value={stats.pendingIncidents}  color="#f85149" />
        <StatCard label="Aktif"           value={stats.activeIncidents}   color="#e3b341" />
        <StatCard label="Çözüldü"         value={stats.resolvedIncidents} color="#3fb950" />
        <StatCard label="Müsait Ekip"     value={stats.availableTeams}    color="#58a6ff" />
        <StatCard label="Görevde"         value={stats.onDutyTeams}       color="#f0883e" />
      </div>

      <div className="stats-grid">
        {/* İhbar Türü */}
        <Section title="İhbar Türü Dağılımı">
          <BarChart items={incidentTypeItems} />
        </Section>

        {/* Öncelik */}
        <Section title="Öncelik Dağılımı">
          <BarChart items={incidentPriorityItems} />
        </Section>

        {/* Yanıt Süreleri */}
        <Section title="Yanıt Süreleri (Ortalama)">
          <div className="stats-time-grid">
            <div className="stats-time-card">
              <div className="stats-time-value">{fmtMin(stats.avgResponseTimeMinutes)}</div>
              <div className="stats-time-label">İhbar → Ekip Atama</div>
            </div>
            <div className="stats-time-card">
              <div className="stats-time-value">{fmtMin(stats.avgArrivalTimeMinutes)}</div>
              <div className="stats-time-label">Atama → Sahaya Varış</div>
            </div>
            <div className="stats-time-card">
              <div className="stats-time-value">{fmtMin(stats.avgResolutionTimeMinutes)}</div>
              <div className="stats-time-label">Atama → Tamamlanma</div>
            </div>
          </div>
        </Section>

        {/* Ekip Durumu */}
        <Section title="Ekip Durumu">
          <BarChart items={teamStatusItems} maxOverride={75} />
        </Section>

        {/* Ekip Tipi */}
        <Section title="Ekip Tipi Dağılımı">
          <BarChart items={teamTypeItems} />
        </Section>

        {/* Hastane Doluluk */}
        {hospitals.length > 0 && (
          <Section title="Hastane Doluluk Oranları">
            <BarChart
              items={hospitals.map((f) => ({
                key: f.id,
                label: f.name.replace(' Hastanesi', '').replace(' E.A.', ''),
                value: f.currentOccupancy,
                color: (() => {
                  const pct = f.currentOccupancy / f.totalCapacity;
                  if (pct >= 0.9) return '#f85149';
                  if (pct >= 0.7) return '#e3b341';
                  return '#3fb950';
                })(),
              }))}
              maxOverride={Math.max(...hospitals.map((f) => f.totalCapacity), 1)}
            />
          </Section>
        )}
      </div>

      <div className="stats-footer">
        Her 15 saniyede bir otomatik yenilenir
      </div>
    </div>
  );
}
