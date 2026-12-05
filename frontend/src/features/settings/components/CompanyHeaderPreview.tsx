import { useState } from 'react';
import { api } from '@/lib/api';
import type { CompanySettingsFormValues } from '../schemas/companySettingsSchema';

interface CompanyHeaderPreviewProps {
  readonly values: CompanySettingsFormValues;
  readonly updatedAt?: string | null;
}

function resolveBackendLogoUrl(): string {
  const baseUrl = api.defaults.baseURL ?? '';
  const backendOrigin = baseUrl.replace(/\/api(?:\/v\d+)?\/?$/, '');
  return `${backendOrigin}/logo-alumiportas.png`;
}

const COMPANY_LOGO_URL = resolveBackendLogoUrl();

function formatUpdatedAt(isoDate?: string | null): string | null {
  if (!isoDate) return null;
  const parsed = new Date(isoDate);
  if (Number.isNaN(parsed.getTime())) return null;
  return parsed.toLocaleString('pt-BR', {
    dateStyle: 'short',
    timeStyle: 'short',
  });
}

export function CompanyHeaderPreview({
  values,
  updatedAt,
}: Readonly<CompanyHeaderPreviewProps>) {
  const [logoFailed, setLogoFailed] = useState(false);

  const tradeName = values.tradeName?.trim() || 'Nome Fantasia da Empresa';
  const companyName = values.companyName?.trim() || 'Razão Social LTDA';
  const cnpj = values.cnpj?.trim() || '00.000.000/0000-00';
  const stateRegistration = values.stateRegistration?.trim();
  const phone = values.phone?.trim() || '(00) 00000-0000';
  const email = values.email?.trim();
  const address = values.address?.trim() || 'Endereço comercial';
  const cityState = values.cityState?.trim() || 'Cidade - UF';
  const zipCode = values.zipCode?.trim();

  const addressLine = [address, cityState, zipCode ? `CEP ${zipCode}` : null]
    .filter(Boolean)
    .join(' • ');

  const formattedUpdate = formatUpdatedAt(updatedAt);

  return (
    <section
      aria-label="Pré-visualização do cabeçalho institucional A4"
      data-testid="company-header-preview"
      className="rounded-xl border border-outline-variant bg-surface-container-lowest dark:bg-surface-container-low p-md shadow-sm space-y-sm"
    >
      <div className="flex items-center justify-between gap-sm">
        <div>
          <h3 className="font-headline text-sm font-bold text-on-surface">
            Preview do Cabeçalho Institucional (A4)
          </h3>
          <p className="text-xs text-secondary">
            Aplicado em propostas, O.S., fichas de produção e comprovantes emitidos a partir daqui.
          </p>
        </div>
        <span className="rounded-full bg-secondary-container px-2.5 py-0.5 text-[11px] font-semibold text-on-secondary-container">
          Tempo real
        </span>
      </div>

      {/* Folha A4 simulada (sempre fundo branco como no PDF oficial) */}
      <div className="rounded-lg border border-slate-200 bg-white p-5 text-slate-900 shadow-inner">
        <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 border-b-2 border-slate-800 pb-4">
          <div className="flex items-center gap-3.5 min-w-0">
            <div className="flex h-14 w-14 shrink-0 items-center justify-center rounded-md border border-slate-200 bg-slate-50 p-1.5 overflow-hidden">
              {logoFailed ? (
                <span className="font-headline text-xs font-extrabold tracking-tight text-slate-700 text-center">
                  ALUMI
                </span>
              ) : (
                <img
                  src={COMPANY_LOGO_URL}
                  alt="Logomarca oficial da empresa"
                  onError={() => setLogoFailed(true)}
                  className="max-h-full max-w-full object-contain"
                />
              )}
            </div>

            <div className="min-w-0 space-y-0.5">
              <p
                data-testid="preview-trade-name"
                className="font-headline text-base font-extrabold uppercase tracking-tight text-slate-900 truncate"
              >
                {tradeName}
              </p>
              <p
                data-testid="preview-company-name"
                className="text-xs font-medium text-slate-600 truncate"
              >
                {companyName}
              </p>
              <p
                data-testid="preview-tax-ids"
                className="font-data-mono text-[11px] text-slate-700 break-words"
              >
                CNPJ: {cnpj}
                {stateRegistration ? ` | IE: ${stateRegistration}` : ''}
              </p>
            </div>
          </div>

          <div className="text-left sm:text-right text-[11px] text-slate-700 space-y-0.5 min-w-0 max-w-full sm:max-w-[220px]">
            <p data-testid="preview-phone" className="font-data-mono font-semibold text-slate-900">
              {phone}
            </p>
            {email && (
              <p data-testid="preview-email" className="text-slate-600 break-words">
                {email}
              </p>
            )}
            <p className="text-[10px] uppercase tracking-wider text-slate-600 pt-1">
              Documento Institucional
            </p>
          </div>
        </div>

        <div className="pt-2.5 flex flex-wrap items-center justify-between gap-2 text-[11px] text-slate-600">
          <span data-testid="preview-address" className="break-words max-w-full">
            {addressLine}
          </span>
        </div>
      </div>

      <div className="flex flex-wrap items-center justify-between gap-xs text-[11px] text-secondary">
        <span>Logomarca institucional fixa (logo-alumiportas.png) — RN-01.</span>
        {formattedUpdate && <span>Última atualização: {formattedUpdate}</span>}
      </div>
    </section>
  );
}