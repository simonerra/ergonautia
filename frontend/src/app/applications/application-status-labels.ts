/** How each status of the API (ApplicationStatus) is shown in the interface, in Spanish (glossary). */
export const applicationStatusLabels: Record<string, string> = {
  INTERESTED: 'Interesado',
  SUBMITTED: 'Enviada',
  IN_PROGRESS: 'En proceso',
  OFFER_RECEIVED: 'Con carta oferta',
  OFFER_ACCEPTED: 'Aceptada',
  HIRED: 'Contratada',
  REJECTED: 'Rechazada',
  CANCELLED: 'Cancelada',
  WITHDRAWN: 'Retirada',
  OFFER_DECLINED: 'Declinada',
  CLOSED: 'Cerrada',
};

/** The statuses in the order of an application's life cycle: the open ones first, then the final ones. */
export const applicationStatusOrder: readonly string[] = [
  'INTERESTED',
  'INVITED',
  'SUBMITTED',
  'IN_PROGRESS',
  'OFFER_RECEIVED',
  'OFFER_ACCEPTED',
  'HIRED',
  'REJECTED',
  'CANCELLED',
  'WITHDRAWN',
  'OFFER_DECLINED',
  'CLOSED',
];

/** The Spanish label of a status; an unknown status is shown as it comes. */
export function applicationStatusLabel(status: string): string {
  return applicationStatusLabels[status] ?? status;
}

const finalStatuses = ['HIRED', 'REJECTED', 'CANCELLED', 'WITHDRAWN', 'OFFER_DECLINED', 'CLOSED'];

/** A finished application accepts no more changes (R1). */
export function isFinalStatus(status: string): boolean {
  return finalStatuses.includes(status);
}
