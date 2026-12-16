/** The colors of a company: a soft background and a dark text that reads on it. */
export interface CompanyColor {
  background: string;
  text: string;
}

/** The prototype's palette: 16 pairs, so that companies rarely repeat a color. */
export const COMPANY_PALETTE: readonly CompanyColor[] = [
  { background: '#E8EDF7', text: '#2F4B8C' },
  { background: '#FDE8E8', text: '#B4232C' },
  { background: '#E6F2E8', text: '#2F6B3B' },
  { background: '#FDF3DC', text: '#8A5A00' },
  { background: '#F1E8FA', text: '#6B2FA0' },
  { background: '#E0F4F4', text: '#0F6B6B' },
  { background: '#FCE8F1', text: '#A3195B' },
  { background: '#EAF2D9', text: '#4B6B12' },
  { background: '#FDE9DC', text: '#A6470F' },
  { background: '#E3EEFB', text: '#1E5AA8' },
  { background: '#EDE8E1', text: '#6B5239' },
  { background: '#F9E6F9', text: '#8A1F8A' },
  { background: '#DDF3EA', text: '#16795A' },
  { background: '#FBF0C9', text: '#7A6200' },
  { background: '#E4E6FA', text: '#3F3FA8' },
  { background: '#F3E3E3', text: '#7A2E2E' },
];

/**
 * The color of a company, derived from its name and never stored: the same name always gives the same
 * color, whatever its letter case, accents or spaces. Two companies may share a color.
 */
export function companyColor(company: string): CompanyColor {
  const name = company
    .normalize('NFD')
    .replace(/[̀-ͯ]/g, '')
    .toLowerCase()
    .trim()
    .replace(/\s+/g, ' ');
  let hash = 0;
  for (const character of name) {
    hash = (hash * 31 + character.charCodeAt(0)) >>> 0;
  }
  return COMPANY_PALETTE[hash % COMPANY_PALETTE.length];
}
