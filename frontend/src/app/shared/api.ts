/** The prefix of every API path; the dev server proxy sends it to the backend. */
export const API_BASE = '/api';

/** The URL of an API path, such as `applications/42`. */
export function apiUrl(path: string): string {
  return `${API_BASE}/${path}`;
}
