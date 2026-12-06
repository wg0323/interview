const DIFFICULTY_LABELS: Record<number, string> = {
  1: '简单',
  2: '中等',
  3: '困难',
}

const TYPE_LABELS: Record<number, string> = {
  1: '基础题',
  2: '场景题',
  3: '排查题',
}

export function difficultyLabel(value?: number): string {
  return value ? DIFFICULTY_LABELS[value] ?? '' : ''
}

export function difficultyClass(value?: number): string {
  if (value === 1) {
    return 'tag--success'
  }
  if (value === 3) {
    return 'tag--danger'
  }
  return 'tag--warn'
}

export function typeLabel(value?: number): string {
  return value ? TYPE_LABELS[value] ?? '' : ''
}

export function shortDate(value?: string): string {
  if (!value) {
    return ''
  }
  return value.length >= 10 ? value.slice(5, 10) : value
}

export function formatCount(value?: number): string {
  return value && value > 0 ? String(value) : '0'
}
