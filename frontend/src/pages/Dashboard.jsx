import { useEffect, useState, useCallback, useRef } from 'react';
import { incidentApi, teamApi, facilityApi, reportApi } from '../api/apiClient';
import { connectWebSocket, disconnectWebSocket } from '../api/websocket';
import LiveMap from '../components/LiveMap';
import IncidentList from '../components/IncidentList';
import IncidentDetail from '../components/IncidentDetail';
import TeamList from '../components/TeamList';
import FacilityList from '../components/FacilityList';
import CreateIncidentModal from '../components/CreateIncidentModal';
import StatsPanel from '../components/StatsPanel';
import { maskName } from '../utils/kvkkMask';

function Topbar({ summary, user, onLogout, activeTab, onTabChange }) {
  const isAdmin = user?.role === 'ADMIN';
  return (
    <div className="topbar">
      <div className="topbar-left">
        <span className="topbar-logo">112</span>
        <span className="topbar-title">Acil Çağrı Merkezi Dispatch Sistemi</span>
        <div className="topbar-tabs">
          <button
            className={`topbar-tab ${activeTab === 'map' ? 'active' : ''}`}
            onClick={() => onTabChange('map')}
          >
            🗺 Harita
          </button>
          {isAdmin && (
            <button
              className={`topbar-tab ${activeTab === 'stats' ? 'active' : ''}`}
              onClick={() => onTabChange('stats')}
            >
              📊 İstatistikler
            </button>
          )}
        </div>
      </div>
      <div className="topbar-stats">
        <div className="stat-item red">
          <div className="val">{summary.pendingIncidents ?? '—'}</div>
          <div className="lbl">Bekliyor</div>
        </div>
        <div className="stat-item yellow">
          <div className="val">{summary.activeIncidents ?? '—'}</div>
          <div className="lbl">Aktif</div>
        </div>
        <div className="stat-item green">
          <div className="val">{summary.resolvedIncidents ?? '—'}</div>
          <div className="lbl">Çözüldü</div>
        </div>
        <div className="stat-item blue">
          <div className="val">{summary.availableTeams ?? '—'}</div>
          <div className="lbl">Müsait Ekip</div>
        </div>
        <div className="stat-item">
          <div className="val" style={{ color: 'var(--text-secondary)', fontSize: 16 }}>
            {summary.avgResponseTimeMinutes != null
              ? `${summary.avgResponseTimeMinutes.toFixed(1)}dk`
              : '—'}
          </div>
          <div className="lbl">Ort. Yanıt</div>
        </div>
      </div>
      <div className="topbar-right">
        <span className="topbar-user">👤 {user?.fullName || user?.username}</span>
        <button className="btn-logout" onClick={onLogout}>Çıkış</button>
      </div>
    </div>
  );
}

function Toast({ toasts }) {
  return (
    <div className="toast-container">
      {toasts.map((t) => (
        <div key={t.id} className={`toast toast-${t.color}`}>
          <strong>{t.title}</strong>
          {t.body && <div style={{ marginTop: 2, color: 'var(--text-secondary)' }}>{t.body}</div>}
        </div>
      ))}
    </div>
  );
}

