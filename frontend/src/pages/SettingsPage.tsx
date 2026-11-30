import { useState } from 'react';
import {
  CompanySettingsForm,
  useCompanySettings,
  useUpdateCompanySettings,
} from '@/features/settings';

type SettingsSection = 'company' | 'security';

export function SettingsPage() {
  const [activeSection, setActiveSection] = useState<SettingsSection>('company');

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

  return (
    <div className="space-y-md">
      {/* Cabeçalho */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-sm">
        <div>
          <h2
            data-cy="settings-title"
            className="font-headline text-headline-md sm:text-headline-lg font-bold text-primary leading-tight"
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
          type="button"
          role="tab"
          aria-selected={activeSection === 'company'}
          data-cy="settings-tab-company"
          onClick={() => setActiveSection('company')}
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

        <button
          type="button"
          role="tab"
          aria-selected={activeSection === 'security'}
          data-cy="settings-tab-security"
          onClick={() => setActiveSection('security')}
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
      </div>

      {/* Seção: Dados da Empresa (US-50.2) */}
      {activeSection === 'company' && (
        <section aria-label="Dados da Empresa">
          {isLoading && (
            <div
              data-testid="settings-loading"
              className="rounded-xl border border-outline-variant bg-surface-container-lowest p-lg text-sm text-secondary flex items-center gap-sm"
            >
              <span className="material-symbols-outlined animate-spin text-primary" aria-hidden="true">
                progress_activity
              </span>
              <span>Carregando dados institucionais da empresa...</span>
            </div>
          )}

          {isError && !isLoading && (
            <div
              role="alert"
              data-testid="settings-error-banner"
              className="rounded-xl border border-rose-300 bg-rose-50 p-md text-sm text-rose-900 dark:border-rose-500/40 dark:bg-rose-500/15 dark:text-rose-200 flex flex-wrap items-center justify-between gap-sm"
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
                onClick={() => void refetch()}
                className="rounded-md border border-rose-400 px-sm py-xs text-xs font-semibold hover:bg-rose-100 dark:hover:bg-rose-500/20 transition-colors cursor-pointer"
              >
                Tentar novamente
              </button>
            </div>
          )}

          {companySettings && !isLoading && (
            <CompanySettingsForm
              initialData={companySettings}
              isSaving={isSaving}
              onSubmit={(payload) => updateCompanySettings(payload)}
            />
          )}
        </section>
      )}

      {/* Seção: Segurança da Conta / Alterar Senha (US-49.2) */}
      {activeSection === 'security' && (
        <section
          aria-label="Segurança da Conta"
          data-testid="settings-security-section"
          className="rounded-xl border border-outline-variant bg-surface-container-lowest p-md shadow-sm space-y-xs"
        >
          <h3 className="font-headline text-base font-bold text-on-surface">
            Segurança da Conta
          </h3>
          <p className="text-xs text-secondary">
            O formulário de alteração de senha do operador será integrado nesta seção (US-49.2).
          </p>
        </section>
      )}
    </div>
  );
}