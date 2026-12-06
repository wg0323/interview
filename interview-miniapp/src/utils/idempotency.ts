import { sha256 } from 'js-sha256'

const BASE64_CHARS = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/'

function bytesToBase64(bytes: Uint8Array): string {
  let result = ''
  for (let index = 0; index < bytes.length; index += 3) {
    const first = bytes[index]
    const second = index + 1 < bytes.length ? bytes[index + 1] : 0
    const third = index + 2 < bytes.length ? bytes[index + 2] : 0
    const combined = (first << 16) | (second << 8) | third
    result += BASE64_CHARS[(combined >> 18) & 63]
    result += BASE64_CHARS[(combined >> 12) & 63]
    result += index + 1 < bytes.length ? BASE64_CHARS[(combined >> 6) & 63] : '='
    result += index + 2 < bytes.length ? BASE64_CHARS[combined & 63] : '='
  }
  return result
}

export function createIdempotencyKey(): string {
  return `m2-${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 12)}`
}

export function contentDigest(body: string): string {
  const bytes = new Uint8Array(sha256.array(body))
  return `sha-256=:${bytesToBase64(bytes)}:`
}
