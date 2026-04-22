import { redirect } from 'next/navigation';

// Redirige la raíz del locale (/es/, /en/, /fr/) al login
export default function LocaleRoot() {
  redirect('/login');
}
