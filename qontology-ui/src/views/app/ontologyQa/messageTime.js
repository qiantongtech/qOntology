function parseDate(value) {
  if (value instanceof Date) return value;
  const text = String(value || '').replace(' ', 'T');
  return new Date(/^\d{4}-\d\d-\d\dT\d\d:\d\d(?::\d\d)?$/.test(text) ? `${text}+08:00` : text);
}

export function formatMessageTime(value = new Date()) {
  const date = parseDate(value);
  if (Number.isNaN(date.getTime())) return '';
  const parts = Object.fromEntries(new Intl.DateTimeFormat('zh-CN', {
    timeZone: 'Asia/Shanghai', year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit', hourCycle: 'h23',
  }).formatToParts(date).map((part) => [part.type, part.value]));
  return `${parts.year}-${parts.month}-${parts.day} ${parts.hour}:${parts.minute}:${parts.second}`;
}

export function formatSessionTime(value, reference = Date.now()) {
  const time = parseDate(value).getTime();
  if (!value || Number.isNaN(time)) return '';
  const elapsed = Math.max(0, reference - time);
  if (elapsed < 60000) return '刚刚';
  if (elapsed < 3600000) return `${Math.floor(elapsed / 60000)}分钟前`;
  if (elapsed < 43200000) return `${Math.floor(elapsed / 3600000)}小时前`;
  if (elapsed < 86400000) return '半天前';
  return `${Math.floor(elapsed / 86400000)}天前`;
}
