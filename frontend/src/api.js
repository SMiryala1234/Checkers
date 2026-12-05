// Small wrapper around fetch for the four backend endpoints.

async function request(method, url, body) {
  const response = await fetch(url, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : {},
    body: body ? JSON.stringify(body) : undefined,
  });
  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(data.message || `Request failed (${response.status})`);
  }
  return data;
}

export const createGame = (mode) => request('POST', '/api/games', { mode });
export const getGame = (id) => request('GET', `/api/games/${id}`);
export const playMove = (id, path) => request('POST', `/api/games/${id}/moves`, { path });
export const resign = (id) => request('POST', `/api/games/${id}/resign`);
