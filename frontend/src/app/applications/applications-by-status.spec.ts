import { groupByStatus } from './applications-by-status';
import { ApplicationSummary } from './applications.service';

function application(id: string, status: string): ApplicationSummary {
  return {
    id,
    company: `Company ${id}`,
    role: 'Developer',
    status,
    salaryExpectation: null,
    submission: null,
  };
}

describe('groupByStatus', () => {
  it('groups the applications by status, in the order of their life cycle', () => {
    const groups = groupByStatus([
      application('1', 'CLOSED'),
      application('2', 'SUBMITTED'),
      application('3', 'INTERESTED'),
      application('4', 'IN_PROGRESS'),
      application('5', 'REJECTED'),
    ]);

    expect(groups.map((group) => group.label)).toEqual([
      'Interesado',
      'Enviada',
      'En proceso',
      'Rechazada',
      'Cerrada',
    ]);
  });

  it('keeps the order of the API inside each group', () => {
    const groups = groupByStatus([
      application('newest', 'INTERESTED'),
      application('other', 'SUBMITTED'),
      application('oldest', 'INTERESTED'),
    ]);

    expect(groups[0].applications.map((a) => a.id)).toEqual(['newest', 'oldest']);
  });

  it('only has groups for the statuses with applications', () => {
    expect(groupByStatus([application('1', 'INTERESTED')]).map((group) => group.status)).toEqual([
      'INTERESTED',
    ]);
    expect(groupByStatus([])).toEqual([]);
  });

  it('puts an unknown status last, with its name as it comes', () => {
    const groups = groupByStatus([application('1', 'ON_HOLD'), application('2', 'CLOSED')]);

    expect(groups.map((group) => group.label)).toEqual(['Cerrada', 'ON_HOLD']);
  });
});
