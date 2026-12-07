/** 生成幂等请求头：Idempotency-Key 与 Content-Digest（sha-256=:<base64>:） */
export async function idempotentHeaders(
  body?: unknown
): Promise<Record<string, string>> {
  const headers: Record<string, string> = {
    // 32 位 [A-Za-z0-9_-]，满足后端 8~128 位要求
    "Idempotency-Key": crypto.randomUUID().replace(/-/g, "")
  };
  if (body !== undefined) {
    const text = JSON.stringify(body);
    const digest = await crypto.subtle.digest(
      "SHA-256",
      new TextEncoder().encode(text)
    );
    let binary = "";
    new Uint8Array(digest).forEach(byte => {
      binary += String.fromCharCode(byte);
    });
    headers["Content-Digest"] = `sha-256=:${btoa(binary)}:`;
  }
  return headers;
}
