'use client';

import { useState } from 'react';

interface PasswordInputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  id: string;
  name: string;
}

export default function PasswordInput({ id, name, className, onChange, ...props }: PasswordInputProps) {
  const [visible, setVisible] = useState(false);

  function handleInvalid(e: React.InvalidEvent<HTMLInputElement>) {
    const input = e.currentTarget;
    if (input.validity.tooShort) {
      input.setCustomValidity(`La contraseña debe tener al menos ${input.minLength} caracteres`);
    } else if (input.validity.valueMissing) {
      input.setCustomValidity('La contraseña es requerida');
    }
  }

  function handleChange(e: React.ChangeEvent<HTMLInputElement>) {
    e.currentTarget.setCustomValidity('');
    onChange?.(e);
  }

  return (
    <div className="relative">
      <input
        id={id}
        name={name}
        type={visible ? 'text' : 'password'}
        className={`w-full rounded-lg border border-gray-300 dark:border-gray-700 bg-white dark:bg-gray-900 px-3 py-2 pr-10 text-sm focus:outline-none focus:ring-2 focus:ring-brand-500 ${className ?? ''}`}
        onInvalid={handleInvalid}
        onChange={handleChange}
        {...props}
      />
      <button
        type="button"
        onClick={() => setVisible((v) => !v)}
        aria-label={visible ? 'Ocultar contraseña' : 'Mostrar contraseña'}
        className="absolute inset-y-0 right-0 flex items-center px-3 text-gray-400 hover:text-gray-600 dark:hover:text-gray-300"
      >
        {visible ? (
          // Ojo tachado — ocultar
          <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13.875 18.825A10.05 10.05 0 0112 19c-5 0-9-4-9-7a9.77 9.77 0 012.197-3.197M6.343 6.343A9.956 9.956 0 0112 5c5 0 9 4 9 7a9.956 9.956 0 01-1.457 2.543M3 3l18 18" />
          </svg>
        ) : (
          // Ojo — mostrar
          <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M2.458 12C3.732 7.943 7.523 5 12 5c4.477 0 8.268 2.943 9.542 7-1.274 4.057-5.065 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
          </svg>
        )}
      </button>
    </div>
  );
}