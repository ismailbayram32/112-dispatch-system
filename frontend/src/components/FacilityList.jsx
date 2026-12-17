const TYPE_ICON = { HASTANE: '🏥', ITFAIYE_ISTASYONU: '🚒', POLIS_MERKEZI: '🚔' };

function getBarColor(pct) {
  if (pct >= 90) return '#f85149';
  if (pct >= 70) return '#e3b341';
  return '#3fb950';
}

function OccupancyCard({ facility }) {
  const pct = facility.totalCapacity > 0
    ? Math.round((facility.currentOccupancy / facility.totalCapacity) * 100)
    : 0;
  return (
    <div className="facility-card">
      <div className="facility-name">
        {TYPE_ICON[facility.type]} {facility.name}
      </div>
      <div className="facility-bar-wrap">
        <div className="facility-bar">
          <div className="facility-bar-fill" style={{ width: `${pct}%`, background: getBarColor(pct) }} />
        </div>
        <span className="facility-pct">{pct}%</span>
      </div>
      <div style={{ fontSize: 11, color: 'var(--text-secondary)', marginTop: 4 }}>
        {facility.currentOccupancy} / {facility.totalCapacity} doluluk
      </div>
    </div>
  );
}

function SimpleCard({ facility }) {
  return (
    <div className="facility-card">
      <div className="facility-name">
        {TYPE_ICON[facility.type]} {facility.name}
      </div>
    </div>
  );
}

export default function FacilityList({ facilities }) {
  const hospitals = facilities.filter((f) => f.type === 'HASTANE');
  const police    = facilities.filter((f) => f.type === 'POLIS_MERKEZI');
  const fire      = facilities.filter((f) => f.type === 'ITFAIYE_ISTASYONU');

  return (
    <>
      <div className="panel-header">
        <h3>Tesisler</h3>
      </div>
      <div className="panel-body">
        {hospitals.length > 0 && (
          <>
            <div className="section-title">Hastaneler</div>
            {hospitals.map((f) => <OccupancyCard key={f.id} facility={f} />)}
          </>
        )}
        {police.length > 0 && (
          <>
            <div className="section-title">Emniyet Müdürlükleri</div>
            {police.map((f) => <OccupancyCard key={f.id} facility={f} />)}
          </>
        )}
        {fire.length > 0 && (
          <>
            <div className="section-title">İtfaiye İstasyonları</div>
            {fire.map((f) => <SimpleCard key={f.id} facility={f} />)}
          </>
        )}
      </div>
    </>
  );
}
