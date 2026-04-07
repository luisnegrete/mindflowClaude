import { create } from 'zustand';
import { AuthResponse } from '@/lib/types';
import { saveSession, clearSession } from '@/lib/axios';

interface AuthState {
  user: Pick<AuthResponse, 'username' | 'email' | 'level' | 'experiencePoints'> | null;
  isAuthenticated: boolean;
  login: (data: AuthResponse) => void;
  logout: () => void;
}

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  isAuthenticated: false,

  login: (data) => {
    saveSession(data.accessToken, data.refreshToken);
    set({
      isAuthenticated: true,
      user: {
        username: data.username,
        email: data.email,
        level: data.level,
        experiencePoints: data.experiencePoints,
      },
    });
  },

  logout: () => {
    clearSession();
    set({ isAuthenticated: false, user: null });
  },
}));