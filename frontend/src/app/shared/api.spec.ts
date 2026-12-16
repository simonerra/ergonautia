import { apiUrl } from './api';

describe('apiUrl', () => {
  it('puts the API prefix before a path', () => {
    expect(apiUrl('applications')).toBe('/api/applications');
  });

  it('keeps the nested parts of the path', () => {
    expect(apiUrl('applications/42/submission')).toBe('/api/applications/42/submission');
  });
});
