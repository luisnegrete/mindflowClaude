import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import { AuthResponse } from '@/lib/types';
import { saveSession, clearSession } from '@/lib/axios';
import { useTutorialStore } from '@/store/tutorialStore';

interface AuthState {
  user: Pick<AuthResponse, 'username' | 'email' | 'level' | 'experiencePoints'> | null;
  isAuthenticated: boolean;
  _hasHydrated: boolean;
  setHasHydrated: (value: boolean) => void;
  login: (data: AuthResponse) => void;
  logout: () => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      user: null,
      isAuthenticated: false,
      _hasHydrated: false,

      setHasHydrated: (value) => set({ _hasHydrated: value }),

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
        useTutorialStore.getState().setTourSeen(false);
        set({ isAuthenticated: false, user: null });
      },
    }),
    {
      name: 'mindflow-auth',
      // Solo persistir user e isAuthenticated, no el flag interno
      partialize: (state) => ({
        user: state.user,
        isAuthenticated: state.isAuthenticated,
      }),
      onRehydrateStorage: () => (state) => {
        state?.setHasHydrated(true);
      },
    },
  ),
);