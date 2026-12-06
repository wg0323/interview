export const logger = {
  info: (...args: unknown[]) => {
    if (import.meta.env.DEV) {
      console.log('[interview]', ...args)
    }
  },
  warn: (...args: unknown[]) => {
    if (import.meta.env.DEV) {
      console.warn('[interview]', ...args)
    }
  },
}
