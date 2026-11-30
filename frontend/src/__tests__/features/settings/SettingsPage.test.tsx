import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { SettingsPage } from '@/pages/SettingsPage';
import { settingsApi, type CompanySettings } from '@/features/settings';

vi.mock('@/features/settings/api/settingsApi', () => ({
  settingsApi: {
    getCompanySettings: vi.fn(),
    updateCompanySettings: vi.fn(),
  },
}));

const SAMPLE_SETTINGS: CompanySettings = {
  id: '00000000-0000-0000-0000-000000000001',
  companyName: 'Alumiportas LTDA',
  tradeName: 'Alumiportas Esquadrias e Vidros',
  cnpj: '11.222.333/0001-81',
  stateRegistration: 'Isento',
  phone: '(83) 99999-9999',
  email: 'contato@alumiportas.com.br',
  zipCode: '58800-000',
  address: 'Rua Principal, 100 - Centro',
  cityState: 'Sousa - PB',
  updatedAt: '2026-11-26T15:30:00Z',
};

function renderSettingsPage() {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
    },
  });

  return render(
    <QueryClientProvider client={queryClient}>
      <SettingsPage />
    </QueryClientProvider>
  );
}

function getInputByDataCy(selector: string): HTMLInputElement {
  const element = document.querySelector(`[data-cy="${selector}"]`);
  if (!(element instanceof HTMLInputElement)) {
    throw new Error(`Input [data-cy="${selector}"] não encontrado.`);
  }
  return element;
}

describe('SettingsPage (US-50.2)', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.mocked(settingsApi.getCompanySettings).mockResolvedValue(SAMPLE_SETTINGS);
    vi.mocked(settingsApi.updateCompanySettings).mockImplementation(async (payload) => ({
      ...SAMPLE_SETTINGS,
      ...payload,
    }));
  });

  it('deve carregar os dados da empresa e exibir no formulário e no preview A4', async () => {
    renderSettingsPage();

    expect(await screen.findByDisplayValue('Alumiportas LTDA')).toBeInTheDocument();
    expect(screen.getByTestId('preview-trade-name')).toHaveTextContent(
      'Alumiportas Esquadrias e Vidros'
    );
    expect(screen.getByTestId('preview-tax-ids')).toHaveTextContent(
      'CNPJ: 11.222.333/0001-81 | IE: Isento'
    );
  });

  it('deve refletir instantaneamente no preview do cabeçalho as edições feitas no formulário', async () => {
    renderSettingsPage();

    await screen.findByDisplayValue('Alumiportas LTDA');

    const tradeNameInput = getInputByDataCy('settings-trade-name');
    fireEvent.change(tradeNameInput, {
      target: { value: 'AlumiGest Esquadrias Premium' },
    });

    expect(screen.getByTestId('preview-trade-name')).toHaveTextContent(
      'AlumiGest Esquadrias Premium'
    );

    const phoneInput = getInputByDataCy('settings-phone');
    fireEvent.change(phoneInput, { target: { value: '83988887777' } });

    expect(phoneInput).toHaveValue('(83) 98888-7777');
    expect(screen.getByTestId('preview-phone')).toHaveTextContent('(83) 98888-7777');
  });

  it('deve bloquear envio quando CNPJ ou e-mail forem inválidos', async () => {
    renderSettingsPage();

    await screen.findByDisplayValue('Alumiportas LTDA');

    const cnpjInput = getInputByDataCy('settings-cnpj');
    const emailInput = getInputByDataCy('settings-email');

    fireEvent.change(cnpjInput, { target: { value: '11222333000199' } });
    fireEvent.change(emailInput, { target: { value: 'email-invalido' } });

    fireEvent.click(screen.getByRole('button', { name: /Salvar Dados da Empresa/i }));

    expect(await screen.findByText(/CNPJ inválido/i)).toBeInTheDocument();
    expect(screen.getByText(/e-mail inválido/i)).toBeInTheDocument();
    expect(settingsApi.updateCompanySettings).not.toHaveBeenCalled();
  });

  it('deve enviar PUT /api/v1/settings/company com os dados atualizados ao salvar', async () => {
    renderSettingsPage();

    await screen.findByDisplayValue('Alumiportas LTDA');

    const addressInput = getInputByDataCy('settings-address');
    fireEvent.change(addressInput, {
      target: { value: 'Av. Brasil, 250 - Industrial' },
    });

    fireEvent.click(screen.getByRole('button', { name: /Salvar Dados da Empresa/i }));

    await waitFor(() => {
      expect(settingsApi.updateCompanySettings).toHaveBeenCalledWith(
        expect.objectContaining({
          companyName: 'Alumiportas LTDA',
          cnpj: '11.222.333/0001-81',
          address: 'Av. Brasil, 250 - Industrial',
        })
      );
    });
  });

  it('deve exibir banner de erro com botão de retry quando a consulta falhar', async () => {
    vi.mocked(settingsApi.getCompanySettings).mockRejectedValueOnce(
      new Error('Falha de rede')
    );

    renderSettingsPage();

    expect(await screen.findByTestId('settings-error-banner')).toBeInTheDocument();

    vi.mocked(settingsApi.getCompanySettings).mockResolvedValueOnce(SAMPLE_SETTINGS);
    fireEvent.click(screen.getByRole('button', { name: /Tentar novamente/i }));

    expect(await screen.findByDisplayValue('Alumiportas LTDA')).toBeInTheDocument();
  });

  it('deve permitir alternar para a aba de Segurança da Conta (US-49.2)', async () => {
    renderSettingsPage();

    await screen.findByDisplayValue('Alumiportas LTDA');
    fireEvent.click(screen.getByRole('tab', { name: /Segurança da Conta/i }));

    expect(screen.getByTestId('settings-security-section')).toBeInTheDocument();
  });
});