import { useRef, useState, type KeyboardEvent } from 'react';
import {
  CompanySettingsForm,
  useCompanySettings,
  useUpdateCompanySettings,
  type CompanySettings,
  type CompanySettingsRequest,
} from '@/features/settings';
import { ChangePasswordCard } from '@/features/auth/components/ChangePasswordCard';

type SettingsSection = 'company' | 'security';

function resolveNextTabSection(key: string, current: SettingsSection): SettingsSection | null {
  if (key === 'Home') {
    return 'company';
  }
  if (key === 'End') {
    return 'security';
  }
  if (key === 'ArrowLeft' || key === 'ArrowRight') {
    return current === 'company' ? 'security' : 'company';
  }
  return null;
}

function buildTabClassName(isSelected: boolean): string {
  const stateClass = isSelected
    ? 'border-primary text-primary'
    : 'border-transparent text-secondary hover:text-on-surface';
  return `inline-flex items-center gap-xs px-md py-sm text-sm font-semibold border-b-2 transition-colors cursor-pointer ${stateClass}`;
}

function focusSectionTab(
  section: SettingsSection,
  companyTab: HTMLButtonElement | null,
  securityTab: HTMLButtonElement | null
): void {
  const target = section === 'company' ? companyTab : securityTab;
  target?.focus();
}

interface CompanySettingsTabPanelProps {
  readonly companySettings: CompanySettings | undefined;
  readonly isLoading: boolean;
  readonly isError: boolean;
  readonly isSaving: boolean;
  readonly onRetry: () => void;
  readonly onSubmit: (payload: CompanySettingsRequest) => void;
}

function CompanySettingsTabPanel({
  companySettings,
  isLoading,
  isError,
  isSaving,
  onRetry,
  onSubmit,
}: Readonly<CompanySettingsTabPanelProps>) {
  return (
    <section
      id="settings-panel-company"
      role="tabpanel"
      aria-labelledby="settings-tab-company"
      data-testid="settings-company-section"
    >
      {isLoading && (
        <div
          data-testid="settings-loading"
          className="rounded-xl border border-outline-variant bg-surface-container-lowest dark:bg-surface-container-low p-lg text-sm text-secondary flex items-center gap-sm"
        >
          <span className="material-symbols-outlined animate-spin text-primary" aria-hidden="true">
            progress_activity
          </span>
          <span>Carregando dados institucionais da empresa...</span>
        </div>
      )}

      {!isLoading && isError && (
        <div
          role="alert"
          data-testid="settings-error-banner"
          className="rounded-xl border border-error bg-error-container p-md text-sm text-on-error-container flex flex-wrap items-center justify-between gap-sm"
        >
          <span className="flex items-center gap-xs">
            <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
              error
            </span>
            <span>
              Não foi possível carregar os dados da empresa. Verifique a conexão com o servidor.
            </span>
          </span>
          <button
            type="button"
            onClick={onRetry}
            className="rounded-md border border-error bg-surface-container-lowest px-sm py-xs text-xs font-semibold text-error hover:bg-surface-container-low transition-colors cursor-pointer"
          >
            Tentar novamente
          </button>
        </div>
      )}

      {!isLoading && companySettings && (
        <CompanySettingsForm
          initialData={companySettings}
          isSaving={isSaving}
          onSubmit={onSubmit}
        />
      )}
    </section>
  );
}

/**
 * Página de Configurações do Sistema (`/configuracoes`).
 * Integra Dados da Empresa (US-50.2) e Segurança da Conta / Alterar Senha (US-49.2).
 */
export function SettingsPage() {
  const [activeSection, setActiveSection] = useState<SettingsSection>('company');
  const companyTabRef = useRef<HTMLButtonElement>(null);
  const securityTabRef = useRef<HTMLButtonElement>(null);

  const {
    data: companySettings,
    isLoading,
    isError,
    refetch,
  } = useCompanySettings();

  const {
    mutate: updateCompanySettings,
    isPending: isSaving,
  } = useUpdateCompanySettings();

  const handleTabKeyDown = (event: KeyboardEvent<HTMLButtonElement>) => {
    const nextSection = resolveNextTabSection(event.key, activeSection);
    if (!nextSection) {
      return;
    }
    event.preventDefault();
    setActiveSection(nextSection);
    focusSectionTab(nextSection, companyTabRef.current, securityTabRef.current);
  };

  const isCompanySection = activeSection === 'company';
  const isSecuritySection = activeSection === 'security';

  return (
    <div className="space-y-md">
      {/* Cabeçalho */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-sm">
        <div>
          <h2
            data-cy="settings-title"
            className="font-headline text-xl sm:text-2xl font-bold text-primary leading-tight"
          >
            Configurações do Sistema
          </h2>
          <p className="font-body text-sm text-secondary mt-xs">
            Gerencie os dados institucionais da empresa e a segurança da sua conta.
          </p>
        </div>
      </div>

      {/* Navegação de Seções (US-50.2 + US-49.2) */}
      <div
        role="tablist"
        aria-label="Seções de configurações"
        className="flex items-center gap-xs border-b border-outline-variant"
      >
        <button
          ref={companyTabRef}
          id="settings-tab-company"
          type="button"
          role="tab"
          aria-selected={isCompanySection}
          aria-controls="settings-panel-company"
          tabIndex={isCompanySection ? 0 : -1}
          data-cy="settings-tab-company"
          onClick={() => setActiveSection('company')}
          onKeyDown={handleTabKeyDown}
          className={buildTabClassName(isCompanySection)}
        >
          <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
            business
          </span>
          <span>Dados da Empresa</span>
        </button>

        <button
          ref={securityTabRef}
          id="settings-tab-security"
          type="button"
          role="tab"
          aria-selected={isSecuritySection}
          aria-controls="settings-panel-security"
          tabIndex={isSecuritySection ? 0 : -1}
          data-cy="settings-tab-security"
          onClick={() => setActiveSection('security')}
          onKeyDown={handleTabKeyDown}
          className={buildTabClassName(isSecuritySection)}
        >
          <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
            lock
          </span>
          <span>Segurança da Conta</span>
        </button>
      </div>

      {isCompanySection ? (
        <CompanySettingsTabPanel
          companySettings={companySettings}
          isLoading={isLoading}
          isError={isError}
          isSaving={isSaving}
          onRetry={() => void refetch()}
          onSubmit={(payload) => updateCompanySettings(payload)}
        />
      ) : (
        <section
          id="settings-panel-security"
          role="tabpanel"
          aria-labelledby="settings-tab-security"
          data-testid="settings-security-section"
        >
          <ChangePasswordCard />
        </section>
      )}
    </div>
  );
}
