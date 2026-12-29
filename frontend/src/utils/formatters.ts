export type DateFormat = 'date' | 'datetime' | 'input';

const DEFAULT_LOCALE = 'it-IT';

/**
 * Formats a date string or Date object into various formats.
 * @param date The date to format
 * @param format 'date' (DD/MM/YYYY), 'datetime' (DD/MM/YYYY HH:mm), or 'input' (YYYY-MM-DDTHH:mm for HTML inputs)
 */
export function formatDateTime(
  date: string | Date | null | undefined,
  format: DateFormat = 'datetime'
): string {
  if (!date) return format === 'input' ? '' : '—';
  
  const d = new Date(date);
  if (isNaN(d.getTime())) return format === 'input' ? '' : '—';

  if (format === 'input') {
    // Adjust for local timezone offset to use toISOString() for local time
    const offset = d.getTimezoneOffset() * 60000;
    return new Date(d.getTime() - offset).toISOString().slice(0, 16);
  }

  const options: Intl.DateTimeFormatOptions = {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
  };

  if (format === 'datetime') {
    options.hour = '2-digit';
    options.minute = '2-digit';
  }

  return d.toLocaleString(DEFAULT_LOCALE, options);
}

export function formatCurrency(amount: number, currency = 'EUR'): string {
  const symbol = currency === 'EUR' ? '€' : currency;
  return `${symbol} ${amount.toFixed(2)}`;
}
