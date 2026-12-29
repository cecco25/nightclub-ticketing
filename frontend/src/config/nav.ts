import type { Component } from 'vue';
import { PhCreditCard, PhMusicNotes, PhQrCode, PhSquaresFour, PhTicket, PhUsers } from '@phosphor-icons/vue';

export interface NavChild {
  href: string;
  label: string;
}

export interface NavItem {
  href: string;
  label: string;
  /** @deprecated Vue icon component reference */
  icon: Component;
  children?: NavChild[];
}

export const navItems: NavItem[] = [
  { href: '/admin', label: 'Dashboard', icon: PhSquaresFour },
  { href: '/admin/events', label: 'Events', icon: PhMusicNotes },
  { href: '/admin/users', label: 'Users', icon: PhUsers },
  {
    href: '/admin/tickets',
    label: 'Ticketing',
    icon: PhTicket,
    children: [
      { href: '/admin/tickets?tab=types', label: 'Tipi biglietto' },
      { href: '/admin/tickets?tab=tickets', label: 'Biglietti' },
    ],
  },
  { href: '/admin/purchases', label: 'Purchases', icon: PhCreditCard },
  { href: '/admin/scanner', label: 'Scanner QR', icon: PhQrCode },
];

export function isActive(href: string, currentPath: string): boolean {
  if (href === '/admin') return currentPath === '/admin';
  return currentPath.startsWith(href.split('?')[0]);
}
