'use client';

import { useCallback, useEffect, useState } from 'react';
import { Joyride, STATUS } from 'react-joyride';
import type { EventData } from 'react-joyride';
import { useTranslations } from 'next-intl';
import { useTutorialStore } from '@/store/tutorialStore';
import { useAuthStore } from '@/store/authStore';
import type { Step } from 'react-joyride';

export default function WelcomeTour() {
  const t = useTranslations('tutorial');
  const { tourSeen, setTourSeen } = useTutorialStore();
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);
  const [hydrated, setHydrated] = useState(false);

  useEffect(() => {
    setHydrated(true);
  }, []);

  const steps: Step[] = [
    {
      target: 'body',
      placement: 'center',
      skipBeacon: true,
      title: t('step1.title'),
      content: t('step1.content'),
    },
    {
      target: '[data-tour="xp-bar"]',
      placement: 'bottom',
      skipBeacon: true,
      title: t('step2.title'),
      content: t('step2.content'),
    },
    {
      target: '[data-tour="quick-capture"]',
      placement: 'bottom',
      skipBeacon: true,
      title: t('step3.title'),
      content: t('step3.content'),
    },
    {
      target: '[data-tour="inbox"]',
      placement: 'bottom',
      skipBeacon: true,
      title: t('step4.title'),
      content: t('step4.content'),
    },
    {
      target: '[data-tour="weekly-view"]',
      placement: 'top',
      skipBeacon: true,
      title: t('step5.title'),
      content: t('step5.content'),
    },
    {
      target: '[data-tour="smart-pick-btn"]',
      placement: 'bottom-end',
      skipBeacon: true,
      title: t('step6.title'),
      content: t('step6.content'),
    },
    {
      target: '[data-tour="insights-link"]',
      placement: 'bottom',
      skipBeacon: true,
      title: t('step7.title'),
      content: t('step7.content'),
    },
  ];

  const handleEvent = useCallback(
    (data: EventData) => {
      const { status } = data;
      if (status === STATUS.FINISHED || status === STATUS.SKIPPED) {
        setTourSeen(true);
      }
    },
    [setTourSeen],
  );

  if (!hydrated || tourSeen || !isAuthenticated) return null;

  return (
    <Joyride
      steps={steps}
      run={true}
      continuous
      scrollToFirstStep
      onEvent={handleEvent}
      locale={{
        back: t('back'),
        close: t('close'),
        last: t('last'),
        next: t('next'),
        skip: t('skip'),
      }}
      options={{
        overlayClickAction: false,
        showProgress: true,
        buttons: ['back', 'skip', 'primary'],
        primaryColor: '#4F46E5',
        zIndex: 10000,
        overlayColor: 'rgba(0, 0, 0, 0.55)',
        backgroundColor: '#ffffff',
        textColor: '#111827',
        arrowColor: '#ffffff',
      }}
      styles={{
        tooltip: {
          borderRadius: '12px',
          padding: '20px',
          boxShadow:
            '0 20px 25px -5px rgba(0,0,0,0.1), 0 8px 10px -6px rgba(0,0,0,0.1)',
        },
        tooltipTitle: {
          fontSize: '15px',
          fontWeight: '700',
          marginBottom: '6px',
        },
        tooltipContent: {
          fontSize: '13px',
          lineHeight: '1.6',
          padding: '0',
        },
        buttonPrimary: {
          borderRadius: '8px',
          padding: '8px 16px',
          fontSize: '13px',
          fontWeight: '600',
        },
        buttonBack: {
          borderRadius: '8px',
          padding: '8px 16px',
          fontSize: '13px',
          color: '#6B7280',
        },
        buttonSkip: {
          fontSize: '12px',
          color: '#9CA3AF',
        },
      }}
    />
  );
}
