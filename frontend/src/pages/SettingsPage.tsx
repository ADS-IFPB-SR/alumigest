import { useRef, useState, type KeyboardEvent } from 'react';
import { ChangePasswordCard } from '@/features/auth/components/ChangePasswordCard';

type SettingsSection = 'security' | 'company';

function resolveNextTabSection(key: string, current: SettingsSection): SettingsSection | null {
  if (key === 'Home') {
    return 'security';
  }
  if (key === 'End') {
    return 'company';
  }
  if (key === 'ArrowLeft' || key === 'ArrowRight') {
    return current === 'security' ? 'company' : 'security';
  }
  return null;
}

/**
 * Página de Configurações do Sistema (`/configuracoes`).
 * Apresenta a aba "Segurança da Conta / Alterar Senha" (US-49.2).
 */
export function SettingsPage() {
  const [activeSection, setActiveSection] = useState<SettingsSection>('security');
  const securityTabRef = useRef<HTMLButtonElement>(null);
  const companyTabRef = useRef<HTMLButtonElement>(null);

  const handleTabKeyDown = (event: KeyboardEvent<HTMLButtonElement>) => {
    const nextSection = resolveNextTabSection(event.key, activeSection);
    if (!nextSection) {
      return;
    }
    event.preventDefault();
    setActiveSection(nextSection);
    if (nextSection === 'security') {
      securityTabRef.current?.focus();
    } else {
      companyTabRef.current?.focus();
    }
  };

  return (
    <div className="space-y-md">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-sm">
        <div>
          <h2
            data-cy="settings-title"
            className="font-headline text-xl sm:text-2xl font-bold text-primary leading-tight"
          >
            Configurações do Sistema
          </h2>
          <p className="font-body text-sm text-secondary mt-xs">
            Gerencie a segurança da sua conta e os parâmetros institucionais do sistema.
          </p>
        </div>
      </div>

      <div
        role="tablist"
        aria-label="Seções de configurações"
        className="flex items-center gap-xs border-b border-outline-variant"
      >
        <button
          ref={securityTabRef}
          id="settings-tab-security"
          type="button"
          role="tab"
          aria-selected={activeSection === 'security'}
          aria-controls="settings-panel-security"
          tabIndex={activeSection === 'security' ? 0 : -1}
          data-cy="settings-tab-security"
          onClick={() => setActiveSection('security')}
          onKeyDown={handleTabKeyDown}
          className={`inline-flex items-center gap-xs px-md py-sm text-sm font-semibold border-b-2 transition-colors cursor-pointer ${
            activeSection === 'security'
              ? 'border-primary text-primary'
              : 'border-transparent text-secondary hover:text-on-surface'
          }`}
        >
          <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
            lock
          </span>
          <span>Segurança da Conta</span>
        </button>

        <button
          ref={companyTabRef}
          id="settings-tab-company"
          type="button"
          role="tab"
          aria-selected={activeSection === 'company'}
          aria-controls="settings-panel-company"
          tabIndex={activeSection === 'company' ? 0 : -1}
          data-cy="settings-tab-company"
          onClick={() => setActiveSection('company')}
          onKeyDown={handleTabKeyDown}
          className={`inline-flex items-center gap-xs px-md py-sm text-sm font-semibold border-b-2 transition-colors cursor-pointer ${
            activeSection === 'company'
              ? 'border-primary text-primary'
              : 'border-transparent text-secondary hover:text-on-surface'
          }`}
        >
          <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
            business
          </span>
          <span>Dados da Empresa</span>
        </button>
      </div>

      {activeSection === 'security' && (
        <section
          id="settings-panel-security"
          role="tabpanel"
          aria-labelledby="settings-tab-security"
          data-testid="settings-security-section"
        >
          <ChangePasswordCard />
        </section>
      )}

      {activeSection === 'company' && (
        <section
          id="settings-panel-company"
          role="tabpanel"
          aria-labelledby="settings-tab-company"
          data-testid="settings-company-section"
          className="rounded-xl border border-outline-variant bg-surface-container-lowest p-md shadow-sm space-y-xs"
        >
          <h3 className="font-headline text-base font-bold text-on-surface">
            Dados da Empresa
          </h3>
          <p className="text-xs text-secondary">
            Os parâmetros institucionais da empresa são gerenciados pela US-50.
          </p>
        </section>
      )}
    </div>
  );
}
