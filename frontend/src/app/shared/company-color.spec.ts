import { COMPANY_PALETTE, companyColor } from './company-color';

describe('companyColor', () => {
  it('gives the same company the same color every time', () => {
    expect(companyColor('Acme')).toEqual(companyColor('Acme'));
  });

  it('ignores letter case, accents and surrounding or repeated spaces', () => {
    expect(companyColor(' acme ')).toEqual(companyColor('Acme'));
    expect(companyColor('Telefónica')).toEqual(companyColor('telefonica'));
    expect(companyColor('Pied  Piper')).toEqual(companyColor('Pied Piper'));
  });

  it('always picks one of the 16 colors of the palette', () => {
    expect(COMPANY_PALETTE).toHaveLength(16);
    for (const company of ['Acme', 'Globex', 'Initech', 'Umbrella', 'Hooli', '', 'Ñandú SpA']) {
      expect(COMPANY_PALETTE).toContainEqual(companyColor(company));
    }
  });

  it('spreads different companies over the palette', () => {
    const companies = [
      'Acme',
      'Globex',
      'Initech',
      'Umbrella',
      'Hooli',
      'Wayne',
      'Wonka',
      'Tyrell',
    ];
    const colors = new Set(companies.map((company) => companyColor(company).text));
    expect(colors.size).toBeGreaterThan(1);
  });
});
