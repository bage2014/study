/** 简单的日期格式化，未提供有效日期时原样返回 */
export function formatDate(value, locale) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return new Intl.DateTimeFormat(locale === 'en-US' ? 'en-US' : 'zh-CN', {
    year: 'numeric',
    month: 'short',
    day: 'numeric'
  }).format(date)
}

/** 统计正文字数并换算阅读时长（中文按 350 字/分钟估算） */
export function estimateReadTime(text) {
  const chars = String(text).replace(/\s+/g, '').length
  return Math.max(1, Math.round(chars / 350))
}
