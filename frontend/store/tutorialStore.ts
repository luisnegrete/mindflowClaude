import { create } from 'zustand';
import { persist } from 'zustand/middleware';

interface TutorialState {
  tourSeen: boolean;
  setTourSeen: (v: boolean) => void;
}

export const useTutorialStore = create<TutorialState>()(
  persist(
    (set) => ({
      tourSeen: false,
      setTourSeen: (v) => set({ tourSeen: v }),
    }),
    {
      name: 'mindflow-tutorial',
      partialize: (state) => ({ tourSeen: state.tourSeen }),
    },
  ),
);
