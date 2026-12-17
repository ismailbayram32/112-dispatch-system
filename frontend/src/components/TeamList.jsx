import { teamApi } from '../api/apiClient';

const TYPE_ICON = { AMBULANS: '🚑', POLIS: '🚔', ITFAIYE: '🚒' };

const STATUS_INFO = {
  MUSAIT: { label: 'Müsait', badge: 'badge-green' },
  INTIKAL_EDIYOR: { label: 'İntikal Ediyor', badge: 'badge-yellow' },
  MUDAHALE_EDIYOR: { label: 'Müdahale Ediyor', badge: 'badge-red' },
  TESISE_GECIYOR: { label: 'Tesise Geçiyor', badge: 'badge-orange' },
  MERKEZE_DONUYOR: { label: 'Merkeze Dönüyor', badge: 'badge-blue' },
};

const NEXT_STATUSES = {
  INTIKAL_EDIYOR: ['MUDAHALE_EDIYOR', 'TESISE_GECIYOR', 'MUSAIT'],
  MUDAHALE_EDIYOR: ['TESISE_GECIYOR', 'MERKEZE_DONUYOR', 'MUSAIT'],
  TESISE_GECIYOR: ['MERKEZE_DONUYOR', 'MUSAIT'],
  MERKEZE_DONUYOR: ['MUSAIT'],
};

const STATUS_LABELS = {
  MUSAIT: 'Müsait',
  INTIKAL_EDIYOR: 'İntikal Ediyor',
  MUDAHALE_EDIYOR: 'Müdahale Ediyor',
  TESISE_GECIYOR: 'Tesise Geçiyor',
  MERKEZE_DONUYOR: 'Merkeze Dönüyor',
};

export default function TeamList({ teams, onUpdate }) {
  const handleStatusChange = async (teamId, newStatus) => {
    try {
      await teamApi.updateStatus(teamId, newStatus);
      onUpdate();
    } catch (err) {
      alert(err.response?.data?.error || 'Durum güncellenemedi!');
    }
  };

  const available = teams.filter((t) => t.status === 'MUSAIT');
  const onDuty = teams.filter((t) => t.status !== 'MUSAIT');

  return (
    <>
      <div className="panel-header">
        <h3>Ekipler</h3>
        <span className="badge badge-green">{available.length} Müsait</span>
      </div>
      <div className="panel-body">
        {onDuty.length === 0 ? (
          <div style={{ color: 'var(--text-secondary)', fontSize: 13, padding: '12px 0', textAlign: 'center' }}>
            Şu an görevde araç yok
          </div>
        ) : (
          <>
            <div className="section-title">Görevde ({onDuty.length})</div>
            {onDuty.map((team) => (
              <TeamCard key={team.id} team={team} onStatusChange={handleStatusChange} />
            ))}
          </>
        )}
      </div>
    </>
  );
}

function TeamCard({ team, onStatusChange }) {
  const info = STATUS_INFO[team.status] || STATUS_INFO.MUSAIT;
  const nextStatuses = NEXT_STATUSES[team.status];

  return (
    <div className="team-card">
      <span className="team-icon">{TYPE_ICON[team.type]}</span>
      <div className="team-info">
        <div className="team-code">{team.teamCode}</div>
        <div className="team-status">
          <span className={`badge ${info.badge}`}>{info.label}</span>
        </div>
      </div>
      {nextStatuses && (
        <select
          className="status-select"
          value=""
          onChange={(e) => { if (e.target.value) onStatusChange(team.id, e.target.value); }}
        >
          <option value="">Durum</option>
          {nextStatuses.map((s) => (
            <option key={s} value={s}>{STATUS_LABELS[s]}</option>
          ))}
        </select>
      )}
    </div>
  );
}