export default function Dashboard({ onLogout }) {
  const [incidents, setIncidents] = useState([]);
  const [teams, setTeams] = useState([]);
  const [facilities, setFacilities] = useState([]);
  const [summary, setSummary] = useState({});
  const [routes, setRoutes] = useState({});
  const [selectedIncident, setSelectedIncident] = useState(null);
  const [detailOpen, setDetailOpen] = useState(false);
  const [showModal, setShowModal] = useState(false);
  const [toasts, setToasts] = useState([]);
  const [activeTab, setActiveTab] = useState('map');
  const user = JSON.parse(localStorage.getItem('user') || '{}');
  const toastId = useRef(0);

  const addToast = useCallback((title, body, color = 'blue') => {
    const id = ++toastId.current;
    setToasts((prev) => [...prev, { id, title, body, color }]);
    setTimeout(() => setToasts((prev) => prev.filter((t) => t.id !== id)), 4000);
  }, []);

  const loadAll = useCallback(async () => {
    const [incRes, teamRes, facRes, sumRes] = await Promise.allSettled([
      incidentApi.getAll(),
      teamApi.getAll(),
      facilityApi.getAll(),
      reportApi.getSummary(),
    ]);
    if (incRes.status === 'fulfilled') {
      // ID'ye göre deduplicate — WebSocket + REST yarışı duplicate yaratabilir
      const seen = new Map();
      for (const i of incRes.value.data) seen.set(i.id, i);
      setIncidents([...seen.values()]);
    }
    if (teamRes.status === 'fulfilled') setTeams(teamRes.value.data);
    if (facRes.status === 'fulfilled') setFacilities(facRes.value.data);
    if (sumRes.status === 'fulfilled') setSummary(sumRes.value.data);
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  useEffect(() => {
    const ws = connectWebSocket({
      onIncident: (inc) => {
        setIncidents((prev) => {
          const idx = prev.findIndex((i) => i.id === inc.id);
          if (idx >= 0) {
            const next = [...prev];
            next[idx] = inc;
            // Aynı ID'li başka kopyaları temizle
            return next.filter((i, i2) => i.id !== inc.id || i2 === idx);
          }
          return [inc, ...prev];
        });
        setSelectedIncident((prev) => prev?.id === inc.id ? inc : prev);
        reportApi.getSummary().then((r) => setSummary(r.data));
        const statusMap = { BEKLIYOR: ['Yeni İhbar', 'red'], YONLENDIRILDI: ['Ekip Atandı', 'yellow'], COZULDU: ['Vaka Kapandı', 'green'] };
        const [title, color] = statusMap[inc.status] || ['İhbar Güncellendi', 'blue'];
        addToast(title, `#${inc.id} — ${maskName(inc.callerName)}`, color);
      },
      onTeam: (team) => {
        setTeams((prev) => {
          const idx = prev.findIndex((t) => t.id === team.id);
          if (idx >= 0) { const next = [...prev]; next[idx] = team; return next; }
          return [...prev, team];
        });
        reportApi.getSummary().then((r) => setSummary(r.data));
      },
      onFacility: (fac) => {
        setFacilities((prev) => {
          const idx = prev.findIndex((f) => f.id === fac.id);
          if (idx >= 0) { const next = [...prev]; next[idx] = fac; return next; }
          return [...prev, fac];
        });
      },
      onRoute: (route) => {
        setRoutes((prev) => {
          if (!route.active) {
            const next = { ...prev };
            delete next[route.teamId];
            return next;
          }
          return { ...prev, [route.teamId]: { waypoints: route.waypoints, returning: route.returning } };
        });
      },
    });
    return () => disconnectWebSocket();
  }, [addToast]);

  const handleIncidentSelect = (inc) => {
    setSelectedIncident(inc);
    setDetailOpen(true);
  };

  const handleDetailClose = () => {
    setDetailOpen(false);
    setTimeout(() => setSelectedIncident(null), 230);
  };

  const handleIncidentCreated = (inc) => {
    // WebSocket zaten onIncident üzerinden ekliyor; burada sadece toast + yenile
    addToast('Yeni İhbar Oluşturuldu', `#${inc.id} — ${maskName(inc.callerName)}`, 'red');
    loadAll();
  };

  return (
    <>
      <Topbar summary={summary} user={user} onLogout={onLogout} activeTab={activeTab} onTabChange={setActiveTab} />

      {activeTab === 'stats' && user?.role === 'ADMIN' ? (
        <StatsPanel />
      ) : (
      <div className="dashboard">
        <div className="panel-left">
          {/* Liste */}
          <div className={`panel-slide ${detailOpen ? 'slide-hidden-left' : ''}`}>
            <IncidentList
              incidents={incidents}
              selected={selectedIncident}
              onSelect={handleIncidentSelect}
              onUpdate={loadAll}
              onAdd={() => setShowModal(true)}
            />
          </div>
          {/* Detay */}
          <div className={`panel-slide ${detailOpen ? '' : 'slide-hidden-right'}`}>
            <IncidentDetail
              incident={selectedIncident}
              onBack={handleDetailClose}
              onUpdate={loadAll}
            />
          </div>
        </div>

        <LiveMap
          incidents={incidents}
          teams={teams}
          facilities={facilities}
          routes={routes}
          selectedIncident={selectedIncident}
        />

        <div className="panel-right">
          <div className="panel-section-teams">
            <TeamList teams={teams} onUpdate={loadAll} />
          </div>
          <div className="panel-section-facilities">
            <FacilityList facilities={facilities} />
          </div>
        </div>
      </div>
      )}

      {showModal && (
        <CreateIncidentModal
          onClose={() => setShowModal(false)}
          onCreated={handleIncidentCreated}
        />
      )}

      <Toast toasts={toasts} />
    </>
  );
}
