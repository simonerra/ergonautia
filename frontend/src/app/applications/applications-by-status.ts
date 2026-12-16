import { applicationStatusLabel, applicationStatusOrder } from './application-status-labels';
import { ApplicationSummary } from './applications.service';

/** The applications of one status, as the board shows them. */
export interface StatusGroup {
  status: string;
  label: string;
  applications: ApplicationSummary[];
}

/**
 * Groups the applications by status, in the order of the life cycle, only with the statuses that have
 * applications. Inside each group it keeps the order of the API. An unknown status goes last, so no application is lost.
 */
export function groupByStatus(applications: ApplicationSummary[]): StatusGroup[] {
  const byStatus = new Map<string, ApplicationSummary[]>();
  for (const application of applications) {
    byStatus.set(application.status, [...(byStatus.get(application.status) ?? []), application]);
  }
  const rank = (status: string) => {
    const index = applicationStatusOrder.indexOf(status);
    return index === -1 ? applicationStatusOrder.length : index;
  };
  return [...byStatus.entries()]
    .sort(([a], [b]) => rank(a) - rank(b))
    .map(([status, grouped]) => ({
      status,
      label: applicationStatusLabel(status),
      applications: grouped,
    }));
}
