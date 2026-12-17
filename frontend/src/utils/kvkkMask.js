// "Ahmet Yılmaz" → "A*** Y***"
export function maskName(name) {
  if (!name || !name.trim()) return '—';
  return name.trim().split(/\s+/).map(p => p[0] + '***').join(' ');
}

// "05321234567" → "0532***4567"
export function maskPhone(phone) {
  if (!phone || !phone.trim()) return '—';
  const d = phone.replace(/\D/g, '');
  if (d.length < 5) return '***';
  const prefixLen = Math.min(4, d.length - 4);
  return d.slice(0, prefixLen) + '***' + d.slice(-4);
}
