const env = import.meta.env

export const APP_CONFIG = {
  baseUrl: (env.VITE_API_BASE_URL as string | undefined) || 'http://127.0.0.1:8080',
  timeout: 15000,
  pageSize: 20,
  mockLoginCode: 'm2-mock',
} as const
